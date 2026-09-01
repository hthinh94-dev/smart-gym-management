import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import { useMemo, useState } from "react";
import { Link } from "react-router-dom";
import { getCurrentWorkoutPlan } from "../../workout/api/memberWorkoutPlanApi";
import type { WorkoutPlanExercise } from "../../workout/types/workoutPlan.types";
import { getWorkoutLogHistory, MemberWorkoutLogApiError, upsertWorkoutLog, workoutLogErrorMessage } from "../api/memberWorkoutLogApi";
import { WorkoutLogFilters } from "../components/WorkoutLogFilters";
import { WorkoutLogForm } from "../components/WorkoutLogForm";
import { WorkoutLogHistoryTable } from "../components/WorkoutLogHistoryTable";
import type { WorkoutLogFilters as Filters, WorkoutLogExerciseOption } from "../types/workoutLog.types";

const LOG_QUERY_KEY = ["member-workout-log-history"] as const;
function today() { return new Date().toISOString().slice(0, 10); }
function options(plan: ReturnType<typeof getCurrentWorkoutPlan> extends Promise<infer T> ? T : never): WorkoutLogExerciseOption[] { return plan.workoutSchedule.flatMap((day) => day.exercises.filter((exercise): exercise is WorkoutPlanExercise & { workoutPlanDetailId: number } => typeof exercise.workoutPlanDetailId === "number").map((exercise) => ({ ...exercise, dayName: day.dayName, dayNumber: day.dayNumber }))); }

export function MemberWorkoutLogPage() {
    const client = useQueryClient();
    const [filters, setFilters] = useState<Filters>({ page: 0, size: 10, startDate: "", endDate: "", exerciseId: undefined });
    const planQuery = useQuery({ queryKey: ["member-current-workout-plan"], queryFn: getCurrentWorkoutPlan, retry: false });
    const historyQuery = useQuery({ queryKey: [...LOG_QUERY_KEY, filters], queryFn: () => getWorkoutLogHistory(filters), select: (response) => response.data, retry: false });
    const mutation = useMutation({ mutationFn: upsertWorkoutLog, onSuccess: async (response) => { await client.invalidateQueries({ queryKey: LOG_QUERY_KEY }); setFeedback(response.status === 201 ? "Đã ghi nhật ký tập luyện thành công" : "Nhật ký cùng ngày đã được cập nhật thành công"); } });
    const [feedback, setFeedback] = useState<string>();
    const exercises = useMemo(() => planQuery.data ? options(planQuery.data) : [], [planQuery.data]);
    function changeDates(next: Pick<Filters, "startDate" | "endDate" | "exerciseId">) { setFilters({ ...filters, ...next, page: 0 }); }
    function changePage(page: number) { setFilters((value) => ({ ...value, page })); }
    const planError = planQuery.error instanceof Error ? planQuery.error.message : "Không thể tải giáo án ACTIVE";
    return <main className="member-page workout-log-page" id="main-content"><header className="member-page-heading"><div><p className="page-eyebrow">Luyện tập</p><h1>Nhật ký tập luyện</h1><p>Ghi nhận kết quả thực tế và xem lại lịch sử tập luyện của bạn</p></div></header>
        {planQuery.isLoading && <div className="workout-log-state" role="status">Đang tải giáo án ACTIVE</div>}
        {planQuery.isError && <section className="workout-log-state workout-log-error" role="alert"><strong>{planError}</strong><button type="button" onClick={() => void planQuery.refetch()}>Thử lại</button></section>}
        {planQuery.data && exercises.length === 0 && <section className="workout-log-state"><p>Chưa có bài tập đủ thông tin để ghi nhật ký</p><Link to="/member/workout">Xem giáo án của tôi</Link></section>}
        {planQuery.data && <WorkoutLogForm exercises={exercises} isSaving={mutation.isPending} error={mutation.isError ? new Error(workoutLogErrorMessage(mutation.error)) : undefined} onSubmit={(payload) => mutation.mutate(payload)} />}
        {feedback && <div className="workout-log-feedback" role="status">{feedback}</div>}
        <WorkoutLogFilters filters={filters} exercises={exercises} disabled={historyQuery.isFetching} onChange={changeDates} />
        {historyQuery.isLoading && <div className="workout-log-state" role="status">Đang tải lịch sử nhật ký</div>}
        {historyQuery.isError && <section className="workout-log-state workout-log-error" role="alert"><strong>{workoutLogErrorMessage(historyQuery.error)}</strong><button type="button" onClick={() => void historyQuery.refetch()}>Thử lại</button></section>}
        {historyQuery.data && <WorkoutLogHistoryTable page={historyQuery.data} isFetching={historyQuery.isFetching} onPageChange={changePage} />}
    </main>;
}

export { LOG_QUERY_KEY, today };
