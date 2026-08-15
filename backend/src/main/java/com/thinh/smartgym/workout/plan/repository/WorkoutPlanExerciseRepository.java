package com.thinh.smartgym.workout.plan.repository;

import com.thinh.smartgym.workout.plan.entity.WorkoutPlanExercise;
import org.springframework.data.jpa.repository.JpaRepository;

public interface WorkoutPlanExerciseRepository extends JpaRepository<WorkoutPlanExercise, Long> {
}
