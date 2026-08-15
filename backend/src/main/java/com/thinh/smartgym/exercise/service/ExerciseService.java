package com.thinh.smartgym.exercise.service;

import com.thinh.smartgym.common.enums.BodyRegion;
import com.thinh.smartgym.common.enums.ContraindicationTag;
import com.thinh.smartgym.common.enums.DifficultyLevel;
import com.thinh.smartgym.common.enums.Equipment;
import com.thinh.smartgym.common.enums.MuscleGroup;
import com.thinh.smartgym.common.enums.MovementPattern;
import com.thinh.smartgym.common.exception.BusinessException;
import com.thinh.smartgym.common.exception.ErrorCode;
import com.thinh.smartgym.common.response.PageResponse;
import com.thinh.smartgym.exercise.dto.ExerciseResponse;
import com.thinh.smartgym.exercise.dto.ExerciseUpsertRequest;
import com.thinh.smartgym.exercise.entity.Exercise;
import com.thinh.smartgym.exercise.repository.ExerciseRepository;
import com.thinh.smartgym.exercise.repository.ExerciseSpecifications;
import com.thinh.smartgym.security.AccountStatusGuard;
import com.thinh.smartgym.security.AuthenticatedUserPrincipal;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;

@Service
@RequiredArgsConstructor
public class ExerciseService {

    private static final Pattern WHITESPACE = Pattern.compile("\\s+", Pattern.UNICODE_CHARACTER_CLASS);
    private final ExerciseRepository exerciseRepository;
    private final AccountStatusGuard accountStatusGuard;

    @Transactional(readOnly = true)
    public PageResponse<ExerciseResponse> list(AuthenticatedUserPrincipal principal, int page, int size,
                                                String search, MuscleGroup muscleGroup, Equipment equipment,
                                                DifficultyLevel difficulty) {
        validateUser(principal);
        if (page < 0 || size < 1 || size > 100) {
            throw validation("page/size khong hop le", Map.of("page", page, "size", size));
        }
        var pageable = PageRequest.of(page, size,
                Sort.by(Sort.Order.asc("normalizedName"), Sort.Order.asc("id")));
        return PageResponse.from(exerciseRepository.findAll(
                ExerciseSpecifications.activeLibrary(normalizeNullable(search), muscleGroup, equipment, difficulty),
                pageable).map(this::toResponse));
    }

    @Transactional(readOnly = true)
    public PageResponse<ExerciseResponse> adminList(AuthenticatedUserPrincipal principal, int page, int size,
                                                     String search, MuscleGroup muscleGroup, Equipment equipment,
                                                     DifficultyLevel difficulty) {
        validateAdmin(principal);
        if (page < 0 || size < 1 || size > 100) {
            throw validation("page/size khong hop le", Map.of("page", page, "size", size));
        }
        var pageable = PageRequest.of(page, size,
                Sort.by(Sort.Order.asc("normalizedName"), Sort.Order.asc("id")));
        return PageResponse.from(exerciseRepository.findAll(
                ExerciseSpecifications.adminLibrary(normalizeNullable(search), muscleGroup, equipment, difficulty),
                pageable).map(this::toResponse));
    }

    @Transactional(readOnly = true)
    public ExerciseResponse getById(AuthenticatedUserPrincipal principal, Long id) {
        validateUser(principal);
        if (id == null || id < 1) throw validation("ID bai tap khong hop le", Map.of("field", "id"));
        return toResponse(exerciseRepository.findByIdAndActiveTrue(id).orElseThrow(this::notFound));
    }

    @Transactional
    public ExerciseResponse create(AuthenticatedUserPrincipal admin, ExerciseUpsertRequest request) {
        validateAdmin(admin);
        ValidatedInput input = validateAndNormalize(request);
        if (exerciseRepository.existsByNormalizedName(input.normalizedName())) throw duplicate(input.normalizedName());
        return toResponse(saveWithUniqueMapping(new Exercise(input.name(), input.normalizedName(),
                input.primaryMuscleGroup(), input.secondaryMuscleGroups(), input.movementPattern(),
                input.targetBodyRegions(), input.equipmentRequired(), input.difficultyLevel(),
                input.contraindicationTags(), input.instructionText())));
    }

    @Transactional
    public ExerciseResponse update(AuthenticatedUserPrincipal admin, Long id, ExerciseUpsertRequest request) {
        validateAdmin(admin);
        Exercise exercise = findAdminExercise(id);
        ValidatedInput input = validateAndNormalize(request);
        if (exerciseRepository.existsByNormalizedNameAndIdNot(input.normalizedName(), id)) {
            throw duplicate(input.normalizedName());
        }
        exercise.update(input.name(), input.normalizedName(), input.primaryMuscleGroup(), input.secondaryMuscleGroups(),
                input.movementPattern(), input.targetBodyRegions(), input.equipmentRequired(), input.difficultyLevel(),
                input.contraindicationTags(), input.instructionText());
        return toResponse(saveWithUniqueMapping(exercise));
    }

    @Transactional
    public ExerciseResponse deactivate(AuthenticatedUserPrincipal admin, Long id) {
        validateAdmin(admin);
        Exercise exercise = findAdminExercise(id);
        exercise.deactivate();
        return toResponse(exerciseRepository.saveAndFlush(exercise));
    }

