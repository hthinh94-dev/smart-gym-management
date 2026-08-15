package com.thinh.smartgym.workout.plan.entity;

import com.thinh.smartgym.auth.entity.User;
import com.thinh.smartgym.common.enums.AccountStatus;
import com.thinh.smartgym.common.enums.FitnessGoal;
import com.thinh.smartgym.common.enums.WorkoutPlanSource;
import com.thinh.smartgym.common.enums.WorkoutPlanStatus;
import jakarta.persistence.Column;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class WorkoutPlanTest {

    @Test
    void mappingMatchesV5AndDoesNotCascadeToMember() throws Exception {
        assertThat(WorkoutPlan.class.getAnnotation(Table.class).name()).isEqualTo("workout_plans");
        assertThat(WorkoutPlan.class.getDeclaredField("member").getAnnotation(JoinColumn.class).name())
                .isEqualTo("member_id");
        assertThat(WorkoutPlan.class.getDeclaredField("member").getAnnotation(ManyToOne.class).cascade())
                .isEmpty();
        assertThat(WorkoutPlan.class.getDeclaredField("version").isAnnotationPresent(Version.class)).isTrue();
        Column generated = WorkoutPlan.class.getDeclaredField("activeMemberKey").getAnnotation(Column.class);
        assertThat(generated.insertable()).isFalse();
        assertThat(generated.updatable()).isFalse();
    }

    @Test
    void planAcceptsOnlyGoalsSupportedByV5() {
        User member = member();
        WorkoutPlan plan = new WorkoutPlan(member, "Strength", "Upper/Lower", FitnessGoal.BULK,
                null, WorkoutPlanStatus.ACTIVE, WorkoutPlanSource.MANUAL, Instant.now());

        assertThat(plan.getMember()).isSameAs(member);
        assertThat(plan.getStatus()).isEqualTo(WorkoutPlanStatus.ACTIVE);
        assertThatThrownBy(() -> new WorkoutPlan(member, "Invalid", "Split", FitnessGoal.WEIGHT_LOSS,
                null, WorkoutPlanStatus.DRAFT, WorkoutPlanSource.MANUAL, null))
                .isInstanceOf(IllegalArgumentException.class);
    }

    private User member() {
        return new User("Member", "workout-plan@test.local", "hash", AccountStatus.ACTIVE);
    }
}
