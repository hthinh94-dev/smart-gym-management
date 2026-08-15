package com.thinh.smartgym.exercise.entity;

import com.thinh.smartgym.common.enums.BodyRegion;
import com.thinh.smartgym.common.enums.ContraindicationTag;
import com.thinh.smartgym.common.enums.DifficultyLevel;
import com.thinh.smartgym.common.enums.Equipment;
import com.thinh.smartgym.common.enums.MovementPattern;
import com.thinh.smartgym.common.enums.MuscleGroup;
import com.thinh.smartgym.common.persistence.BaseEntity;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.Hibernate;

import java.util.LinkedHashSet;
import java.util.Objects;
import java.util.Set;

@Entity
@Table(name = "exercises", uniqueConstraints = {
        @UniqueConstraint(name = "uk_exercises_normalized_name", columnNames = "normalized_name")
})
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Exercise extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "name", nullable = false, length = 150)
    private String name;

    @Column(name = "normalized_name", nullable = false, unique = true, length = 150)
    private String normalizedName;

    @Enumerated(EnumType.STRING)
    @Column(name = "primary_muscle_group", nullable = false, length = 50)
    private MuscleGroup primaryMuscleGroup;

    @ElementCollection(fetch = FetchType.LAZY)
    @CollectionTable(name = "exercise_secondary_muscles", joinColumns = @JoinColumn(name = "exercise_id"))
    @Enumerated(EnumType.STRING)
    @Column(name = "muscle_group", nullable = false, length = 50)
    private Set<MuscleGroup> secondaryMuscleGroups = new LinkedHashSet<>();

    @Enumerated(EnumType.STRING)
    @Column(name = "movement_pattern", nullable = false, length = 50)
    private MovementPattern movementPattern;

    @ElementCollection(fetch = FetchType.LAZY)
    @CollectionTable(name = "exercise_target_body_regions", joinColumns = @JoinColumn(name = "exercise_id"))
    @Enumerated(EnumType.STRING)
    @Column(name = "body_region", nullable = false, length = 50)
    private Set<BodyRegion> targetBodyRegions = new LinkedHashSet<>();

    @ElementCollection(fetch = FetchType.LAZY)
    @CollectionTable(name = "exercise_equipment", joinColumns = @JoinColumn(name = "exercise_id"))
    @Enumerated(EnumType.STRING)
    @Column(name = "equipment", nullable = false, length = 50)
    private Set<Equipment> equipmentRequired = new LinkedHashSet<>();

    @Enumerated(EnumType.STRING)
    @Column(name = "difficulty_level", nullable = false, length = 20)
    private DifficultyLevel difficultyLevel;

    @ElementCollection(fetch = FetchType.LAZY)
    @CollectionTable(name = "exercise_contraindication_tags", joinColumns = @JoinColumn(name = "exercise_id"))
    @Enumerated(EnumType.STRING)
    @Column(name = "contraindication_tag", nullable = false, length = 80)
    private Set<ContraindicationTag> contraindicationTags = new LinkedHashSet<>();

    @Column(name = "instruction_text", nullable = false, columnDefinition = "TEXT")
    private String instructionText;

    @Column(name = "is_active", nullable = false)
    private boolean active = true;

    public Exercise(
            String name,
            String normalizedName,
            MuscleGroup primaryMuscleGroup,
            Set<MuscleGroup> secondaryMuscleGroups,
            MovementPattern movementPattern,
            Set<BodyRegion> targetBodyRegions,
            Set<Equipment> equipmentRequired,
            DifficultyLevel difficultyLevel,
            Set<ContraindicationTag> contraindicationTags,
            String instructionText
    ) {
        update(
                name,
                normalizedName,
                primaryMuscleGroup,
                secondaryMuscleGroups,
                movementPattern,
                targetBodyRegions,
                equipmentRequired,
                difficultyLevel,
                contraindicationTags,
                instructionText
        );
    }

    public void update(
            String name,
            String normalizedName,
            MuscleGroup primaryMuscleGroup,
            Set<MuscleGroup> secondaryMuscleGroups,
            MovementPattern movementPattern,
            Set<BodyRegion> targetBodyRegions,
            Set<Equipment> equipmentRequired,
            DifficultyLevel difficultyLevel,
            Set<ContraindicationTag> contraindicationTags,
            String instructionText
    ) {
        this.name = Objects.requireNonNull(name);
        this.normalizedName = Objects.requireNonNull(normalizedName);
        this.primaryMuscleGroup = Objects.requireNonNull(primaryMuscleGroup);
        this.secondaryMuscleGroups = copyOf(secondaryMuscleGroups);
        this.movementPattern = Objects.requireNonNull(movementPattern);
        this.targetBodyRegions = copyOf(targetBodyRegions);
        this.equipmentRequired = copyOf(equipmentRequired);
        this.difficultyLevel = Objects.requireNonNull(difficultyLevel);
        this.contraindicationTags = copyOf(contraindicationTags);
        this.instructionText = Objects.requireNonNull(instructionText);
    }

    public void deactivate() {
        active = false;
    }

    private static <T> Set<T> copyOf(Set<T> values) {
        return values == null ? new LinkedHashSet<>() : new LinkedHashSet<>(values);
    }

    @Override
    public boolean equals(Object object) {
        if (this == object) return true;
        if (object == null || Hibernate.getClass(this) != Hibernate.getClass(object)) return false;
        Exercise other = (Exercise) object;
        return id != null && Objects.equals(id, other.id);
    }

    @Override
    public int hashCode() {
        return Hibernate.getClass(this).hashCode();
    }
}
