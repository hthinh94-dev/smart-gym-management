package com.thinh.smartgym.workout.plan.fallback;

import com.thinh.smartgym.auth.entity.User;
import com.thinh.smartgym.common.enums.AccountStatus;
import com.thinh.smartgym.common.enums.ActivityLevel;
import com.thinh.smartgym.common.enums.BodyRegion;
import com.thinh.smartgym.common.enums.ContraindicationTag;
import com.thinh.smartgym.common.enums.DietaryPreference;
import com.thinh.smartgym.common.enums.DifficultyLevel;
import com.thinh.smartgym.common.enums.Equipment;
import com.thinh.smartgym.common.enums.FitnessGoal;
import com.thinh.smartgym.common.enums.FitnessLevel;
import com.thinh.smartgym.common.enums.Gender;
import com.thinh.smartgym.common.enums.MovementPattern;
import com.thinh.smartgym.common.enums.MuscleGroup;
import com.thinh.smartgym.exercise.entity.Exercise;
import com.thinh.smartgym.exercise.repository.ExerciseRepository;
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
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ExerciseWhitelistServiceTest {

    @Mock
    private ExerciseRepository exerciseRepository;

    private ExerciseWhitelistService service;

    @BeforeEach
    void setUp() {
        service = new ExerciseWhitelistService(exerciseRepository);
    }

    @Test
    void findSafeExercises_filtersInactiveAndMissingEquipment() {
        Exercise safe = exercise(1L, "Dumbbell Row", MuscleGroup.BACK,
                Set.of(Equipment.DUMBBELL), Set.of());
        Exercise inactive = exercise(2L, "Inactive Row", MuscleGroup.BACK,
                Set.of(Equipment.DUMBBELL), Set.of());
        inactive.deactivate();
        Exercise missingEquipment = exercise(3L, "Cable Row", MuscleGroup.BACK,
                Set.of(Equipment.CABLE), Set.of());
        when(exerciseRepository.findAllByActiveTrueOrderByIdAsc())
                .thenReturn(List.of(safe, inactive, missingEquipment));

        List<Exercise> result = service.findSafeExercises(profile(
                Set.of(Equipment.DUMBBELL), Set.of(), Set.of(MuscleGroup.BACK)));

        assertThat(result).containsExactly(safe);
    }

    @Test
    void findSafeExercises_filtersInjuryContraindication() {
        Exercise unsafe = exercise(1L, "Barbell Squat", MuscleGroup.LEGS,
                Set.of(Equipment.BARBELL), Set.of(ContraindicationTag.KNEE_FLEXION_LIMITED));
        Exercise safe = exercise(2L, "Hip Hinge", MuscleGroup.GLUTES,
                Set.of(Equipment.BARBELL), Set.of());
        when(exerciseRepository.findAllByActiveTrueOrderByIdAsc()).thenReturn(List.of(unsafe, safe));

        List<Exercise> result = service.findSafeExercises(profile(
                Set.of(Equipment.BARBELL),
                Set.of(ContraindicationTag.KNEE_FLEXION_LIMITED),
                Set.of(MuscleGroup.GLUTES)));

        assertThat(result).containsExactly(safe);
    }

    @Test
    void findSafeExercises_prioritizesTargetMusclesThenUsesStableIdOrder() {
        Exercise chest = exercise(3L, "Chest Press", MuscleGroup.CHEST, Set.of(), Set.of());
        Exercise backSecond = exercise(2L, "Lat Pulldown", MuscleGroup.BACK, Set.of(), Set.of());
        Exercise backFirst = exercise(1L, "Dumbbell Row", MuscleGroup.BACK, Set.of(), Set.of());
        when(exerciseRepository.findAllByActiveTrueOrderByIdAsc())
                .thenReturn(List.of(chest, backSecond, backFirst));

        List<Exercise> result = service.findSafeExercises(profile(
                Set.of(), Set.of(), Set.of(MuscleGroup.BACK)));

        assertThat(result).extracting(Exercise::getId).containsExactly(1L, 2L, 3L);
    }

    private MemberProfile profile(
            Set<Equipment> equipment,
            Set<ContraindicationTag> injuries,
            Set<MuscleGroup> targetMuscles
    ) {
        User member = new User("Member", "member@fallback.test", "hash", AccountStatus.ACTIVE);
        MemberProfile profile = new MemberProfile(
                member, Gender.MALE, LocalDate.of(2000, 1, 1),
                new BigDecimal("175"), new BigDecimal("70"), FitnessGoal.MAINTAIN,
                FitnessLevel.BEGINNER, ActivityLevel.MODERATELY_ACTIVE, (byte) 3, (short) 60,
                DietaryPreference.OMNIVORE, (byte) 3
        );
        profile.setAvailableEquipment(equipment);
        profile.setInjuryConstraints(injuries);
        profile.setTargetMuscleGroups(targetMuscles);
        return profile;
    }

    private Exercise exercise(
            Long id,
            String name,
            MuscleGroup muscleGroup,
            Set<Equipment> equipment,
            Set<ContraindicationTag> contraindications
    ) {
        Exercise exercise = new Exercise(
                name, name.toLowerCase(), muscleGroup, Set.of(), MovementPattern.PUSH,
                Set.of(BodyRegion.UPPER_BODY), equipment, DifficultyLevel.BEGINNER,
                contraindications, "Follow the exercise instructions."
        );
        ReflectionTestUtils.setField(exercise, "id", id);
        return exercise;
    }
}
