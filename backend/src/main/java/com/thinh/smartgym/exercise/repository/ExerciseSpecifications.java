package com.thinh.smartgym.exercise.repository;

import com.thinh.smartgym.common.enums.DifficultyLevel;
import com.thinh.smartgym.common.enums.Equipment;
import com.thinh.smartgym.common.enums.MuscleGroup;
import com.thinh.smartgym.exercise.entity.Exercise;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;

public final class ExerciseSpecifications {

    private ExerciseSpecifications() {
    }

    public static Specification<Exercise> activeLibrary(
            String normalizedSearch,
            MuscleGroup muscleGroup,
            Equipment equipment,
            DifficultyLevel difficulty
    ) {
        return library(true, normalizedSearch, muscleGroup, equipment, difficulty);
    }

    public static Specification<Exercise> adminLibrary(
            String normalizedSearch,
            MuscleGroup muscleGroup,
            Equipment equipment,
            DifficultyLevel difficulty
    ) {
        return library(false, normalizedSearch, muscleGroup, equipment, difficulty);
    }

    private static Specification<Exercise> library(
            boolean activeOnly,
            String normalizedSearch,
            MuscleGroup muscleGroup,
            Equipment equipment,
            DifficultyLevel difficulty
    ) {
        return (root, query, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (activeOnly) {
                predicates.add(criteriaBuilder.isTrue(root.get("active")));
            }

            if (normalizedSearch != null && !normalizedSearch.isBlank()) {
                predicates.add(criteriaBuilder.like(
                        criteriaBuilder.lower(root.get("normalizedName")),
                        "%" + escapeLike(normalizedSearch) + "%",
                        '\\'
                ));
            }
            if (muscleGroup != null) {
                Join<Exercise, MuscleGroup> secondary = root.join("secondaryMuscleGroups", JoinType.LEFT);
                predicates.add(criteriaBuilder.or(
                        criteriaBuilder.equal(root.get("primaryMuscleGroup"), muscleGroup),
                        criteriaBuilder.equal(secondary, muscleGroup)
                ));
                query.distinct(true);
            }
            if (equipment != null) {
                Join<Exercise, Equipment> equipmentJoin = root.join("equipmentRequired", JoinType.INNER);
                predicates.add(criteriaBuilder.equal(equipmentJoin, equipment));
                query.distinct(true);
            }
            if (difficulty != null) {
                predicates.add(criteriaBuilder.equal(root.get("difficultyLevel"), difficulty));
            }
            return criteriaBuilder.and(predicates.toArray(Predicate[]::new));
        };
    }

    private static String escapeLike(String value) {
        return value.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_");
    }
}
