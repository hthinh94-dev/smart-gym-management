package com.thinh.smartgym.recommendation;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.thinh.smartgym.auth.entity.Role;
import com.thinh.smartgym.auth.entity.User;
import com.thinh.smartgym.auth.repository.UserRepository;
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
import com.thinh.smartgym.common.enums.RoleName;
import com.thinh.smartgym.common.enums.WorkoutPlanSource;
import com.thinh.smartgym.common.exception.BusinessException;
import com.thinh.smartgym.common.exception.ErrorCode;
import com.thinh.smartgym.exercise.entity.Exercise;
import com.thinh.smartgym.exercise.repository.ExerciseRepository;
import com.thinh.smartgym.member.entity.MemberProfile;
import com.thinh.smartgym.member.repository.MemberProfileRepository;
import com.thinh.smartgym.membership.entity.MembershipPackage;
import com.thinh.smartgym.membership.repository.MembershipPackageRepository;
import com.thinh.smartgym.membership.subscription.entity.MemberSubscription;
import com.thinh.smartgym.membership.subscription.repository.MemberSubscriptionRepository;
import com.thinh.smartgym.recommendation.ai.model.AiRecommendationResponse;
import com.thinh.smartgym.recommendation.ai.port.AiRecommendationClient;
import com.thinh.smartgym.recommendation.dto.RecommendationResponse;
import com.thinh.smartgym.recommendation.entity.AiRecommendation;
import com.thinh.smartgym.recommendation.repository.AiRecommendationRepository;
import com.thinh.smartgym.recommendation.service.RecommendationService;
import com.thinh.smartgym.security.AuthenticatedUserPrincipal;
import com.thinh.smartgym.workout.plan.entity.WorkoutPlan;
import com.thinh.smartgym.workout.plan.entity.WorkoutPlanExercise;
import com.thinh.smartgym.workout.plan.entity.WorkoutDay;
import com.thinh.smartgym.workout.plan.repository.WorkoutPlanRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@SpringBootTest
class RecommendationIntegrationTest {

    private static final ZoneId BUSINESS_ZONE = ZoneId.of("Asia/Ho_Chi_Minh");

    @Autowired
    private RecommendationService recommendationService;
    @Autowired
    private ObjectMapper objectMapper;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private MemberProfileRepository profileRepository;
    @Autowired
    private MembershipPackageRepository packageRepository;
    @Autowired
    private MemberSubscriptionRepository subscriptionRepository;
    @Autowired
    private ExerciseRepository exerciseRepository;
    @Autowired
    private WorkoutPlanRepository workoutPlanRepository;
    @MockitoSpyBean
    private AiRecommendationRepository recommendationRepository;
    @Autowired
    private JdbcTemplate jdbcTemplate;
    @Autowired
    private Clock clock;
    @MockitoBean
    private AiRecommendationClient aiClient;

    @Test
    void generateSuccessPersistsDraftGraphAndLatestIsOwnerScoped() throws Exception {
        TestMember owner = member("success", (byte) 1, (byte) 1);
        TestMember other = member("other");
        Exercise exercise = exercise("Integration Push Up");
        AiRecommendationResponse response = fixture("valid-recommendation-response.json", exercise.getId());
        when(aiClient.requestRecommendation(any())).thenReturn(response);

        RecommendationResponse generated = recommendationService.generate(owner.principal());

        assertThat(generated.recommendationSource()).isEqualTo(WorkoutPlanSource.AI_GENERATED);
        assertThat(generated.workoutPlanStatus()).isEqualTo("DRAFT");
        assertThat(generated.warningCode()).isNull();
        assertThat(workoutPlanRepository.findById(generated.workoutPlanId())).isPresent()
                .get().extracting(WorkoutPlan::getStatus).isEqualTo(com.thinh.smartgym.common.enums.WorkoutPlanStatus.DRAFT);
        assertThat(recommendationRepository.findTopByMember_IdOrderByCreatedAtDesc(owner.user().getId()))
                .isPresent().get().extracting(AiRecommendation::getMember)
                .extracting(User::getId).isEqualTo(owner.user().getId());
        assertThat(recommendationService.getLatest(owner.principal()).recommendationId())
                .isEqualTo(generated.recommendationId());
        assertThatThrownBy(() -> recommendationService.getLatest(other.principal()))
                .isInstanceOf(BusinessException.class)
                .extracting(exception -> ((BusinessException) exception).getErrorCode())
                .isEqualTo(ErrorCode.CURRENT_WORKOUT_PLAN_NOT_FOUND);
    }

