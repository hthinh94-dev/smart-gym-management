package com.thinh.smartgym.exercise.repository;

import com.thinh.smartgym.exercise.entity.Exercise;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;
import java.util.Optional;

public interface ExerciseRepository extends JpaRepository<Exercise, Long>, JpaSpecificationExecutor<Exercise> {

    Optional<Exercise> findByIdAndActiveTrue(Long id);

    boolean existsByNormalizedName(String normalizedName);

    boolean existsByNormalizedNameAndIdNot(String normalizedName, Long id);

    Optional<Exercise> findByNormalizedName(String normalizedName);

    @EntityGraph(attributePaths = {"equipmentRequired", "contraindicationTags"})
    List<Exercise> findAllByActiveTrueOrderByIdAsc();
}
