import { Link } from "react-router-dom";
import type { CurrentWorkoutPlan } from "../types/workoutPlan.types";

const sourceLabels: Record<CurrentWorkoutPlan["recommendationSource"], string> = {
    AI_GENERATED: "Đề xuất bằng AI",
    MANUAL: "Do huấn luyện viên thiết lập",
    FALLBACK_TEMPLATE: "Mẫu giáo án mặc định",
};

function formatActivatedAt(value: string) {
    const date = new Date(value);
    if (Number.isNaN(date.getTime())) return value;
    return new Intl.DateTimeFormat("vi-VN", { dateStyle: "medium", timeStyle: "short" }).format(date);
}

export function WorkoutPlanHeader({ plan }: { plan: CurrentWorkoutPlan }) {
    return <header className="workout-plan-header">
        <div>
            <p className="page-eyebrow">Giáo án hiện hành</p>
            <div className="workout-plan-title-row">
                <h1>{plan.planName}</h1>
                <span className="workout-status-badge">{plan.status}</span>
            </div>
            <p className="workout-plan-meta">{sourceLabels[plan.recommendationSource]} · Kích hoạt {formatActivatedAt(plan.activatedAt)}</p>
        </div>
        <Link className="workout-library-link" to="/exercises">Xem thư viện bài tập</Link>
    </header>;
}