    @Test
    void fallbackTimeoutPersistsFallbackWarningAndKeepsCalculatedTargets() throws Exception {
        TestMember member = member("timeout");
        Exercise exercise = exercise("Integration Timeout Exercise");
        when(aiClient.requestRecommendation(any())).thenThrow(
                new com.thinh.smartgym.recommendation.ai.port.AiProviderException(
                        com.thinh.smartgym.recommendation.ai.port.AiProviderException.Failure.TIMEOUT,
                        "test timeout"));

        RecommendationResponse response = recommendationService.generate(member.principal());

        assertThat(response.recommendationSource()).isEqualTo(WorkoutPlanSource.FALLBACK_TEMPLATE);
        assertThat(response.warningCode()).isEqualTo("AI_TIMEOUT");
        assertThat(response.calculatedTargets()).isNotNull();
        assertThat(response.aiSuggestion().workoutSchedule()).isNotEmpty();
        assertThat(response.aiSuggestion().nutritionPlan().mealStructure()).hasSize(3);
    }

    @Test
    void fallbackFailureReturnsAi001AndLeavesNoRecommendation() throws Exception {
        TestMember member = member("fallback-failure");
        MemberProfile profile = profileRepository.findByUser_Id(member.user().getId()).orElseThrow();
        profile.setFoodAllergies(Set.of("yến mạch"));
        profileRepository.saveAndFlush(profile);
        when(aiClient.requestRecommendation(any())).thenThrow(
                new com.thinh.smartgym.recommendation.ai.port.AiProviderException(
                        com.thinh.smartgym.recommendation.ai.port.AiProviderException.Failure.INVALID_RESPONSE,
                        "invalid"));
        // The allergy makes the fallback nutrition template unsafe, so no plan is created.

        assertThatThrownBy(() -> recommendationService.generate(member.principal()))
                .isInstanceOf(BusinessException.class)
                .satisfies(exception -> {
                    BusinessException businessException = (BusinessException) exception;
                    assertThat(businessException.getErrorCode()).isEqualTo(ErrorCode.RECOMMENDATION_GENERATION_FAILED);
                    assertThat(businessException.getDetails().toString()).contains("recommendationPersisted=false");
                });
        assertThat(count("SELECT COUNT(*) FROM workout_plans WHERE member_id = ?", member.user().getId())).isZero();
        assertThat(count("SELECT COUNT(*) FROM workout_days WHERE workout_plan_id IN (SELECT id FROM workout_plans WHERE member_id = ?)", member.user().getId())).isZero();
        assertThat(count("SELECT COUNT(*) FROM workout_plan_exercises WHERE workout_day_id IN (SELECT id FROM workout_days WHERE workout_plan_id IN (SELECT id FROM workout_plans WHERE member_id = ?))", member.user().getId())).isZero();
        assertThat(count("SELECT COUNT(*) FROM ai_recommendations WHERE member_id = ?", member.user().getId())).isZero();
        assertThat(count("SELECT COUNT(*) FROM nutrition_meal_suggestions WHERE recommendation_id IN (SELECT id FROM ai_recommendations WHERE member_id = ?)", member.user().getId())).isZero();
    }

    @Test
    void persistenceFailureAfterWorkoutPlanFlushRollsBackEntireGraph() throws Exception {
        TestMember member = member("persist-rollback", (byte) 1, (byte) 1);
        Exercise exercise = exercise("Integration Persistence Rollback Exercise");
        when(aiClient.requestRecommendation(any())).thenReturn(
                fixture("valid-recommendation-response.json", exercise.getId()));
        org.mockito.Mockito.doThrow(new org.springframework.dao.DataIntegrityViolationException("forced recommendation flush failure"))
                .when(recommendationRepository).saveAndFlush(any(AiRecommendation.class));

        assertThatThrownBy(() -> recommendationService.generate(member.principal()))
                .isInstanceOf(BusinessException.class)
                .extracting(exception -> ((BusinessException) exception).getErrorCode())
                .isEqualTo(ErrorCode.RECOMMENDATION_GENERATION_FAILED);

        assertThat(count("SELECT COUNT(*) FROM workout_plans WHERE member_id = ?", member.user().getId())).isZero();
        assertThat(count("SELECT COUNT(*) FROM workout_days WHERE workout_plan_id IN (SELECT id FROM workout_plans WHERE member_id = ?)", member.user().getId())).isZero();
        assertThat(count("SELECT COUNT(*) FROM workout_plan_exercises WHERE workout_day_id IN (SELECT id FROM workout_days WHERE workout_plan_id IN (SELECT id FROM workout_plans WHERE member_id = ?))", member.user().getId())).isZero();
        assertThat(count("SELECT COUNT(*) FROM ai_recommendations WHERE member_id = ?", member.user().getId())).isZero();
        assertThat(count("SELECT COUNT(*) FROM nutrition_meal_suggestions WHERE recommendation_id IN (SELECT id FROM ai_recommendations WHERE member_id = ?)", member.user().getId())).isZero();
    }

