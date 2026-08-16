package com.thinh.smartgym.workout.plan.fallback;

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
import com.thinh.smartgym.common.enums.WorkoutPlanSource;
import com.thinh.smartgym.common.enums.WorkoutPlanStatus;
import com.thinh.smartgym.exercise.entity.Exercise;
import com.thinh.smartgym.member.entity.MemberProfile;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RuleBasedWorkoutPlanGeneratorTest {

    @Mock
    private ExerciseWhitelistService whitelistService;

    @Mock
    private WorkoutPlanDraftValidator validator;

    private RuleBasedWorkoutPlanGenerator generator;

    @BeforeEach
    void setUp() {
        generator = new RuleBasedWorkoutPlanGenerator(whitelistService, validator);
    }

    @Test
    void generate_createsDraftWithExpectedDaysAndNoDuplicateWithinDay() {
        MemberProfile profile = profile((byte) 3, FitnessGoal.MUSCLE_GAIN, FitnessLevel.INTERMEDIATE);
        when(whitelistService.findSafeExercises(profile))
                .thenReturn(List.of(exercise(1L, "Squat"), exercise(2L, "Row"), exercise(3L, "Press")));

        var result = generator.generate(profile);

        assertThat(result).isPresent();
        var draft = result.orElseThrow();
        assertThat(draft.status()).isEqualTo(WorkoutPlanStatus.DRAFT);
        assertThat(draft.recommendationSource()).isEqualTo(WorkoutPlanSource.FALLBACK_TEMPLATE);
        assertThat(draft.goal()).isEqualTo(FitnessGoal.BULK);
        assertThat(draft.workoutDays()).hasSize(3);
        assertThat(draft.workoutDays()).extracting(day -> day.dayNumber()).containsExactly(1, 2, 3);
        assertThat(draft.workoutDays()).allSatisfy(day -> {
            assertThat(day.exercises()).hasSize(3);
            assertThat(day.exercises()).extracting(item -> item.exerciseId()).doesNotHaveDuplicates();
            assertThat(day.exercises()).allSatisfy(item -> {
                assertThat(item.plannedSets()).isEqualTo(4);
                assertThat(item.plannedRpe()).isEqualByComparingTo("7.5");
            });
        });
        verify(validator).validate(eq(draft), eq(3), eq(Set.of(1L, 2L, 3L)));
    }

    @Test
    void generate_emptyWhitelistReturnsUnavailableWithoutPartialDraft() {
        MemberProfile profile = profile((byte) 4, FitnessGoal.WEIGHT_LOSS, FitnessLevel.BEGINNER);
        when(whitelistService.findSafeExercises(profile)).thenReturn(List.of());

        assertThat(generator.generate(profile)).isEmpty();

        verify(validator, never()).validate(any(), any(Integer.class), any());
    }

    @Test
    void generate_usesSessionDurationToLimitExerciseCountAndStableRotation() {
        MemberProfile profile = profile((byte) 2, FitnessGoal.MAINTAIN, FitnessLevel.ADVANCED);
        profile.setMaxSessionMinutes((short) 24);
        when(whitelistService.findSafeExercises(profile)).thenReturn(List.of(
                exercise(1L, "Squat"), exercise(2L, "Row"), exercise(3L, "Press")
        ));

        var draft = generator.generate(profile).orElseThrow();

        assertThat(draft.workoutDays().get(0).exercises())
                .extracting(item -> item.exerciseId()).containsExactly(1L, 2L);
        assertThat(draft.workoutDays().get(1).exercises())
                .extracting(item -> item.exerciseId()).containsExactly(2L, 3L);
    }

    private MemberProfile profile(Byte days, FitnessGoal goal, FitnessLevel level) {
        User member = new User("Member", "member@generator.test", "hash", AccountStatus.ACTIVE);
        return new MemberProfile(
                member, Gender.MALE, LocalDate.of(2000, 1, 1),
                new BigDecimal("175"), new BigDecimal("70"), goal, level,
                ActivityLevel.MODERATELY_ACTIVE, days, (short) 60, DietaryPreference.OMNIVORE, (byte) 3
        );
    }

    private Exercise exercise(Long id, String name) {
        Exercise exercise = new Exercise(
                name, name.toLowerCase(), MuscleGroup.FULL_BODY, Set.of(), MovementPattern.PUSH,
                Set.of(BodyRegion.FULL_BODY), Set.of(), DifficultyLevel.BEGINNER,
                Set.of(), "Follow the exercise instructions."
        );
        ReflectionTestUtils.setField(exercise, "id", id);
        return exercise;
    }
}
