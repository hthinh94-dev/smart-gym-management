package com.thinh.smartgym.workout.plan.entity;

import com.thinh.smartgym.auth.entity.User;
import com.thinh.smartgym.common.enums.AccountStatus;
import com.thinh.smartgym.common.enums.FitnessGoal;
import com.thinh.smartgym.common.enums.WorkoutPlanSource;
import com.thinh.smartgym.common.enums.WorkoutPlanStatus;
import jakarta.persistence.Table;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class WorkoutDayTest {

    @Test
    void mappingAndDayNumberBoundariesMatchV5() {
        Table table = WorkoutDay.class.getAnnotation(Table.class);
        assertThat(table.name()).isEqualTo("workout_days");
        assertThat(table.uniqueConstraints()).extracting(constraint -> constraint.name())
                .containsExactly("uk_workout_days_plan_number");
        WorkoutPlan plan = plan();

        assertThat(new WorkoutDay(plan, 1, "Day 1", "Push").getDayNumber()).isEqualTo((byte) 1);
        assertThat(new WorkoutDay(plan, 7, "Day 7", "Recovery").getDayNumber()).isEqualTo((byte) 7);
        assertThatThrownBy(() -> new WorkoutDay(plan, 0, "Invalid", null))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new WorkoutDay(plan, 8, "Invalid", null))
                .isInstanceOf(IllegalArgumentException.class);
    }

    private WorkoutPlan plan() {
        User member = new User("Member", "workout-day@test.local", "hash", AccountStatus.ACTIVE);
        return new WorkoutPlan(member, "Plan", "Full Body", FitnessGoal.MAINTAIN, null,
                WorkoutPlanStatus.DRAFT, WorkoutPlanSource.MANUAL, null);
    }
}
