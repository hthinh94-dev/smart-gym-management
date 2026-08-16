import { WorkoutDaySection } from "./WorkoutDaySection";
import { WorkoutPlanHeader } from "./WorkoutPlanHeader";
import type { WorkoutPlanPreview } from "../types/workoutPlan.types";

interface WorkoutPlanFallbackPreviewProps {
    plan: WorkoutPlanPreview;
    isActivating: boolean;
    onActivate: () => void;
}

export function WorkoutPlanFallbackPreview({ plan, isActivating, onActivate }: WorkoutPlanFallbackPreviewProps) {
    return <section className="workout-fallback-preview" aria-label="Bản xem trước giáo án fallback">
        <div className="workout-fallback-notice">
            <div>
                <p className="page-eyebrow">Phương án dự phòng</p>
                <h2>Giáo án fallback theo quy tắc</h2>
                <p>Backend đã chọn bài tập ACTIVE phù hợp với hồ sơ, thiết bị và các giới hạn vận động của bạn</p>
            </div>
            {plan.splitModel && <p className="workout-fallback-split">{plan.splitModel}</p>}
        </div>
        <WorkoutPlanHeader plan={plan} label="Bản xem trước giáo án" onActivate={onActivate} isActivating={isActivating} />
        {plan.explanation && <p className="workout-fallback-explanation">{plan.explanation}</p>}
        <div className="workout-schedule">{plan.workoutSchedule.map((day) => <WorkoutDaySection key={day.dayNumber} day={day} />)}</div>
    </section>;
}