    private Exercise saveWithUniqueMapping(Exercise exercise) {
        try {
            return exerciseRepository.saveAndFlush(exercise);
        } catch (DataIntegrityViolationException exception) {
            throw duplicate(exercise.getNormalizedName());
        }
    }

    private Exercise findAdminExercise(Long id) {
        if (id == null || id < 1) throw validation("ID bai tap khong hop le", Map.of("field", "id"));
        return exerciseRepository.findById(id).orElseThrow(this::notFound);
    }

    private ValidatedInput validateAndNormalize(ExerciseUpsertRequest request) {
        if (request == null) throw validation("Du lieu bai tap la bat buoc", Map.of("field", "request"));
        String name = normalizeRequired(request.name(), "name");
        String instructionText = normalizeRequired(request.instructionText(), "instructionText");
        Set<MuscleGroup> secondary = unique(request.secondaryMuscleGroups(), "secondaryMuscleGroups");
        Set<BodyRegion> regions = unique(request.targetBodyRegions(), "targetBodyRegions");
        Set<Equipment> equipment = unique(request.equipmentRequired(), "equipmentRequired");
        Set<ContraindicationTag> contraindications = unique(request.contraindicationTags(), "contraindicationTags");
        if (request.primaryMuscleGroup() == null || request.movementPattern() == null
                || request.difficultyLevel() == null) {
            throw validation("Truong enum bat buoc khong duoc rong", Map.of("field", "exerciseMetadata"));
        }
        if (regions.isEmpty()) throw validation("targetBodyRegions khong duoc rong", Map.of("field", "targetBodyRegions"));
        if (secondary.contains(request.primaryMuscleGroup())) {
            throw validation("secondaryMuscleGroups khong duoc trung primaryMuscleGroup", Map.of("field", "secondaryMuscleGroups"));
        }
        return new ValidatedInput(name, normalize(name), request.primaryMuscleGroup(), secondary,
                request.movementPattern(), regions, equipment, request.difficultyLevel(), contraindications, instructionText);
    }

    private <T> Set<T> unique(List<T> values, String field) {
        if (values == null) return new LinkedHashSet<>();
        Set<T> result = new LinkedHashSet<>(values);
        if (result.size() != values.size() || result.stream().anyMatch(java.util.Objects::isNull)) {
            throw validation(field + " co gia tri trung hoac rong", Map.of("field", field));
        }
        return result;
    }

    private String normalizeRequired(String value, String field) {
        String normalized = normalizeWhitespace(value);
        if (normalized == null) throw validation(field + " khong duoc rong", Map.of("field", field));
        return normalized;
    }

    private String normalizeNullable(String value) {
        String normalized = value == null ? null : normalizeWhitespace(value);
        return normalized == null ? null : normalize(normalized);
    }

    private String normalizeWhitespace(String value) {
        if (value == null) return null;
        String normalized = WHITESPACE.matcher(value.trim()).replaceAll(" ");
        return normalized.isBlank() ? null : normalized;
    }

    private String normalize(String value) { return value.toLowerCase(Locale.ROOT); }

    private void validateUser(AuthenticatedUserPrincipal principal) {
        if (principal == null || principal.getId() == null) throw new BusinessException(ErrorCode.INTERNAL_CONFIGURATION_ERROR);
        accountStatusGuard.validateAccountStatusByUserId(principal.getId());
    }

    private void validateAdmin(AuthenticatedUserPrincipal principal) {
        validateUser(principal);
        if (principal.getAuthorities().stream().noneMatch(a -> a.getAuthority().equals("ROLE_ADMIN"))) {
            throw new BusinessException(ErrorCode.ACCESS_DENIED);
        }
    }

    private BusinessException notFound() { return new BusinessException(ErrorCode.EXERCISE_NOT_FOUND); }
    private BusinessException duplicate(String name) { return new BusinessException(ErrorCode.EXERCISE_NAME_ALREADY_EXISTS,
            Map.of("field", "name", "normalizedName", name)); }
    private BusinessException validation(String message, Object details) { return new BusinessException(ErrorCode.VALIDATION_ERROR, message, details); }

    private ExerciseResponse toResponse(Exercise exercise) {
        return new ExerciseResponse(exercise.getId(), exercise.getName(), exercise.getPrimaryMuscleGroup(),
                exercise.getSecondaryMuscleGroups().stream().map(Enum::name).sorted().toList(), exercise.getMovementPattern(),
                exercise.getTargetBodyRegions().stream().sorted().toList(), exercise.getEquipmentRequired().stream().sorted().toList(),
                exercise.getDifficultyLevel(), exercise.getContraindicationTags().stream().sorted().toList(), exercise.getInstructionText(),
                exercise.isActive(), exercise.getCreatedAt(), exercise.getUpdatedAt());
    }

    private record ValidatedInput(String name, String normalizedName, MuscleGroup primaryMuscleGroup,
                                  Set<MuscleGroup> secondaryMuscleGroups, MovementPattern movementPattern,
                                  Set<BodyRegion> targetBodyRegions, Set<Equipment> equipmentRequired,
                                  DifficultyLevel difficultyLevel, Set<ContraindicationTag> contraindicationTags,
                                  String instructionText) { }
}
