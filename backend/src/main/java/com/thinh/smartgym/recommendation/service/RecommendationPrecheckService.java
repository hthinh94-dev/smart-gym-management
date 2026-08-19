package com.thinh.smartgym.recommendation.service;

import com.thinh.smartgym.exercise.entity.Exercise;
import com.thinh.smartgym.member.entity.MemberProfile;
import com.thinh.smartgym.member.repository.MemberProfileRepository;
import com.thinh.smartgym.membership.subscription.guard.SubscriptionGuard;
import com.thinh.smartgym.recommendation.ai.model.AiRecommendationRequest;
import com.thinh.smartgym.recommendation.calculator.BiometricCalculationService;
import com.thinh.smartgym.recommendation.calculator.CalculatedTargets;
import com.thinh.smartgym.recommendation.exception.IncompleteRecommendationProfileException;
import com.thinh.smartgym.security.AccountStatusGuard;
import com.thinh.smartgym.security.AuthenticatedUserPrincipal;
import com.thinh.smartgym.workout.plan.fallback.ExerciseWhitelistService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class RecommendationPrecheckService {

    private final AccountStatusGuard accountStatusGuard;
    private final SubscriptionGuard subscriptionGuard;
    private final MemberProfileRepository memberProfileRepository;
    private final BiometricCalculationService biometricCalculationService;
    private final ExerciseWhitelistService exerciseWhitelistService;

    @Transactional(readOnly = true)
    public RecommendationPreparation prepare(AuthenticatedUserPrincipal principal) {
        Long memberId = principal == null ? null : principal.getId();
        if (memberId == null || memberId <= 0) {
            throw new IncompleteRecommendationProfileException(List.of("member"));
        }

        accountStatusGuard.validateAccountStatusByUserId(memberId);
        subscriptionGuard.requireActiveSubscription(memberId);

        MemberProfile profile = memberProfileRepository.findByUser_Id(memberId)
                .orElseThrow(() -> new IncompleteRecommendationProfileException(List.of("memberProfile")));
        validateProfile(profile);

        CalculatedTargets calculatedTargets;
        try {
            calculatedTargets = biometricCalculationService.calculate(
                    profile.getGender(),
                    profile.getDateOfBirth(),
                    profile.getHeightCm(),
                    profile.getWeightKg(),
                    profile.getActivityLevel(),
                    profile.getFitnessGoal()
            );
        } catch (IllegalArgumentException exception) {
            throw new IncompleteRecommendationProfileException(List.of("physicalMetrics"));
        }

        List<Exercise> whitelist = exerciseWhitelistService.findSafeExercises(profile);
        AiRecommendationRequest aiRequest = buildAiRequest(profile, calculatedTargets, whitelist);
        return new RecommendationPreparation(memberId, profile, calculatedTargets, whitelist, aiRequest);
    }

    private void validateProfile(MemberProfile profile) {
        List<String> invalidFields = new ArrayList<>();
        require(profile.getGender() != null, "gender", invalidFields);
        require(profile.getDateOfBirth() != null, "dateOfBirth", invalidFields);
        require(profile.getHeightCm() != null && profile.getHeightCm().signum() > 0,
                "heightCm", invalidFields);
        require(profile.getWeightKg() != null && profile.getWeightKg().signum() > 0,
                "weightKg", invalidFields);
        require(profile.getFitnessGoal() != null, "fitnessGoal", invalidFields);
        require(profile.getFitnessGoals() != null
                        && !profile.getFitnessGoals().isEmpty()
                        && profile.getFitnessGoals().size() <= 2
                        && profile.getFitnessGoals().contains(profile.getFitnessGoal()),
                "fitnessGoals", invalidFields);
        require(profile.getFitnessLevel() != null, "fitnessLevel", invalidFields);
        require(profile.getActivityLevel() != null, "activityLevel", invalidFields);
        require(profile.getWorkoutDaysPerWeek() != null
                        && profile.getWorkoutDaysPerWeek() >= 1
                        && profile.getWorkoutDaysPerWeek() <= 7,
                "workoutDaysPerWeek", invalidFields);
        require(profile.getMaxSessionMinutes() != null && profile.getMaxSessionMinutes() > 0,
                "maxSessionMinutes", invalidFields);
        require(profile.getDietaryPreference() != null, "dietaryPreference", invalidFields);
        require(profile.getMealsPerDay() != null
                        && profile.getMealsPerDay() >= 1
                        && profile.getMealsPerDay() <= 6,
                "mealsPerDay", invalidFields);

        if (!invalidFields.isEmpty()) {
            throw new IncompleteRecommendationProfileException(invalidFields);
        }
    }

    private AiRecommendationRequest buildAiRequest(
            MemberProfile profile,
            CalculatedTargets calculatedTargets,
            List<Exercise> whitelist
    ) {
        List<AiRecommendationRequest.AllowedExercise> allowedExercises = whitelist.stream()
                .map(exercise -> new AiRecommendationRequest.AllowedExercise(
                        exercise.getId(),
                        exercise.getName(),
                        exercise.getPrimaryMuscleGroup(),
                        exercise.getMovementPattern(),
                        exercise.getDifficultyLevel(),
                        exercise.getEquipmentRequired()
                ))
                .toList();

        return new AiRecommendationRequest(
                profile.getFitnessGoal(),
                profile.getFitnessGoals(),
                profile.getFitnessLevel(),
                profile.getWorkoutDaysPerWeek(),
                profile.getMaxSessionMinutes(),
                profile.getAvailableEquipment(),
                profile.getInjuryConstraints(),
                profile.getMobilityLimitNotes(),
                profile.getDietaryPreference(),
                profile.getMealsPerDay(),
                profile.getFoodAllergies(),
                profile.getExcludedFoods(),
                calculatedTargets,
                allowedExercises
        );
    }

    private void require(boolean condition, String field, List<String> invalidFields) {
        if (!condition) {
            invalidFields.add(field);
        }
    }
}
