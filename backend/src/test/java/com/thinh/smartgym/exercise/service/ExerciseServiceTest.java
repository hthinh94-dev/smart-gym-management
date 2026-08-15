package com.thinh.smartgym.exercise.service;

import com.thinh.smartgym.auth.entity.Role;
import com.thinh.smartgym.auth.entity.User;
import com.thinh.smartgym.auth.entity.UserRole;
import com.thinh.smartgym.common.enums.AccountStatus;
import com.thinh.smartgym.common.enums.BodyRegion;
import com.thinh.smartgym.common.enums.DifficultyLevel;
import com.thinh.smartgym.common.enums.Equipment;
import com.thinh.smartgym.common.enums.MuscleGroup;
import com.thinh.smartgym.common.enums.MovementPattern;
import com.thinh.smartgym.common.enums.RoleName;
import com.thinh.smartgym.common.exception.BusinessException;
import com.thinh.smartgym.common.exception.ErrorCode;
import com.thinh.smartgym.exercise.dto.ExerciseUpsertRequest;
import com.thinh.smartgym.exercise.entity.Exercise;
import com.thinh.smartgym.exercise.repository.ExerciseRepository;
import com.thinh.smartgym.security.AccountStatusGuard;
import com.thinh.smartgym.security.AccountStatusAccessDeniedException;
import com.thinh.smartgym.security.AuthenticatedUserPrincipal;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ExerciseServiceTest {

    @Mock private ExerciseRepository repository;
    @Mock private AccountStatusGuard accountStatusGuard;
    private ExerciseService service;
    private AuthenticatedUserPrincipal admin;
    private AuthenticatedUserPrincipal member;

    @BeforeEach
    void setUp() {
        service = new ExerciseService(repository, accountStatusGuard);
        admin = principal(RoleName.ROLE_ADMIN);
        member = principal(RoleName.ROLE_MEMBER);
    }

    @Test
    void create_normalizesNameAndDefaultsActive() {
        when(repository.existsByNormalizedName("barbell squat")).thenReturn(false);
        when(repository.saveAndFlush(any(Exercise.class))).thenAnswer(invocation -> {
            Exercise exercise = invocation.getArgument(0);
            return exercise;
        });

        var response = service.create(admin, request("  Barbell   Squat  "));

        assertThat(response.name()).isEqualTo("Barbell Squat");
        assertThat(response.primaryMuscleGroup()).isEqualTo(MuscleGroup.LEGS);
        assertThat(response.isActive()).isTrue();
        verify(accountStatusGuard).validateAccountStatusByUserId(101L);
    }

    @Test
    void create_duplicateNormalizedName_returnsExr002() {
        when(repository.existsByNormalizedName("barbell squat")).thenReturn(true);

        assertThatThrownBy(() -> service.create(admin, request("Barbell Squat")))
                .isInstanceOfSatisfying(BusinessException.class,
                        exception -> assertThat(exception.getErrorCode()).isEqualTo(ErrorCode.EXERCISE_NAME_ALREADY_EXISTS));
        verify(repository, never()).saveAndFlush(any());
    }

    @Test
    void create_uniqueRace_mapsDataIntegrityViolationToExr002() {
        when(repository.existsByNormalizedName("barbell squat")).thenReturn(false);
        when(repository.saveAndFlush(any())).thenThrow(new DataIntegrityViolationException("unique"));

        assertThatThrownBy(() -> service.create(admin, request("Barbell Squat")))
                .isInstanceOfSatisfying(BusinessException.class,
                        exception -> assertThat(exception.getErrorCode()).isEqualTo(ErrorCode.EXERCISE_NAME_ALREADY_EXISTS));
    }

    @Test
    void create_duplicateCollectionValue_returnsVal001() {
        ExerciseUpsertRequest invalid = new ExerciseUpsertRequest(
                "Barbell Squat", MuscleGroup.LEGS, List.of(MuscleGroup.BACK, MuscleGroup.BACK),
                MovementPattern.SQUAT, List.of(BodyRegion.LOWER_BODY), List.of(), DifficultyLevel.BEGINNER,
                List.of(), "Keep your back neutral.");

        assertThatThrownBy(() -> service.create(admin, invalid))
                .isInstanceOfSatisfying(BusinessException.class,
                        exception -> assertThat(exception.getErrorCode()).isEqualTo(ErrorCode.VALIDATION_ERROR));
    }

    @Test
    void memberCannotUseAdminService_returnsAuth002() {
        assertThatThrownBy(() -> service.create(member, request("Barbell Squat")))
                .isInstanceOfSatisfying(BusinessException.class,
                        exception -> assertThat(exception.getErrorCode()).isEqualTo(ErrorCode.ACCESS_DENIED));
        verify(repository, never()).existsByNormalizedName(any());
    }

    @Test
    void deactivateIsSoftDeleteAndActiveGetCannotFindIt() {
        Exercise exercise = exercise(5L);
        when(repository.findById(5L)).thenReturn(Optional.of(exercise));
        when(repository.saveAndFlush(exercise)).thenReturn(exercise);

        var response = service.deactivate(admin, 5L);

        assertThat(response.isActive()).isFalse();
        verify(repository, never()).delete(any(Exercise.class));
    }

    @Test
    void getById_whenExerciseDoesNotExist_returnsExr001() {
        when(repository.findByIdAndActiveTrue(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.getById(member, 999L))
                .isInstanceOfSatisfying(BusinessException.class,
                        exception -> assertThat(exception.getErrorCode()).isEqualTo(ErrorCode.EXERCISE_NOT_FOUND));
    }

    @Test
    void update_sameNormalizedNameOnCurrentExercise_doesNotConflict() {
        Exercise exercise = exercise(5L);
        when(repository.findById(5L)).thenReturn(Optional.of(exercise));
        when(repository.existsByNormalizedNameAndIdNot("barbell squat", 5L)).thenReturn(false);
        when(repository.saveAndFlush(exercise)).thenReturn(exercise);

        var response = service.update(admin, 5L, request("  Barbell Squat  "));

        assertThat(response.name()).isEqualTo("Barbell Squat");
        verify(repository).existsByNormalizedNameAndIdNot("barbell squat", 5L);
    }

    @Test
    void lockedAndDisabledAccounts_areRejectedByGuard() {
        doThrow(new AccountStatusAccessDeniedException(AccountStatus.LOCKED))
                .when(accountStatusGuard).validateAccountStatusByUserId(member.getId());

        assertThatThrownBy(() -> service.getById(member, 1L))
                .isInstanceOfSatisfying(AccountStatusAccessDeniedException.class,
                        exception -> assertThat(exception.getErrorCode()).isEqualTo("ACC-004"));

        AuthenticatedUserPrincipal disabled = principal(RoleName.ROLE_PT);
        doThrow(new AccountStatusAccessDeniedException(AccountStatus.DISABLED))
                .when(accountStatusGuard).validateAccountStatusByUserId(disabled.getId());

        assertThatThrownBy(() -> service.getById(disabled, 1L))
                .isInstanceOfSatisfying(AccountStatusAccessDeniedException.class,
                        exception -> assertThat(exception.getErrorCode()).isEqualTo("ACC-006"));
    }

    private ExerciseUpsertRequest request(String name) {
        return new ExerciseUpsertRequest(name, MuscleGroup.LEGS, List.of(MuscleGroup.GLUTES),
                MovementPattern.SQUAT, List.of(BodyRegion.LOWER_BODY), List.of(Equipment.BARBELL),
                DifficultyLevel.BEGINNER, List.of(), "Keep your back neutral.");
    }

    private Exercise exercise(Long id) {
        Exercise entity = new Exercise("Barbell Squat", "barbell squat", MuscleGroup.LEGS,
                java.util.Set.of(MuscleGroup.GLUTES), MovementPattern.SQUAT,
                java.util.Set.of(BodyRegion.LOWER_BODY), java.util.Set.of(Equipment.BARBELL),
                DifficultyLevel.BEGINNER, java.util.Set.of(), "Keep your back neutral.");
        return entity;
    }

    private AuthenticatedUserPrincipal principal(RoleName roleName) {
        User user = new User("Exercise User", roleName.name().toLowerCase() + "@smartgym.test", "hash", AccountStatus.ACTIVE);
        user.setId(101L);
        Role role = new Role(roleName);
        role.setId(roleName == RoleName.ROLE_ADMIN ? 1L : 2L);
        user.attachUserRole(new UserRole(user, role));
        return AuthenticatedUserPrincipal.from(user);
    }
}
