import type { WorkoutPlanPreview } from "../types/workoutPlan.types";

// Test fixture only. Recommendation API M5 sẽ cung cấp dữ liệu thật khi tích hợp.
export const fallbackWorkoutPlan: WorkoutPlanPreview = {
    workoutPlanId: 9001,
    planName: "Giáo án toàn thân 3 buổi",
    splitModel: "Toàn thân luân phiên",
    status: "DRAFT",
    recommendationSource: "FALLBACK_TEMPLATE",
    explanation: "Giáo án dự phòng được tạo từ danh sách bài tập phù hợp với hồ sơ hiện tại",
    workoutSchedule: [
        {
            dayNumber: 1,
            dayName: "Buổi 1: Toàn thân",
            focus: "Nền tảng sức mạnh",
            exercises: [
                { exerciseId: 101, exerciseName: "Goblet Squat", exerciseOrder: 1, plannedSets: 3, plannedReps: 10, plannedRpe: 6.5, restSeconds: 90, equipmentRequired: ["DUMBBELL"] },
                { exerciseId: 102, exerciseName: "Dumbbell Bench Press", exerciseOrder: 2, plannedSets: 3, plannedReps: 10, plannedRpe: 6.5, restSeconds: 90, equipmentRequired: ["DUMBBELL", "BENCH"] },
            ],
        },
        {
            dayNumber: 2,
            dayName: "Buổi 2: Toàn thân",
            focus: "Kiểm soát vận động",
            exercises: [
                { exerciseId: 103, exerciseName: "Cable Row", exerciseOrder: 1, plannedSets: 3, plannedReps: 12, plannedRpe: 6.5, restSeconds: 90, equipmentRequired: ["CABLE"] },
            ],
        },
        {
            dayNumber: 3,
            dayName: "Buổi 3: Toàn thân",
            focus: "Sức bền cơ bắp",
            exercises: [
                { exerciseId: 104, exerciseName: "Leg Press", exerciseOrder: 1, plannedSets: 3, plannedReps: 12, plannedRpe: 6.5, restSeconds: 90, equipmentRequired: ["MACHINE"] },
            ],
        },
    ],
};
