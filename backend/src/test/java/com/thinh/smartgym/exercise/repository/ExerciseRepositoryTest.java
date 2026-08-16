package com.thinh.smartgym.exercise.repository;

import com.thinh.smartgym.common.enums.DifficultyLevel;
import com.thinh.smartgym.common.enums.Equipment;
import com.thinh.smartgym.common.enums.MuscleGroup;
import com.thinh.smartgym.common.enums.BodyRegion;
import com.thinh.smartgym.common.enums.MovementPattern;
import com.thinh.smartgym.exercise.entity.Exercise;
import org.hibernate.Hibernate;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@Transactional
class ExerciseRepositoryTest {

    @Autowired
    private ExerciseRepository exerciseRepository;

    @Test
    void migrationSeedsActiveLibraryAndStablePage() {
        var page = exerciseRepository.findAll(
                ExerciseSpecifications.activeLibrary("squat", MuscleGroup.LEGS, null, DifficultyLevel.BEGINNER),
                PageRequest.of(0, 10, Sort.by("normalizedName", "id"))
        );

        assertThat(page.getTotalElements()).isGreaterThanOrEqualTo(1);
        assertThat(page.getContent()).allMatch(exercise -> exercise.isActive());
    }

    @Test
    void bodyweightExercisesCanHaveEmptyEquipment() {
        var exercise = exerciseRepository.findByNormalizedName("push-up");

        assertThat(exercise).isPresent();
        assertThat(exercise.orElseThrow().getEquipmentRequired()).isEmpty();
    }

    @Test
    void filtersWorkIndividuallyAndCombinedWithoutDuplicateRows() {
        var musclePage = exerciseRepository.findAll(
                ExerciseSpecifications.activeLibrary(null, MuscleGroup.ARMS, null, null),
                PageRequest.of(0, 100, Sort.by("normalizedName", "id")));
        var equipmentPage = exerciseRepository.findAll(
                ExerciseSpecifications.activeLibrary(null, null, Equipment.BARBELL, null),
                PageRequest.of(0, 100, Sort.by("normalizedName", "id")));
        var combinedPage = exerciseRepository.findAll(
                ExerciseSpecifications.activeLibrary("press", MuscleGroup.SHOULDERS,
                        Equipment.DUMBBELL, DifficultyLevel.INTERMEDIATE),
                PageRequest.of(0, 100, Sort.by("normalizedName", "id")));

        assertThat(musclePage.getContent()).isNotEmpty();
        assertThat(equipmentPage.getContent()).allMatch(exercise ->
                exercise.getEquipmentRequired().contains(Equipment.BARBELL));
        assertThat(combinedPage.getContent()).extracting(Exercise::getId).doesNotHaveDuplicates();
        assertThat(combinedPage.getContent()).allMatch(exercise ->
                exercise.getNormalizedName().contains("press")
                        && exercise.getDifficultyLevel() == DifficultyLevel.INTERMEDIATE);
    }

    @Test
    void activeLibraryExcludesInactiveButAdminLibraryIncludesIt() {
        Exercise inactive = new Exercise("Day 22 Inactive", "day 22 inactive", MuscleGroup.CORE,
                java.util.Set.of(), MovementPattern.CARRY, java.util.Set.of(BodyRegion.CORE),
                java.util.Set.of(), DifficultyLevel.BEGINNER, java.util.Set.of(), "Giữ thân người ổn định.");
        inactive.deactivate();
        exerciseRepository.saveAndFlush(inactive);

        var activePage = exerciseRepository.findAll(
                ExerciseSpecifications.activeLibrary("day 22 inactive", null, null, null), PageRequest.of(0, 10));
        var adminPage = exerciseRepository.findAll(
                ExerciseSpecifications.adminLibrary("day 22 inactive", null, null, null), PageRequest.of(0, 10));

        assertThat(activePage).isEmpty();
        assertThat(adminPage.getContent()).singleElement().satisfies(exercise -> assertThat(exercise.isActive()).isFalse());
    }

    @Test
    void correctedBurpeeSecondaryMusclesMatchBusinessClassification() {
        Exercise burpee = exerciseRepository.findByNormalizedName("burpee").orElseThrow();

        assertThat(burpee.getSecondaryMuscleGroups())
                .contains(MuscleGroup.SHOULDERS)
                .doesNotContain(MuscleGroup.FULL_BODY);
    }

    @Test
    void fallbackWhitelistQueryLoadsSafetyMetadataAndExcludesInactiveExercises() {
        Exercise inactive = new Exercise("Fallback Inactive", "fallback inactive", MuscleGroup.CORE,
                java.util.Set.of(), MovementPattern.CARRY, java.util.Set.of(BodyRegion.CORE),
                java.util.Set.of(Equipment.DUMBBELL), DifficultyLevel.BEGINNER,
                java.util.Set.of(), "Keep the torso stable.");
        inactive.deactivate();
        exerciseRepository.saveAndFlush(inactive);

        var exercises = exerciseRepository.findAllByActiveTrueOrderByIdAsc();

        assertThat(exercises).isNotEmpty().allMatch(Exercise::isActive);
        assertThat(exercises).extracting(Exercise::getId).isSorted();
        assertThat(exercises).noneMatch(exercise -> exercise.getNormalizedName().equals("fallback inactive"));
        assertThat(exercises).allSatisfy(exercise -> {
            assertThat(Hibernate.isInitialized(exercise.getEquipmentRequired())).isTrue();
            assertThat(Hibernate.isInitialized(exercise.getContraindicationTags())).isTrue();
        });
    }
}
