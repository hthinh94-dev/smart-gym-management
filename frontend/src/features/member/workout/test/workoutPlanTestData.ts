import type { CurrentWorkoutPlan, WorkoutPlanPreview } from "../types/workoutPlan.types";

export const currentWorkoutPlan: CurrentWorkoutPlan = {
    workoutPlanId: 301,
    planName: "Full Body 2 buổi",
    status: "ACTIVE",
    recommendationSource: "AI_GENERATED",
    activatedAt: "2026-07-15T14:15:00Z",
    nutritionPlan: { mealStructure: [{ mealName: "Breakfast", timeSuggest: "07:00", foods: ["Oatmeal - 80 g"], description: "Dinh dưỡng nạp vào: 675 kcal" }] },
    workoutSchedule: [
        {
            dayNumber: 1,
            dayName: "Buổi 1: Toàn thân",
            focus: "Sức mạnh nền tảng",
            exercises: [
                { exerciseId: 12, exerciseName: "Dumbbell Bench Press", exerciseOrder: 1, plannedSets: 4, plannedReps: 10, plannedRpe: 8, restSeconds: 90, notes: "Kiểm soát tốc độ hạ tạ" },
                { exerciseId: 15, exerciseName: "Goblet Squat", exerciseOrder: 2, plannedSets: 3, plannedReps: 12, plannedRpe: 7.5, restSeconds: 75, notes: null },
            ],
        },
        {
            dayNumber: 2,
            dayName: "Buổi 2: Thân trên",
            exercises: [{ exerciseId: 22, exerciseName: "Seated Row", exerciseOrder: 1, plannedSets: 4, plannedReps: 10, plannedRpe: 8, restSeconds: 90 }],
        },
    ],
};

export const draftWorkoutPlan: WorkoutPlanPreview = {
    ...currentWorkoutPlan,
    workoutPlanId: 302,
    planName: "Upper Lower 4 buổi",
    status: "DRAFT",
    activatedAt: null,
};
