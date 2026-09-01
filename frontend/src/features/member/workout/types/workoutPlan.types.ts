import type { Equipment } from "../../../exercises/types/exercise.types";
import type { NutritionMealSuggestion } from "../../recommendation/types/recommendation.types";

export const WORKOUT_PLAN_SOURCES = ["AI_GENERATED", "MANUAL", "FALLBACK_TEMPLATE"] as const;
export type WorkoutPlanSource = typeof WORKOUT_PLAN_SOURCES[number];
export const WORKOUT_PLAN_STATUSES = ["DRAFT", "ACTIVE", "ARCHIVED"] as const;
export type WorkoutPlanStatus = typeof WORKOUT_PLAN_STATUSES[number];

export interface WorkoutPlanExercise {
    exerciseId: number;
    workoutPlanDetailId?: number;
    exerciseName: string;
    exerciseOrder: number;
    plannedSets: number;
    plannedReps: number;
    plannedRpe: number;
    restSeconds: number;
    equipmentRequired?: Equipment[];
    notes?: string | null;
}

export interface WorkoutDay {
    dayNumber: number;
    dayName: string;
    focus?: string | null;
    exercises: WorkoutPlanExercise[];
}

export interface WorkoutPlanDetails {
    workoutPlanId: number;
    planName: string;
    recommendationSource: WorkoutPlanSource;
    workoutSchedule: WorkoutDay[];
}

export interface CurrentWorkoutPlan extends WorkoutPlanDetails {
    status: "ACTIVE";
    activatedAt: string;
    nutritionPlan?: { mealStructure: NutritionMealSuggestion[] } | null;
}

export interface WorkoutPlanPreview extends WorkoutPlanDetails {
    status: WorkoutPlanStatus;
    activatedAt?: string | null;
    splitModel?: string;
    explanation?: string | null;
}

export interface WorkoutPlanActivationResponse {
    workoutPlanId: number;
    previousStatus: "DRAFT";
    status: "ACTIVE";
    archivedWorkoutPlanId: number | null;
    activatedAt: string;
}

export interface WorkoutPlanArchiveResponse {
    workoutPlanId: number;
    previousStatus: "DRAFT" | "ACTIVE";
    status: "ARCHIVED";
    archivedAt: string;
}

export interface WorkoutPlanExerciseUpdateRequest {
    exerciseId: number;
    plannedSets: number;
    plannedReps: number;
    plannedRpe: number;
    restSeconds: number;
    notes?: string;
}

export interface WorkoutPlanExerciseUpdateResponse {
    exercise: WorkoutPlanExercise;
    updatedAt: string;
}

export interface WorkoutPlanErrorResponse {
    success: false;
    errorCode: string;
    message: string;
    details?: Record<string, unknown>;
}
