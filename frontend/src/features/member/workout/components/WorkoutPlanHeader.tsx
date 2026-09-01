import { Link } from "react-router-dom";
import type { WorkoutPlanPreview } from "../types/workoutPlan.types";

const sourceLabels: Record<WorkoutPlanPreview["recommendationSource"], string> = {
    AI_GENERATED: "Đề xuất bằng AI",
    MANUAL: "Do huấn luyện viên thiết lập",
    FALLBACK_TEMPLATE: "Fallback theo quy tắc",
};

function formatActivatedAt(value: string) {
    const date = new Date(value);
    if (Number.isNaN(date.getTime())) return value;
    return new Intl.DateTimeFormat("vi-VN", { dateStyle: "medium", timeStyle: "short" }).format(date);
}

interface WorkoutPlanHeaderProps {
    plan: WorkoutPlanPreview;
    label?: string;
    onActivate?: () => void;
    isActivating?: boolean;
}

export function WorkoutPlanHeader({ plan, label = "Giáo án hiện hành", onActivate, isActivating = false }: WorkoutPlanHeaderProps) {
    const canActivate = plan.status === "DRAFT" && onActivate !== undefined;
    return <header className="workout-plan-header">
        <div>
            <p className="page-eyebrow">{label}</p>
            <div className="workout-plan-title-row">
                <h1>{plan.planName}</h1>
                <span className={`workout-status-badge workout-status-${plan.status.toLowerCase()}`}>{plan.status}</span>
            </div>
            <p className="workout-plan-meta">{sourceLabels[plan.recommendationSource]}{plan.activatedAt ? ` · Kích hoạt ${formatActivatedAt(plan.activatedAt)}` : " · Đang chờ kích hoạt"}</p>
        </div>
        <div className="workout-header-actions">
            <Link className="workout-library-link" to="/member/exercises">Xem thư viện bài tập</Link>
            {canActivate && <button className="workout-activate-button" type="button" onClick={onActivate} disabled={isActivating}>Kích hoạt giáo án</button>}
        </div>
    </header>;
}
