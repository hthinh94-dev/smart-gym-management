import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import { useEffect, useState } from "react";
import { Link, useLocation, useNavigate } from "react-router-dom";
import { activateWorkoutPlan, archiveWorkoutPlan, getCurrentWorkoutPlan, isWorkoutPlanPreview, MemberWorkoutPlanApiError, updateWorkoutPlanExercise, workoutPlanActivationErrorMessage, workoutPlanArchiveErrorMessage, workoutPlanErrorMessage, workoutPlanExerciseUpdateErrorMessage } from "../api/memberWorkoutPlanApi";
import { ActivateWorkoutPlanDialog } from "../components/ActivateWorkoutPlanDialog";
import { WorkoutDaySection } from "../components/WorkoutDaySection";
import { WorkoutPlanActivationResult } from "../components/WorkoutPlanActivationResult";
import { WorkoutPlanFallbackPreview } from "../components/WorkoutPlanFallbackPreview";
import { WorkoutPlanHeader } from "../components/WorkoutPlanHeader";
import type { WorkoutPlanActivationResponse, WorkoutPlanExercise, WorkoutPlanExerciseUpdateRequest, WorkoutPlanPreview } from "../types/workoutPlan.types";
import { RECOMMENDATION_QUERY_KEY } from "../../recommendation/api/memberRecommendationApi";
import { NutritionPlanPreview } from "../../recommendation/components/NutritionPlanPreview";
import { WorkoutPlanExerciseEditDialog } from "../components/WorkoutPlanExerciseEditDialog";

const CURRENT_WORKOUT_PLAN_KEY = ["member-current-workout-plan"] as const;

function isMissingWorkoutPlan(error: unknown) {
    return error instanceof MemberWorkoutPlanApiError && error.errorCode === "WRK-001";
}

function getDraftPreview(state: unknown): WorkoutPlanPreview | undefined {
    if (state === null || typeof state !== "object") return undefined;
    const preview = (state as Record<string, unknown>).workoutPlanPreview;
    return isWorkoutPlanPreview(preview) && preview.status === "DRAFT" ? preview : undefined;
}

function getActivationSuccessMessage(state: unknown) {
    if (state === null || typeof state !== "object") return undefined;
    const message = (state as Record<string, unknown>).activationSuccessMessage;
    return typeof message === "string" && message.trim().length > 0 ? message : undefined;
}

