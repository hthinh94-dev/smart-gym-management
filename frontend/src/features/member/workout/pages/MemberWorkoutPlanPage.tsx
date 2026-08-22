import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import { useEffect, useState } from "react";
import { Link, useLocation, useNavigate } from "react-router-dom";
import { activateWorkoutPlan, getCurrentWorkoutPlan, isWorkoutPlanPreview, MemberWorkoutPlanApiError, workoutPlanActivationErrorMessage, workoutPlanErrorMessage } from "../api/memberWorkoutPlanApi";
import { ActivateWorkoutPlanDialog } from "../components/ActivateWorkoutPlanDialog";
import { WorkoutDaySection } from "../components/WorkoutDaySection";
import { WorkoutPlanActivationResult } from "../components/WorkoutPlanActivationResult";
import { WorkoutPlanFallbackPreview } from "../components/WorkoutPlanFallbackPreview";
import { WorkoutPlanHeader } from "../components/WorkoutPlanHeader";
import type { WorkoutPlanActivationResponse, WorkoutPlanPreview } from "../types/workoutPlan.types";
import { RECOMMENDATION_QUERY_KEY } from "../../recommendation/api/memberRecommendationApi";

const CURRENT_WORKOUT_PLAN_KEY = ["member-current-workout-plan"] as const;

function isMissingWorkoutPlan(error: unknown) {
    return error instanceof MemberWorkoutPlanApiError && error.errorCode === "WRK-001";
}

function getDraftPreview(state: unknown): WorkoutPlanPreview | undefined {
    if (state === null || typeof state !== "object") return undefined;
    const preview = (state as Record<string, unknown>).workoutPlanPreview;
    return isWorkoutPlanPreview(preview) && preview.status === "DRAFT" ? preview : undefined;
}

export function MemberWorkoutPlanPage() {
    const location = useLocation();
    const navigate = useNavigate();
    const client = useQueryClient();
    const [draftPreview, setDraftPreview] = useState(() => getDraftPreview(location.state));
    const [activationTarget, setActivationTarget] = useState<WorkoutPlanPreview>();
    const [activationResult, setActivationResult] = useState<WorkoutPlanActivationResponse>();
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

    useEffect(() => {
        if (getDraftPreview(location.state)) {
            void navigate(location.pathname, { replace: true, state: null });
        }
    }, [location.pathname, location.state, navigate]);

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
        {draftPreview?.recommendationSource === "FALLBACK_TEMPLATE" && <WorkoutPlanFallbackPreview
            plan={draftPreview}
            isActivating={activationMutation.isPending}
            onActivate={() => openActivationDialog(draftPreview)}
        />}
        {draftPreview && draftPreview.recommendationSource !== "FALLBACK_TEMPLATE" && <section className="workout-preview" aria-label="Bản xem trước giáo án DRAFT">
            <WorkoutPlanHeader plan={draftPreview} label="Bản xem trước giáo án" onActivate={() => openActivationDialog(draftPreview)} isActivating={activationMutation.isPending} />
            <div className="workout-schedule">{draftPreview.workoutSchedule.map((day) => <WorkoutDaySection key={day.dayNumber} day={day} />)}</div>
        </section>}
        {query.isLoading && <div className="workout-state" role="status">Đang tải giáo án hiện hành</div>}
        {query.isError && isMissingWorkoutPlan(query.error) && <section className="workout-state workout-empty-state" aria-labelledby="workout-empty-title">
            <h2 id="workout-empty-title">Chưa có giáo án hiện hành</h2>
            <p>Giáo án ACTIVE của bạn sẽ hiển thị tại đây khi được thiết lập</p>
            <Link className="workout-library-link" to="/exercises">Xem thư viện bài tập</Link>
        </section>}
        {query.isError && !isMissingWorkoutPlan(query.error) && <div className="workout-state workout-error-state" role="alert">
            <p>{workoutPlanErrorMessage(query.error)}</p>
            <button type="button" onClick={() => void query.refetch()}>Thử lại</button>
        </div>}
        {query.data && <div className="workout-plan-content">
            <WorkoutPlanHeader plan={query.data} />
            <Link className="workout-log-link" to="/member/workout-log">Ghi nhật ký tập luyện</Link>
            {query.data.workoutSchedule.length > 0
                ? <div className="workout-schedule">{query.data.workoutSchedule.map((day) => <WorkoutDaySection key={day.dayNumber} day={day} />)}</div>
                : <section className="workout-state workout-empty-state"><h2>Giáo án chưa có buổi tập</h2><p>Thông tin buổi tập sẽ được cập nhật sau</p></section>}
        </div>}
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
