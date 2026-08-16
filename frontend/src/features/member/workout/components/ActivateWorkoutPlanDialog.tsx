import { useEffect } from "react";
import type { WorkoutPlanPreview } from "../types/workoutPlan.types";

interface ActivateWorkoutPlanDialogProps {
    plan: WorkoutPlanPreview;
    isPending: boolean;
    error?: string;
    onCancel: () => void;
    onConfirm: () => void;
}

export function ActivateWorkoutPlanDialog({ plan, isPending, error, onCancel, onConfirm }: ActivateWorkoutPlanDialogProps) {
    useEffect(() => {
        function handleKeyDown(event: KeyboardEvent) {
            if (event.key === "Escape" && !isPending) onCancel();
        }
        document.addEventListener("keydown", handleKeyDown);
        return () => document.removeEventListener("keydown", handleKeyDown);
    }, [isPending, onCancel]);

    return <div className="workout-dialog-backdrop" role="presentation" onMouseDown={(event) => {
        if (event.target === event.currentTarget && !isPending) onCancel();
    }}>
        <section className="workout-activate-dialog" role="dialog" aria-modal="true" aria-labelledby="activateWorkoutPlanTitle">
            <p className="page-eyebrow">Xác nhận kích hoạt</p>
            <h2 id="activateWorkoutPlanTitle">Kích hoạt giáo án</h2>
            <p>Bạn có chắc muốn kích hoạt giáo án “{plan.planName}”?</p>
            <p className="workout-dialog-warning">Giáo án ACTIVE hiện tại sẽ chuyển sang ARCHIVED và không thể tự khôi phục</p>
            {error && <div className="workout-dialog-error" role="alert">{error}</div>}
            <div className="workout-dialog-actions">
                <button type="button" onClick={onCancel} disabled={isPending}>Quay lại</button>
                <button className="workout-activate-action" type="button" onClick={onConfirm} disabled={isPending}>
                    {isPending ? "Đang kích hoạt" : "Xác nhận kích hoạt"}
                </button>
            </div>
        </section>
    </div>;
}
