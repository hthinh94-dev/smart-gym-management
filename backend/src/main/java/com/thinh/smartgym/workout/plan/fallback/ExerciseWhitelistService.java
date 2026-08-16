package com.thinh.smartgym.workout.plan.fallback;

import com.thinh.smartgym.common.enums.ContraindicationTag;
import com.thinh.smartgym.common.enums.Equipment;
import com.thinh.smartgym.common.enums.MuscleGroup;
import com.thinh.smartgym.exercise.entity.Exercise;
import com.thinh.smartgym.exercise.repository.ExerciseRepository;
import com.thinh.smartgym.member.entity.MemberProfile;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class ExerciseWhitelistService {

    private final ExerciseRepository exerciseRepository;

    @Transactional(readOnly = true)
    public List<Exercise> findSafeExercises(MemberProfile profile) {
        Objects.requireNonNull(profile, "profile is required");
        Set<Equipment> availableEquipment = nullSafe(profile.getAvailableEquipment());
        Set<ContraindicationTag> injuryConstraints = nullSafe(profile.getInjuryConstraints());
        Set<MuscleGroup> targetMuscles = nullSafe(profile.getTargetMuscleGroups());

        return exerciseRepository.findAllByActiveTrueOrderByIdAsc().stream()
                .filter(Exercise::isActive)
                .filter(exercise -> exercise.getId() != null && exercise.getId() > 0)
                .filter(exercise -> availableEquipment.containsAll(nullSafe(exercise.getEquipmentRequired())))
                .filter(exercise -> disjoint(injuryConstraints, nullSafe(exercise.getContraindicationTags())))
                .sorted(Comparator
                        .comparing((Exercise exercise) -> !targetMuscles.contains(exercise.getPrimaryMuscleGroup()))
                        .thenComparing(Exercise::getId)
                        .thenComparing(Exercise::getNormalizedName))
                .toList();
    }

    private boolean disjoint(Set<?> left, Set<?> right) {
        return left.stream().noneMatch(right::contains);
    }

    private <T> Set<T> nullSafe(Set<T> values) {
        return values == null ? Set.of() : values;
    }
}
