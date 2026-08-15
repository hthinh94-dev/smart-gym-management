export const WORKOUT_PLAN_SOURCES = ["AI_GENERATED", "MANUAL", "FALLBACK_TEMPLATE"] as const;
export type WorkoutPlanSource = typeof WORKOUT_PLAN_SOURCES[number];
export type WorkoutPlanStatus = "ACTIVE";

export interface WorkoutPlanExercise {
    exerciseId: number;
    exerciseName: string;
    exerciseOrder: number;
    plannedSets: number;
    plannedReps: number;
    plannedRpe: number;
    restSeconds: number;
    notes?: string | null;
}

export interface WorkoutDay {
    dayNumber: number;
    dayName: string;
    focus?: string | null;
    exercises: WorkoutPlanExercise[];
}

export interface CurrentWorkoutPlan {
    workoutPlanId: number;
    planName: string;
    status: WorkoutPlanStatus;
    recommendationSource: WorkoutPlanSource;
    activatedAt: string;
    workoutSchedule: WorkoutDay[];
}

export interface WorkoutPlanErrorResponse {
    success: false;
    errorCode: string;
    message: string;
    details?: Record<string, unknown>;
}