    @Test
    void generateAgainKeepsOldRecommendationAndCreatesNewDraft() throws Exception {
        TestMember member = member("regenerate", (byte) 1, (byte) 1);
        Exercise exercise = exercise("Integration Regenerate Exercise");
        when(aiClient.requestRecommendation(any())).thenReturn(
                fixture("valid-recommendation-response.json", exercise.getId()));

        RecommendationResponse first = recommendationService.generate(member.principal());
        RecommendationResponse second = recommendationService.generate(member.principal());

        assertThat(second.recommendationId()).isNotEqualTo(first.recommendationId());
        assertThat(second.workoutPlanId()).isNotEqualTo(first.workoutPlanId());
        assertThat(recommendationRepository.findAll()).filteredOn(item -> item.getMember().getId().equals(member.user().getId()))
                .hasSize(2);
    }

    private TestMember member(String prefix) {
        return member(prefix, (byte) 3, (byte) 3);
    }

    private TestMember member(String prefix, byte workoutDays, byte mealsPerDay) {
        String suffix = prefix + "-" + UUID.randomUUID();
        User user = userRepository.saveAndFlush(new User(
                "Recommendation " + prefix, "recommendation-" + suffix + "@test.local", "hash", AccountStatus.ACTIVE));
        profileRepository.saveAndFlush(new MemberProfile(
                user, Gender.MALE, LocalDate.of(1995, 1, 1), new BigDecimal("175"), new BigDecimal("70"),
                FitnessGoal.MUSCLE_GAIN, FitnessLevel.INTERMEDIATE, ActivityLevel.MODERATELY_ACTIVE,
                workoutDays, (short) 60, DietaryPreference.OMNIVORE, mealsPerDay));
        MembershipPackage membershipPackage = packageRepository.saveAndFlush(new MembershipPackage(
                "Recommendation Package " + suffix, "recommendation-package-" + suffix,
                "Integration package", (byte) 1, new BigDecimal("100000.00")));
        MemberSubscription subscription = new MemberSubscription(user, membershipPackage);
        subscription.approve(user, clock.instant(), LocalDate.now(clock.withZone(BUSINESS_ZONE)).minusDays(1));
        subscriptionRepository.saveAndFlush(subscription);
        return new TestMember(user);
    }

    private Exercise exercise(String name) {
        String uniqueName = name + " " + UUID.randomUUID();
        return exerciseRepository.saveAndFlush(new Exercise(
                uniqueName, uniqueName.toLowerCase().replace(' ', '-'), MuscleGroup.CHEST, Set.of(), MovementPattern.PUSH,
                Set.of(BodyRegion.UPPER_BODY), Set.of(), DifficultyLevel.BEGINNER, Set.of(), "Perform safely."));
    }

    private AiRecommendationResponse fixture(String name, Long exerciseId) throws Exception {
        JsonNode root = objectMapper.readTree(getClass().getResourceAsStream("/ai/" + name));
        ((com.fasterxml.jackson.databind.node.ObjectNode) root.path("workoutSchedule").get(0)
                .path("exercises").get(0)).put("exerciseId", exerciseId);
        return objectMapper.treeToValue(root, AiRecommendationResponse.class);
    }

    private int count(String sql, Long memberId) {
        return jdbcTemplate.queryForObject(sql, Integer.class, memberId);
    }

    private record TestMember(User user) {
        AuthenticatedUserPrincipal principal() {
            Role role = new Role(RoleName.ROLE_MEMBER);
            role.setId(1L);
            user.attachUserRole(new com.thinh.smartgym.auth.entity.UserRole(user, role));
            return AuthenticatedUserPrincipal.from(user);
        }
    }
}
