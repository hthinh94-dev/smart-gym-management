import { render, screen } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { describe, expect, it, vi } from "vitest";
import type { MemberRecommendation } from "../types/recommendation.types";
import { RecommendationPreview } from "./RecommendationPreview";

const recommendation: MemberRecommendation = {
    recommendationId: 201,
    workoutPlanId: 301,
    workoutPlanStatus: "DRAFT",
    recommendationSource: "AI_GENERATED",
    generatedAt: "2026-08-19T08:00:00Z",
    calculatedTargets: {
        bmi: 23.67,
        bmr: 1683.75,
        tdee: 2609.81,
        dailyCaloriesKcal: 2909.81,
        proteinGrams: 159.5,
        fatGrams: 80.83,
        carbGrams: 386.09,
    },
    aiSuggestion: {
        splitModel: "Push Pull Legs",
        explanation: "Lịch tập phù hợp với mục tiêu của bạn",
        workoutSchedule: [{
            dayNumber: 1,
            dayName: "Buổi 1: Đẩy",
            recoveryDaysBeforeNext: 2,
            exercises: [{
                exerciseId: 12,
                exerciseName: "Dumbbell Bench Press",
                plannedSets: 4,
                plannedReps: 10,
                plannedRpe: 8,
                restSeconds: 90,
                notes: "Kiểm soát tốc độ hạ tạ",
            }],
        }],
        nutritionPlan: {
            mealStructure: [{
                mealName: "Bữa sáng",
                timeSuggest: "07:00",
                foods: ["Trứng gà", "Yến mạch"],
                description: "Bữa sáng cân bằng đạm và tinh bột",
            }],
        },
    },
};

describe("RecommendationPreview", () => {
    it("hiển thị nguồn AI, targets, từng ngày tập và từng bữa", () => {
        render(<RecommendationPreview recommendation={recommendation} onOpenWorkout={vi.fn()} />);

        expect(screen.getByText("AI_GENERATED · AI cá nhân hóa")).toBeInTheDocument();
        expect(screen.getByText("23.67")).toBeInTheDocument();
        expect(screen.getByRole("heading", { name: "Buổi 1: Đẩy" })).toBeInTheDocument();
        expect(screen.getByText("Dumbbell Bench Press")).toBeInTheDocument();
        expect(screen.getByRole("heading", { name: "Bữa sáng" })).toBeInTheDocument();
        expect(screen.getByText("Trứng gà")).toBeInTheDocument();
        expect(screen.getByText("Dinh dưỡng nạp vào")).toBeInTheDocument();
        expect(screen.getByText("Nghỉ 2 ngày trước buổi tập tiếp theo.")).toBeInTheDocument();
    });

    it("cho phép mở giáo án DRAFT để kích hoạt ở trang Workout", async () => {
        const onOpenWorkout = vi.fn();
        const user = userEvent.setup();
        render(<RecommendationPreview recommendation={recommendation} onOpenWorkout={onOpenWorkout} />);

        await user.click(screen.getByRole("button", { name: "Xem và kích hoạt giáo án" }));
        expect(onOpenWorkout).toHaveBeenCalledTimes(1);
    });

    it("chỉ hiển thị nút chấp nhận cho giáo án DRAFT", async () => {
        const onAcceptWorkoutPlan = vi.fn();
        const user = userEvent.setup();
        const { rerender } = render(<RecommendationPreview
            recommendation={recommendation}
            onOpenWorkout={vi.fn()}
            onAcceptWorkoutPlan={onAcceptWorkoutPlan}
        />);

        await user.click(screen.getByRole("button", { name: "Chấp nhận giáo án" }));
        expect(onAcceptWorkoutPlan).toHaveBeenCalledTimes(1);

        rerender(<RecommendationPreview
            recommendation={{ ...recommendation, workoutPlanStatus: "ACTIVE" }}
            onOpenWorkout={vi.fn()}
            onAcceptWorkoutPlan={onAcceptWorkoutPlan}
        />);
        expect(screen.queryByRole("button", { name: "Chấp nhận giáo án" })).not.toBeInTheDocument();
    });

    it("hiển thị nguồn fallback theo contract và vẫn cho xem giáo án", () => {
        render(<RecommendationPreview
            recommendation={{ ...recommendation, recommendationSource: "FALLBACK_TEMPLATE", warningCode: "AI_TIMEOUT" }}
            onOpenWorkout={vi.fn()}
        />);

        expect(screen.getByText("FALLBACK_TEMPLATE · Mẫu dự phòng")).toBeInTheDocument();
        expect(screen.getByRole("button", { name: "Xem và kích hoạt giáo án" })).toBeInTheDocument();
    });
});
