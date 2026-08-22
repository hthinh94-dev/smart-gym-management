package com.thinh.smartgym.progress.service;

import com.thinh.smartgym.auth.entity.Role;
import com.thinh.smartgym.auth.entity.User;
import com.thinh.smartgym.auth.entity.UserRole;
import com.thinh.smartgym.common.enums.AccountStatus;
import com.thinh.smartgym.common.enums.RoleName;
import com.thinh.smartgym.common.exception.BusinessException;
import com.thinh.smartgym.progress.dto.ProgressAnalyticsResponse;
import com.thinh.smartgym.progress.entity.BodyProgress;
import com.thinh.smartgym.progress.repository.BodyProgressRepository;
import com.thinh.smartgym.security.AccountStatusGuard;
import com.thinh.smartgym.security.AuthenticatedUserPrincipal;
import com.thinh.smartgym.workout.log.entity.WorkoutLog;
import com.thinh.smartgym.workout.log.repository.WorkoutLogRepository;
import com.thinh.smartgym.exercise.entity.Exercise;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProgressAnalyticsServiceTest {
    private static final LocalDate START = LocalDate.of(2026, 8, 17);
    private static final LocalDate END = LocalDate.of(2026, 8, 23);

    @Mock private BodyProgressRepository bodyProgressRepository;
    @Mock private WorkoutLogRepository workoutLogRepository;
    @Mock private AccountStatusGuard accountStatusGuard;

    private ProgressAnalyticsService service;

    @BeforeEach
    void setUp() {
        service = new ProgressAnalyticsService(bodyProgressRepository, workoutLogRepository, accountStatusGuard);
    }

    @Test
    void groupsIsoWeeksByDistinctTrainingDaysAndMaxWeightPerExerciseDate() {
        AuthenticatedUserPrincipal principal = principal(101L);
        Exercise bench = exercise(12L, "Bench Press");
        Exercise squat = exercise(13L, "Squat");
        when(bodyProgressRepository.findForAnalytics(101L, START, END)).thenReturn(List.of(
                progress(START, "72.5"), progress(END, "71.8")));
        List<WorkoutLog> logs = List.of(
                log(bench, START, "20"), log(bench, START, "22.5"),
                log(squat, START.plusDays(1), "60"));
        when(workoutLogRepository.findForAnalytics(101L, START, END)).thenReturn(logs);

        ProgressAnalyticsResponse response = service.getAnalytics(principal, START, END);

        assertThat(response.timeseries()).extracting(ProgressAnalyticsResponse.BodyProgressPoint::recordDate)
                .containsExactly(START, END);
        assertThat(response.workoutFrequencyByWeek()).singleElement().satisfies(week -> {
            assertThat(week.isoWeek()).isEqualTo(34);
            assertThat(week.trainingDays()).isEqualTo(2);
            assertThat(week.weekStartDate()).isEqualTo(START);
        });
        assertThat(response.weightProgressByExercise()).hasSize(2);
        assertThat(response.weightProgressByExercise().get(0).points().get(0).maxWeightUsedKg())
                .isEqualByComparingTo("22.5");
        verify(workoutLogRepository).findForAnalytics(101L, START, END);
    }

    @Test
    void returnsEmptyAnalyticsWithoutRowsAndKeepsOwnershipScope() {
        AuthenticatedUserPrincipal principal = principal(101L);
        when(bodyProgressRepository.findForAnalytics(101L, null, null)).thenReturn(List.of());
        when(workoutLogRepository.findForAnalytics(101L, null, null)).thenReturn(List.of());

        ProgressAnalyticsResponse response = service.getAnalytics(principal, null, null);

        assertThat(response.timeseries()).isEmpty();
        assertThat(response.workoutFrequencyByWeek()).isEmpty();
        assertThat(response.weightProgressByExercise()).isEmpty();
        verify(bodyProgressRepository).findForAnalytics(101L, null, null);
    }

    @Test
    void rejectsReversedDateRange() {
        assertThatThrownBy(() -> service.getAnalytics(principal(101L), END, START))
                .isInstanceOfSatisfying(BusinessException.class, error ->
                        assertThat(error.getErrorCode().getCode()).isEqualTo("VAL-001"));
    }

    private BodyProgress progress(LocalDate date, String weight) {
        User user = user(101L);
        BodyProgress value = new BodyProgress(user, date, new BigDecimal(weight));
        value.setId((long) date.getDayOfMonth());
        return value;
    }

    private WorkoutLog log(Exercise exercise, LocalDate date, String weight) {
        WorkoutLog log = org.mockito.Mockito.mock(WorkoutLog.class);
        when(log.getExercise()).thenReturn(exercise);
        when(log.getLogDate()).thenReturn(date);
        when(log.getWeightUsedKg()).thenReturn(new BigDecimal(weight));
        return log;
    }

    private Exercise exercise(Long id, String name) {
        Exercise exercise = org.mockito.Mockito.mock(Exercise.class);
        when(exercise.getId()).thenReturn(id);
        when(exercise.getName()).thenReturn(name);
        return exercise;
    }

    private AuthenticatedUserPrincipal principal(Long id) {
        User user = user(id);
        Role role = new Role(RoleName.ROLE_MEMBER);
        role.setId(2L);
        user.attachUserRole(new UserRole(user, role));
        return AuthenticatedUserPrincipal.from(user);
    }

    private User user(Long id) {
        User user = new User("Progress Member", "analytics-" + id + "@smartgym.test", "hash", AccountStatus.ACTIVE);
        user.setId(id);
        return user;
    }
}