export function MemberWorkoutPlanPage() {
    const location = useLocation();
    const navigate = useNavigate();
    const client = useQueryClient();
    const [draftPreview, setDraftPreview] = useState(() => getDraftPreview(location.state));
    const [redirectSuccessMessage, setRedirectSuccessMessage] = useState(() => getActivationSuccessMessage(location.state));
    const [activationTarget, setActivationTarget] = useState<WorkoutPlanPreview>();
    const [activationResult, setActivationResult] = useState<WorkoutPlanActivationResponse>();
    const [archiveTargetId, setArchiveTargetId] = useState<number>();
    const [archiveSuccess, setArchiveSuccess] = useState<string>();
    const [editTarget, setEditTarget] = useState<{ planId: number; exercise: WorkoutPlanExercise }>();
    const [editSuccess, setEditSuccess] = useState<string>();
    const query = useQuery({
        queryKey: CURRENT_WORKOUT_PLAN_KEY,
        queryFn: getCurrentWorkoutPlan,
        retry: false,
    });
    const activationMutation = useMutation({
        mutationFn: activateWorkoutPlan,
        retry: false,
        onSuccess: async (result) => {
            setActivationResult(result);
            setActivationTarget(undefined);
            setDraftPreview(undefined);
            await client.invalidateQueries({ queryKey: CURRENT_WORKOUT_PLAN_KEY });
            await client.invalidateQueries({ queryKey: RECOMMENDATION_QUERY_KEY });
        },
    });
    const archiveMutation = useMutation({
        mutationFn: archiveWorkoutPlan,
        retry: false,
        onSuccess: async () => {
            setArchiveTargetId(undefined);
            setDraftPreview(undefined);
            setArchiveSuccess("Đã hủy giáo án thành công");
            await client.invalidateQueries({ queryKey: CURRENT_WORKOUT_PLAN_KEY });
            await client.invalidateQueries({ queryKey: RECOMMENDATION_QUERY_KEY });
        },
    });
    const editMutation = useMutation({
        mutationFn: ({ planId, detailId, request }: { planId: number; detailId: number; request: WorkoutPlanExerciseUpdateRequest }) => updateWorkoutPlanExercise(planId, detailId, request),
        retry: false,
        onSuccess: async () => {
            setEditTarget(undefined);
            setEditSuccess("Đã lưu thay đổi bài tập");
            await client.invalidateQueries({ queryKey: CURRENT_WORKOUT_PLAN_KEY });
        },
    });

    useEffect(() => {
        if (getDraftPreview(location.state)) {
            void navigate(location.pathname, { replace: true, state: null });
        }
    }, [location.pathname, location.state, navigate]);

    useEffect(() => {
        if (redirectSuccessMessage && location.state) {
            void navigate(location.pathname, { replace: true, state: null });
        }
    }, [location.pathname, location.state, navigate, redirectSuccessMessage]);

    function openActivationDialog(plan: WorkoutPlanPreview) {
        activationMutation.reset();
        setActivationTarget(plan);
    }

    function closeActivationDialog() {
        if (activationMutation.isPending) return;
        activationMutation.reset();
        setActivationTarget(undefined);
    }

    function confirmActivation() {
        if (!activationTarget || activationMutation.isPending) return;
        activationMutation.mutate(activationTarget.workoutPlanId);
    }

    return <main className="member-page workout-page" id="main-content">
        <header className="member-page-heading">
            <div>
                <p className="page-eyebrow">Luyện tập</p>
                <h1>Giáo án của tôi</h1>
                <p>Theo dõi lịch tập hiện hành và hướng dẫn cho từng buổi tập</p>
            </div>
        </header>

        {activationResult && <WorkoutPlanActivationResult result={activationResult} onDismiss={() => setActivationResult(undefined)} />}
        {archiveSuccess && <section className="workout-activation-result" role="status"><div><p className="page-eyebrow">Giáo án</p><h2>{archiveSuccess}</h2><p>Bạn có thể tạo recommendation mới khi đã sẵn sàng.</p></div><button type="button" onClick={() => setArchiveSuccess(undefined)}>Đóng</button></section>}
        {editSuccess && <section className="workout-activation-result" role="status"><div><p className="page-eyebrow">Giáo án</p><h2>{editSuccess}</h2></div><button type="button" onClick={() => setEditSuccess(undefined)}>Đóng</button></section>}
        {redirectSuccessMessage && <section className="workout-activation-result" role="status" aria-live="polite">
            <div>
                <p className="page-eyebrow">Cập nhật giáo án</p>
                <h2>{redirectSuccessMessage}</h2>
                <p>Giáo án hiện tại đã được tải lại với đầy đủ ngày tập và bài tập.</p>
            </div>
            <button type="button" onClick={() => setRedirectSuccessMessage(undefined)}>Đóng thông báo</button>
        </section>}
        {draftPreview?.recommendationSource === "FALLBACK_TEMPLATE" && <WorkoutPlanFallbackPreview
            plan={draftPreview}
            isActivating={activationMutation.isPending}
            onActivate={() => openActivationDialog(draftPreview)}
        />}
        {draftPreview && draftPreview.recommendationSource !== "FALLBACK_TEMPLATE" && <section className="workout-preview" aria-label="Bản xem trước giáo án DRAFT">
            <WorkoutPlanHeader plan={draftPreview} label="Bản xem trước giáo án" onActivate={() => openActivationDialog(draftPreview)} isActivating={activationMutation.isPending} />
            <div className="workout-schedule">{draftPreview.workoutSchedule.map((day) => <WorkoutDaySection key={day.dayNumber} day={day} />)}</div>
        </section>}
        {draftPreview && <div className="workout-draft-actions"><button type="button" className="workout-archive-button" disabled={archiveMutation.isPending} onClick={() => { archiveMutation.reset(); setArchiveTargetId(draftPreview.workoutPlanId); }}>Hủy bản nháp</button></div>}
        {query.isLoading && <div className="workout-state" role="status">Đang tải giáo án hiện hành</div>}
        {query.isError && isMissingWorkoutPlan(query.error) && <section className="workout-state workout-empty-state" aria-labelledby="workout-empty-title">
            <h2 id="workout-empty-title">Chưa có giáo án hiện hành</h2>
            <p>Giáo án ACTIVE của bạn sẽ hiển thị tại đây khi được thiết lập</p>
            <Link className="workout-library-link" to="/member/exercises">Xem thư viện bài tập</Link>
        </section>}
        {query.isError && !isMissingWorkoutPlan(query.error) && <div className="workout-state workout-error-state" role="alert">
            <p>{workoutPlanErrorMessage(query.error)}</p>
            <button type="button" onClick={() => void query.refetch()}>Thử lại</button>
        </div>}
        {query.data && <div className="workout-plan-content">
            <WorkoutPlanHeader plan={query.data} />
            <div className="workout-plan-actions"><Link className="workout-log-link" to="/member/workout-log">Ghi nhật ký tập luyện</Link><button type="button" className="workout-archive-button" disabled={archiveMutation.isPending} onClick={() => { archiveMutation.reset(); setArchiveTargetId(query.data.workoutPlanId); }}>Hủy giáo án</button></div>
            {query.data.workoutSchedule.length > 0
                ? <div className="workout-schedule">{query.data.workoutSchedule.map((day) => <WorkoutDaySection key={day.dayNumber} day={day} editable onEdit={(exercise) => setEditTarget({ planId: query.data!.workoutPlanId, exercise })} />)}</div>
                : <section className="workout-state workout-empty-state"><h2>Giáo án chưa có buổi tập</h2><p>Thông tin buổi tập sẽ được cập nhật sau</p></section>}
            {query.data.nutritionPlan && <NutritionPlanPreview meals={query.data.nutritionPlan.mealStructure} />}
        </div>}
        {archiveTargetId && <div className="workout-dialog-backdrop"><section className="workout-activate-dialog" role="dialog" aria-modal="true" aria-labelledby="archive-plan-title"><p className="page-eyebrow">Xác nhận</p><h2 id="archive-plan-title">Hủy giáo án hiện tại?</h2><p>Giáo án sẽ chuyển sang ARCHIVED. Nhật ký tập luyện cũ vẫn được giữ nguyên.</p>{archiveMutation.isError && <p className="workout-dialog-error" role="alert">{workoutPlanArchiveErrorMessage(archiveMutation.error)}</p>}<div><button type="button" disabled={archiveMutation.isPending} onClick={() => { archiveMutation.reset(); setArchiveTargetId(undefined); }}>Quay lại</button><button type="button" disabled={archiveMutation.isPending} onClick={() => archiveMutation.mutate(archiveTargetId)}>{archiveMutation.isPending ? "Đang hủy" : "Xác nhận hủy"}</button></div></section></div>}
        {editTarget && <WorkoutPlanExerciseEditDialog exercise={editTarget.exercise} isPending={editMutation.isPending} error={editMutation.isError ? workoutPlanExerciseUpdateErrorMessage(editMutation.error) : undefined} onCancel={() => { editMutation.reset(); setEditTarget(undefined); }} onConfirm={(request) => editMutation.mutate({ planId: editTarget.planId, detailId: editTarget.exercise.workoutPlanDetailId!, request })} />}
        {activationTarget && <ActivateWorkoutPlanDialog
            plan={activationTarget}
            isPending={activationMutation.isPending}
            error={activationMutation.isError ? workoutPlanActivationErrorMessage(activationMutation.error) : undefined}
            onCancel={closeActivationDialog}
            onConfirm={confirmActivation}
        />}
    </main>;
}

export { CURRENT_WORKOUT_PLAN_KEY };
