package com.thinh.smartgym.recommendation.service;

import com.thinh.smartgym.auth.entity.User;
import com.thinh.smartgym.common.enums.AccountStatus;
import com.thinh.smartgym.common.enums.ActivityLevel;
import com.thinh.smartgym.common.enums.BodyRegion;
import com.thinh.smartgym.common.enums.DietaryPreference;
import com.thinh.smartgym.common.enums.DifficultyLevel;
import com.thinh.smartgym.common.enums.FitnessGoal;
import com.thinh.smartgym.common.enums.FitnessLevel;
import com.thinh.smartgym.common.enums.Gender;
import com.thinh.smartgym.common.enums.MovementPattern;
import com.thinh.smartgym.common.enums.MuscleGroup;
import com.thinh.smartgym.common.exception.BusinessException;
import com.thinh.smartgym.common.exception.ErrorCode;
import com.thinh.smartgym.exercise.entity.Exercise;
import com.thinh.smartgym.member.entity.MemberProfile;
import com.thinh.smartgym.member.repository.MemberProfileRepository;
import com.thinh.smartgym.membership.subscription.guard.SubscriptionGuard;
import com.thinh.smartgym.recommendation.calculator.BiometricCalculationService;
import com.thinh.smartgym.recommendation.calculator.CalculatedTargets;
import com.thinh.smartgym.recommendation.exception.IncompleteRecommendationProfileException;
import com.thinh.smartgym.security.AccountStatusGuard;
import com.thinh.smartgym.security.AuthenticatedUserPrincipal;
import com.thinh.smartgym.workout.plan.fallback.ExerciseWhitelistService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RecommendationPrecheckServiceTest {

    private static final Long MEMBER_ID = 21L;

    @Mock
    private AccountStatusGuard accountStatusGuard;
    @Mock
    private SubscriptionGuard subscriptionGuard;
    @Mock
    private MemberProfileRepository memberProfileRepository;
    @Mock
    private BiometricCalculationService biometricCalculationService;
    @Mock
    private ExerciseWhitelistService exerciseWhitelistService;
    @Mock
    private AuthenticatedUserPrincipal principal;

    private RecommendationPrecheckService service;

    @BeforeEach
    void setUp() {
        service = new RecommendationPrecheckService(
                accountStatusGuard,
                subscriptionGuard,
                memberProfileRepository,
                biometricCalculationService,
                exerciseWhitelistService
        );
        when(principal.getId()).thenReturn(MEMBER_ID);
    }

    @Test
    void prepare_withoutActiveSubscription_returnsSub001BeforeReadingProfile() {
        doThrow(new BusinessException(ErrorCode.ACTIVE_SUBSCRIPTION_REQUIRED))
                .when(subscriptionGuard).requireActiveSubscription(MEMBER_ID);

        assertThatThrownBy(() -> service.prepare(principal))
                .isInstanceOfSatisfying(BusinessException.class, exception ->
                        assertThat(exception.getErrorCode()).isEqualTo(ErrorCode.ACTIVE_SUBSCRIPTION_REQUIRED));

        verify(accountStatusGuard).validateAccountStatusByUserId(MEMBER_ID);
        verify(memberProfileRepository, never()).findByUser_Id(MEMBER_ID);
        verifyNoInteractions(biometricCalculationService, exerciseWhitelistService);
    }

    @Test
    void prepare_withIncompleteProfile_returnsVal001BeforeDownstreamPreparation() {
        MemberProfile profile = completeProfile();
        profile.setMealsPerDay(null);
        when(memberProfileRepository.findByUser_Id(MEMBER_ID)).thenReturn(Optional.of(profile));

        assertThatThrownBy(() -> service.prepare(principal))
                .isInstanceOfSatisfying(IncompleteRecommendationProfileException.class, exception -> {
                    assertThat(exception.getErrorCode()).isEqualTo(ErrorCode.VALIDATION_ERROR);
                    assertThat(exception.getDetails().toString()).contains("mealsPerDay");
                });

        verifyNoInteractions(biometricCalculationService, exerciseWhitelistService);
    }

    @Test
    void prepare_withValidProfile_buildsBackendTargetsAndSafeWhitelist() {
        MemberProfile profile = completeProfile();
        CalculatedTargets targets = new CalculatedTargets(
                decimal("22.86"), decimal("1650"), decimal("2400"), decimal("2700"),
                decimal("154"), decimal("75"), decimal("352.25")
        );
        Exercise exercise = exercise(7L);
        when(memberProfileRepository.findByUser_Id(MEMBER_ID)).thenReturn(Optional.of(profile));
        when(biometricCalculationService.calculate(
                profile.getGender(), profile.getDateOfBirth(), profile.getHeightCm(), profile.getWeightKg(),
                profile.getActivityLevel(), profile.getFitnessGoal()
        )).thenReturn(targets);
        when(exerciseWhitelistService.findSafeExercises(profile)).thenReturn(List.of(exercise));

        RecommendationPreparation result = service.prepare(principal);

        assertThat(result.memberId()).isEqualTo(MEMBER_ID);
        assertThat(result.calculatedTargets()).isSameAs(targets);
        assertThat(result.exerciseWhitelist()).containsExactly(exercise);
        assertThat(result.aiRequest().calculatedTargets()).isSameAs(targets);
        assertThat(result.aiRequest().exerciseWhitelist())
                .extracting(candidate -> candidate.id())
                .containsExactly(7L);
        assertThat(result.aiRequest().workoutDaysPerWeek()).isEqualTo(3);
        assertThat(result.aiRequest().mealsPerDay()).isEqualTo(3);
    }

    private MemberProfile completeProfile() {
        User member = new User("Recommendation Member", "recommendation@smartgym.test", "hash", AccountStatus.ACTIVE);
        MemberProfile profile = new MemberProfile(
                member,
                Gender.MALE,
                LocalDate.of(2000, 1, 1),
                decimal("175"),
                decimal("70"),
                FitnessGoal.MUSCLE_GAIN,
                FitnessLevel.INTERMEDIATE,
                ActivityLevel.MODERATELY_ACTIVE,
                (byte) 3,
                (short) 60,
                DietaryPreference.OMNIVORE,
                (byte) 3
        );
        profile.setFitnessGoals(Set.of(FitnessGoal.MUSCLE_GAIN));
        profile.setFoodAllergies(Set.of("peanut"));
        profile.setExcludedFoods(Set.of("alcohol"));
        return profile;
    }

    private Exercise exercise(Long id) {
        Exercise exercise = new Exercise(
                "Push Up",
                "push up",
                MuscleGroup.CHEST,
                Set.of(),
                MovementPattern.PUSH,
                Set.of(BodyRegion.UPPER_BODY),
                Set.of(),
                DifficultyLevel.BEGINNER,
                Set.of(),
                "Maintain a stable torso."
        );
        ReflectionTestUtils.setField(exercise, "id", id);
        return exercise;
    }

    private BigDecimal decimal(String value) {
        return new BigDecimal(value);
    }
}
