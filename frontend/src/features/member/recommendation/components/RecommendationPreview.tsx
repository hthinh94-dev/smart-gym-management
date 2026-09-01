import { WorkoutDaySection } from "../../workout/components/WorkoutDaySection";
import { cleanRecommendationText, toWorkoutPlanPreview, type MemberRecommendation } from "../types/recommendation.types";
import { NutritionPlanPreview } from "./NutritionPlanPreview";

function formatGeneratedAt(value: string) {
    const date = new Date(value);
    if (Number.isNaN(date.getTime())) return value;
    return new Intl.DateTimeFormat("vi-VN", {
        day: "2-digit",
        month: "2-digit",
        year: "numeric",
        hour: "2-digit",
        minute: "2-digit",
    }).format(date);
}

export function RecommendationPreview({
    recommendation,
    onOpenWorkout,
    onAcceptWorkoutPlan,
    isAccepting = false,
    activationError,
}: {
    recommendation: MemberRecommendation;
    onOpenWorkout: () => void;
    onAcceptWorkoutPlan?: () => void;
    isAccepting?: boolean;
    activationError?: string;
}) {
    const plan = toWorkoutPlanPreview(recommendation);
    const targets = recommendation.calculatedTargets;
    const isDraft = recommendation.workoutPlanStatus === "DRAFT";
    const targetItems = [
        ["BMI", targets.bmi.toFixed(2), "kg/m²"],
        ["BMR", targets.bmr.toFixed(2), "kcal/ngày"],
        ["TDEE", targets.tdee.toFixed(2), "kcal/ngày"],
        ["Năng lượng", targets.dailyCaloriesKcal.toFixed(2), "kcal/ngày"],
        ["Protein", targets.proteinGrams.toFixed(2), "g/ngày"],
        ["Chất béo", targets.fatGrams.toFixed(2), "g/ngày"],
        ["Carb", targets.carbGrams.toFixed(2), "g/ngày"],
    ];

    return <div className="recommendation-preview">
        <section className="recommendation-summary" aria-labelledby="recommendationPreviewTitle">
            <div>
                <p className="page-eyebrow">Lộ trình mới nhất</p>
                <h2 id="recommendationPreviewTitle">{recommendation.aiSuggestion.splitModel}</h2>
                <p>{cleanRecommendationText(recommendation.aiSuggestion.explanation)}</p>
                <small>Tạo lúc {formatGeneratedAt(recommendation.generatedAt)}</small>
            </div>
            <div className="recommendation-summary-actions">
                <span className={recommendation.recommendationSource === "AI_GENERATED" ? "is-ai" : "is-fallback"}>
                    {recommendation.recommendationSource === "AI_GENERATED" ? "AI_GENERATED · AI cá nhân hóa" : "FALLBACK_TEMPLATE · Mẫu dự phòng"}
                </span>
                <button type="button" onClick={onOpenWorkout}>
                    {isDraft ? "Xem và kích hoạt giáo án" : "Mở trang giáo án"}
                </button>
                {isDraft && <button
                    className="recommendation-accept-button"
                    type="button"
                    onClick={onAcceptWorkoutPlan}
                    disabled={isAccepting}
                >
                    {isAccepting ? "Đang chấp nhận giáo án" : "Chấp nhận giáo án"}
                </button>}
            </div>
            {activationError && <p className="recommendation-activation-error" role="alert">{activationError}</p>}
        </section>

        <section className="recommendation-targets" aria-labelledby="recommendationTargetsTitle">
            <header>
                <div>
                    <p className="page-eyebrow">Chỉ tiêu hệ thống</p>
                    <h2 id="recommendationTargetsTitle">Chỉ tiêu được tính từ hồ sơ</h2>
                </div>
            </header>
            <dl>{targetItems.map(([label, value, unit]) => <div key={label}>
                <dt>{label}</dt>
                <dd>{value}</dd>
                <span>{unit}</span>
            </div>)}</dl>
        </section>

        <section className="recommendation-workout" aria-labelledby="workoutPreviewTitle">
            <header>
                <div>
                    <p className="page-eyebrow">Giáo án bản nháp</p>
                    <h2 id="workoutPreviewTitle">{isDraft ? "Giáo án chờ bạn xem và kích hoạt" : "Giáo án đã được xử lý"}</h2>
                </div>
                <span>{plan.workoutSchedule.length} buổi mỗi tuần</span>
            </header>
            <div className="workout-schedule">
                {plan.workoutSchedule.map((day) => <WorkoutDaySection key={day.dayNumber} day={day} />)}
            </div>
        </section>

        <NutritionPlanPreview meals={recommendation.aiSuggestion.nutritionPlan.mealStructure} />
    </div>;
}
