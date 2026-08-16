package com.thinh.smartgym.workout.plan.repository;

import com.thinh.smartgym.auth.entity.User;
import com.thinh.smartgym.auth.repository.UserRepository;
import com.thinh.smartgym.common.enums.AccountStatus;
import com.thinh.smartgym.common.enums.BodyRegion;
import com.thinh.smartgym.common.enums.DifficultyLevel;
import com.thinh.smartgym.common.enums.FitnessGoal;
import com.thinh.smartgym.common.enums.MovementPattern;
import com.thinh.smartgym.common.enums.MuscleGroup;
import com.thinh.smartgym.common.enums.WorkoutPlanSource;
import com.thinh.smartgym.common.enums.WorkoutPlanStatus;
import com.thinh.smartgym.exercise.entity.Exercise;
import com.thinh.smartgym.exercise.repository.ExerciseRepository;
import com.thinh.smartgym.workout.plan.entity.WorkoutDay;
import com.thinh.smartgym.workout.plan.entity.WorkoutPlan;
import com.thinh.smartgym.workout.plan.entity.WorkoutPlanExercise;
import jakarta.persistence.EntityManager;
import org.hibernate.SessionFactory;
import org.hibernate.stat.Statistics;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Set;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@Transactional
class WorkoutPlanRepositoryTest {

    @Autowired
    private WorkoutPlanRepository workoutPlanRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ExerciseRepository exerciseRepository;

    @Autowired
    private EntityManager entityManager;

    @Test
    void detailedCurrentQueryEnforcesOwnershipAndLoadsNestedGraphWithoutNPlusOne() {
        User owner = userRepository.save(member("owner"));
        User other = userRepository.save(member("other"));
        Exercise inactiveExercise = exerciseRepository.save(exercise());
        inactiveExercise.deactivate();

        WorkoutPlan active = new WorkoutPlan(owner, "Current Strength", "Upper/Lower", FitnessGoal.BULK,
                "Current plan", WorkoutPlanStatus.ACTIVE, WorkoutPlanSource.MANUAL,
                Instant.parse("2026-08-15T03:00:00Z"));
        WorkoutDay day = new WorkoutDay(active, 1, "Upper", "Back");
        active.addWorkoutDay(day);
        day.addPlanExercise(new WorkoutPlanExercise(day, inactiveExercise, 1, 4, 8,
                new BigDecimal("8.0"), 120, "Keep historical reference"));
        workoutPlanRepository.saveAndFlush(active);

        workoutPlanRepository.saveAndFlush(new WorkoutPlan(owner, "Draft", "Full Body", FitnessGoal.MAINTAIN,
                null, WorkoutPlanStatus.DRAFT, WorkoutPlanSource.AI_GENERATED, null));
        entityManager.clear();

        Statistics statistics = entityManager.getEntityManagerFactory().unwrap(SessionFactory.class).getStatistics();
        boolean wasEnabled = statistics.isStatisticsEnabled();
        statistics.setStatisticsEnabled(true);
        statistics.clear();
        try {
            WorkoutPlan loaded = workoutPlanRepository
                    .findDetailedByMemberIdAndStatus(owner.getId(), WorkoutPlanStatus.ACTIVE)
                    .orElseThrow();

            assertThat(loaded.getId()).isEqualTo(active.getId());
            assertThat(loaded.getWorkoutDays()).hasSize(1);
            assertThat(loaded.getWorkoutDays().iterator().next().getPlanExercises()).hasSize(1);
            assertThat(loaded.getWorkoutDays().iterator().next().getPlanExercises().iterator().next()
                    .getExercise().getName()).isEqualTo("Historical Row");
            assertThat(statistics.getPrepareStatementCount()).isEqualTo(1);
            assertThat(workoutPlanRepository
                    .findDetailedByMemberIdAndStatus(other.getId(), WorkoutPlanStatus.ACTIVE)).isEmpty();
        } finally {
            statistics.setStatisticsEnabled(wasEnabled);
        }
    }

    @Test
    void activationQueriesSnapshotAndLockAllPlansWithinMemberBoundary() {
        User owner = userRepository.save(member("activation-owner"));
        User other = userRepository.save(member("activation-other"));
        WorkoutPlan ownerDraft = workoutPlanRepository.saveAndFlush(new WorkoutPlan(
                owner, "Owner Draft", "Full Body", FitnessGoal.MAINTAIN,
                null, WorkoutPlanStatus.DRAFT, WorkoutPlanSource.MANUAL, null));
        workoutPlanRepository.saveAndFlush(new WorkoutPlan(
                other, "Other Draft", "Full Body", FitnessGoal.MAINTAIN,
                null, WorkoutPlanStatus.DRAFT, WorkoutPlanSource.MANUAL, null));
        entityManager.clear();

        assertThat(workoutPlanRepository.findLockSnapshotsByMemberId(owner.getId()))
                .extracting(snapshot -> snapshot.id())
                .containsExactly(ownerDraft.getId());
        List<WorkoutPlan> locked = workoutPlanRepository.findAllByMemberIdForUpdate(owner.getId());
        assertThat(locked).extracting(WorkoutPlan::getId).containsExactly(ownerDraft.getId());
        assertThat(workoutPlanRepository.findDetailedByIdAndMemberId(ownerDraft.getId(), owner.getId()))
                .isPresent();
        assertThat(workoutPlanRepository.findDetailedByIdAndMemberId(ownerDraft.getId(), other.getId()))
                .isEmpty();
    }

    private User member(String suffix) {
        return new User("Workout " + suffix,
                "workout-" + suffix + "-" + UUID.randomUUID() + "@test.local",
                "hash", AccountStatus.ACTIVE);
    }

    private Exercise exercise() {
        String suffix = UUID.randomUUID().toString();
        return new Exercise("Historical Row", "historical-row-" + suffix, MuscleGroup.BACK,
                Set.of(), MovementPattern.PULL, Set.of(BodyRegion.UPPER_BODY), Set.of(),
                DifficultyLevel.BEGINNER, Set.of(), "Pull with control.");
    }
}
