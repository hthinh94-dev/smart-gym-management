package com.thinh.smartgym.workout.log.service;

import com.thinh.smartgym.auth.entity.User;
import com.thinh.smartgym.common.exception.BusinessException;
import com.thinh.smartgym.common.exception.ErrorCode;
import com.thinh.smartgym.common.response.PageResponse;
import com.thinh.smartgym.exercise.entity.Exercise;
import com.thinh.smartgym.exercise.repository.ExerciseRepository;
import com.thinh.smartgym.membership.subscription.guard.SubscriptionGuard;
import com.thinh.smartgym.security.AccountStatusGuard;
import com.thinh.smartgym.security.AuthenticatedUserPrincipal;
import com.thinh.smartgym.workout.log.dto.WorkoutLogHistoryResponse;
import com.thinh.smartgym.workout.log.dto.WorkoutLogResponse;
import com.thinh.smartgym.workout.log.dto.WorkoutLogUpsertRequest;
import com.thinh.smartgym.workout.log.dto.WorkoutLogUpsertResult;
import com.thinh.smartgym.workout.log.entity.WorkoutLog;
import com.thinh.smartgym.workout.log.entity.WorkoutSession;
import com.thinh.smartgym.workout.log.repository.WorkoutLogRepository;
import com.thinh.smartgym.workout.log.repository.WorkoutSessionRepository;
import com.thinh.smartgym.workout.plan.entity.WorkoutPlanExercise;
import com.thinh.smartgym.workout.plan.repository.WorkoutPlanExerciseRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class WorkoutLogService {
    private static final ZoneId BUSINESS_ZONE = ZoneId.of("Asia/Ho_Chi_Minh");
    private final WorkoutLogRepository logRepository;
    private final WorkoutSessionRepository sessionRepository;
    private final WorkoutPlanExerciseRepository detailRepository;
    private final ExerciseRepository exerciseRepository;
    private final AccountStatusGuard accountStatusGuard;
    private final SubscriptionGuard subscriptionGuard;
    private final Clock clock;

    @Transactional
    public WorkoutLogUpsertResult upsert(AuthenticatedUserPrincipal principal, WorkoutLogUpsertRequest request) {
        Long memberId = memberId(principal);
        accountStatusGuard.validateAccountStatusByUserId(memberId);
        subscriptionGuard.requireActiveSubscription(memberId);
        LocalDate today = LocalDate.now(clock.withZone(BUSINESS_ZONE));
        if (request.logDate().isAfter(today)) {
            throw validation("logDate", request.logDate(), "Ngày log không được ở tương lai theo timezone nghiệp vụ.");
        }
        WorkoutPlanExercise detail = detailRepository.findActiveOwnedDetail(request.workoutPlanDetailId(), memberId)
                .orElseThrow(() -> new BusinessException(ErrorCode.CURRENT_WORKOUT_PLAN_NOT_FOUND,
                        "Không tìm thấy chi tiết giáo án ACTIVE thuộc hội viên hiện hành.",
                        Map.of("workoutPlanDetailId", request.workoutPlanDetailId())));
        if (!Objects.equals(detail.getExercise().getId(), request.exerciseId())) {
            throw validation("exerciseId", request.exerciseId(), "exerciseId không khớp với chi tiết giáo án.");
        }
        Optional<WorkoutLog> existing = logRepository.findByMemberDateExercise(
                memberId, request.logDate(), request.exerciseId());
        if (existing.isPresent()) {
            WorkoutLog log = existing.get();
            log.update(request.actualSets(), request.actualReps(), request.actualRpe(),
                    request.weightUsedKg(), request.notes());
            try {
                return new WorkoutLogUpsertResult(toResponse(logRepository.saveAndFlush(log)), false);
            } catch (DataIntegrityViolationException exception) {
                throw concurrentUpdate(memberId);
            }
        }

        User member = detail.getWorkoutDay().getWorkoutPlan().getMember();
        WorkoutSession session;
        try {
            session = sessionRepository.findForUpdate(memberId, request.logDate())
                    .orElseGet(() -> sessionRepository.saveAndFlush(new WorkoutSession(
                            member, detail.getWorkoutDay(), request.logDate())));
        } catch (DataIntegrityViolationException exception) {
            throw concurrentUpdate(memberId);
        }
        WorkoutLog log = new WorkoutLog(session, member, request.logDate(), detail, detail.getExercise(),
                request.actualSets(), request.actualReps(), request.actualRpe(), request.weightUsedKg(), request.notes());
        session.addLog(log);
        try {
            return new WorkoutLogUpsertResult(toResponse(logRepository.saveAndFlush(log)), true);
        } catch (DataIntegrityViolationException exception) {
            throw concurrentUpdate(memberId);
        }
    }

    @Transactional(readOnly = true)
    public PageResponse<WorkoutLogResponse> history(AuthenticatedUserPrincipal principal, int page, int size,
                                                      LocalDate startDate, LocalDate endDate, Long exerciseId) {
        Long memberId = memberId(principal);
        accountStatusGuard.validateAccountStatusByUserId(memberId);
        if (startDate != null && endDate != null && startDate.isAfter(endDate)) {
            throw validation("dateRange", startDate + ".." + endDate, "startDate không được sau endDate.");
        }
        if (exerciseId != null && exerciseId <= 0) {
            throw validation("exerciseId", exerciseId, "exerciseId phải lớn hơn 0.");
        }
        return PageResponse.from(logRepository.findHistory(memberId, startDate, endDate, exerciseId,
                PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "logDate").and(Sort.by(Sort.Direction.DESC, "id"))))
                .map(this::toResponse));
    }

    @Transactional(readOnly = true)
    public WorkoutLogHistoryResponse exerciseHistory(AuthenticatedUserPrincipal principal, Long exerciseId) {
        Long memberId = memberId(principal);
        accountStatusGuard.validateAccountStatusByUserId(memberId);
        Exercise exercise = exerciseRepository.findById(exerciseId)
                .orElseThrow(() -> new BusinessException(ErrorCode.EXERCISE_NOT_FOUND,
                        "Không tìm thấy bài tập.", Map.of("exerciseId", exerciseId)));
        List<WorkoutLog> logs = logRepository.findExerciseHistory(memberId, exerciseId);
        String name = exercise.getName();
        List<WorkoutLogHistoryResponse.ExerciseHistoryItem> history = logs.stream()
                .collect(java.util.stream.Collectors.groupingBy(WorkoutLog::getLogDate, java.util.TreeMap::new, java.util.stream.Collectors.toList()))
                .entrySet().stream().map(entry -> {
                    List<WorkoutLog> day = entry.getValue();
                    return new WorkoutLogHistoryResponse.ExerciseHistoryItem(entry.getKey(),
                            day.stream().map(WorkoutLog::getWeightUsedKg).max(BigDecimal::compareTo).orElse(BigDecimal.ZERO),
                            day.stream().mapToInt(log -> log.getActualSets().intValue()).sum(),
                            average(day.stream().map(WorkoutLog::getActualReps).map(BigDecimal::valueOf).toList()),
                            average(day.stream().map(WorkoutLog::getActualRpe).toList()));
                }).toList();
        return new WorkoutLogHistoryResponse(exerciseId, name, history);
    }

    private BusinessException concurrentUpdate(Long memberId) {
        return new BusinessException(ErrorCode.CONCURRENT_UPDATE,
                "Nhật ký cùng ngày vừa được cập nhật bởi request khác.", Map.of("memberId", memberId));
    }

    private BigDecimal average(List<BigDecimal> values) {
        return values.stream().reduce(BigDecimal.ZERO, BigDecimal::add)
                .divide(BigDecimal.valueOf(values.size()), 2, java.math.RoundingMode.HALF_UP);
    }
    private WorkoutLogResponse toResponse(WorkoutLog log) {
        return new WorkoutLogResponse(log.getId(), log.getMember().getId(), log.getExercise().getId(),
                log.getExercise().getName(), log.getWorkoutPlanExercise().getId(), log.getLogDate(),
                log.getActualSets().intValue(), log.getActualReps().intValue(), log.getWeightUsedKg(),
                log.getActualRpe(), log.getNotes(), log.getCreatedAt(), log.getUpdatedAt());
    }
    private Long memberId(AuthenticatedUserPrincipal principal) {
        if (principal == null || principal.getId() == null || principal.getId() <= 0) throw new BusinessException(ErrorCode.INTERNAL_CONFIGURATION_ERROR);
        return principal.getId();
    }
    private BusinessException validation(String field, Object rejected, String message) {
        return new BusinessException(ErrorCode.VALIDATION_ERROR, message, Map.of("field", field, "rejectedValue", rejected));
    }
}
