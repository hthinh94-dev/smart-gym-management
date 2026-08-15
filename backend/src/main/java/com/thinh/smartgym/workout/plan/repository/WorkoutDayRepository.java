package com.thinh.smartgym.workout.plan.repository;

import com.thinh.smartgym.workout.plan.entity.WorkoutDay;
import org.springframework.data.jpa.repository.JpaRepository;

public interface WorkoutDayRepository extends JpaRepository<WorkoutDay, Long> {
}
