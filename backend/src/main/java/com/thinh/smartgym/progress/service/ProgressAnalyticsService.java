package com.thinh.smartgym.progress.service;

import com.thinh.smartgym.common.enums.RoleName;
import com.thinh.smartgym.common.exception.BusinessException;
import com.thinh.smartgym.common.exception.ErrorCode;
import com.thinh.smartgym.progress.dto.ProgressAnalyticsResponse;
import com.thinh.smartgym.progress.dto.ProgressAnalyticsResponse.BodyProgressPoint;
import com.thinh.smartgym.progress.dto.ProgressAnalyticsResponse.ExerciseWeightPoint;
import com.thinh.smartgym.progress.dto.ProgressAnalyticsResponse.ExerciseWeightProgress;
import com.thinh.smartgym.progress.dto.ProgressAnalyticsResponse.WorkoutFrequencyByWeek;
import com.thinh.smartgym.progress.entity.BodyProgress;
import com.thinh.smartgym.progress.repository.BodyProgressRepository;
import com.thinh.smartgym.security.AccountStatusGuard;
import com.thinh.smartgym.security.AuthenticatedUserPrincipal;
import com.thinh.smartgym.workout.log.entity.WorkoutLog;
import com.thinh.smartgym.workout.log.repository.WorkoutLogRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.WeekFields;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

@Service
@RequiredArgsConstructor
public class ProgressAnalyticsService {
    private static final WeekFields ISO = WeekFields.ISO;

    private final BodyProgressRepository bodyProgressRepository;
    private final WorkoutLogRepository workoutLogRepository;
    private final AccountStatusGuard accountStatusGuard;

    @Transactional(readOnly = true)
    public ProgressAnalyticsResponse getAnalytics(AuthenticatedUserPrincipal principal,
                                                   LocalDate startDate,
                                                   LocalDate endDate) {
        Long memberId = requireMemberId(principal);
        accountStatusGuard.validateAccountStatusByUserId(memberId);
        validateRange(startDate, endDate);

        List<BodyProgressPoint> timeseries = bodyProgressRepository
                .findForAnalytics(memberId, startDate, endDate)
                .stream()
                .map(this::toBodyPoint)
                .toList();

        List<WorkoutLog> logs = workoutLogRepository.findForAnalytics(memberId, startDate, endDate);
        return new ProgressAnalyticsResponse(
                timeseries,
                frequencyByIsoWeek(logs),
                weightProgressByExercise(logs)
        );
    }

    private List<WorkoutFrequencyByWeek> frequencyByIsoWeek(List<WorkoutLog> logs) {
        Map<WeekKey, Set<LocalDate>> datesByWeek = new TreeMap<>();
        for (WorkoutLog log : logs) {
            LocalDate date = log.getLogDate();
            WeekKey key = new WeekKey(date.get(ISO.weekBasedYear()), date.get(ISO.weekOfWeekBasedYear()));
            datesByWeek.computeIfAbsent(key, ignored -> new LinkedHashSet<>()).add(date);
        }
        return datesByWeek.entrySet().stream()
                .map(entry -> {
                    LocalDate weekStart = entry.getKey().startDate();
                    return new WorkoutFrequencyByWeek(
                            entry.getKey().year(), entry.getKey().week(), weekStart,
                            weekStart.plusDays(6), entry.getValue().size());
                })
                .toList();
    }

    private List<ExerciseWeightProgress> weightProgressByExercise(List<WorkoutLog> logs) {
        Map<Long, Map<LocalDate, BigDecimal>> weights = new TreeMap<>();
        Map<Long, String> names = new LinkedHashMap<>();
        for (WorkoutLog log : logs) {
            Long exerciseId = log.getExercise().getId();
            names.putIfAbsent(exerciseId, log.getExercise().getName());
            weights.computeIfAbsent(exerciseId, ignored -> new TreeMap<>())
                    .merge(log.getLogDate(), log.getWeightUsedKg(), BigDecimal::max);
        }
        return weights.entrySet().stream()
                .map(entry -> new ExerciseWeightProgress(
                        entry.getKey(), names.get(entry.getKey()),
                        entry.getValue().entrySet().stream()
                                .map(point -> new ExerciseWeightPoint(point.getKey(), point.getValue()))
                                .toList()))
                .toList();
    }

    private BodyProgressPoint toBodyPoint(BodyProgress progress) {
        return new BodyProgressPoint(progress.getRecordDate(), progress.getWeightKg());
    }

    private Long requireMemberId(AuthenticatedUserPrincipal principal) {
        if (principal == null || principal.getId() == null || principal.getId() <= 0
                || principal.getAuthorities().stream().noneMatch(authority ->
                RoleName.ROLE_MEMBER.name().equals(authority.getAuthority()))) {
            throw new BusinessException(ErrorCode.INTERNAL_CONFIGURATION_ERROR);
        }
        return principal.getId();
    }

    private void validateRange(LocalDate startDate, LocalDate endDate) {
        if (startDate != null && endDate != null && startDate.isAfter(endDate)) {
            throw new BusinessException(ErrorCode.VALIDATION_ERROR,
                    "Khoảng ngày tiến độ không hợp lệ.",
                    Map.of("field", "dateRange", "constraint", "startDate không được sau endDate."));
        }
    }

    private record WeekKey(int year, int week) implements Comparable<WeekKey> {
        private LocalDate startDate() {
            return LocalDate.of(year, 1, 4)
                    .with(ISO.weekBasedYear(), year)
                    .with(ISO.weekOfWeekBasedYear(), week)
                    .with(DayOfWeek.MONDAY);
        }

        @Override
        public int compareTo(WeekKey other) {
            int yearComparison = Integer.compare(year, other.year);
            return yearComparison != 0 ? yearComparison : Integer.compare(week, other.week);
        }
    }
}
