import type { WorkoutPlanActivationResponse } from "../types/workoutPlan.types";

export function WorkoutPlanActivationResult({ result, onDismiss }: { result: WorkoutPlanActivationResponse; onDismiss: () => void }) {
    return <section className="workout-activation-result" role="status" aria-live="polite">
        <div>
            <p className="page-eyebrow">Cập nhật giáo án</p>
            <h2>Kích hoạt giáo án thành công</h2>
            <p>Giáo án mới đã ở trạng thái ACTIVE{result.archivedWorkoutPlanId ? " và giáo án hiện hành trước đó đã được lưu trữ" : ""}</p>
        </div>
        <button type="button" onClick={onDismiss}>Đóng thông báo</button>
    </section>;
}
