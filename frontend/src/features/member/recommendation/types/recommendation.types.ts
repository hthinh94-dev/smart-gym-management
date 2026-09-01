import type { CalculatedTargets } from "../../profile/types/memberProfile.types";
import type { WorkoutPlanPreview, WorkoutPlanStatus } from "../../workout/types/workoutPlan.types";

export const RECOMMENDATION_SOURCES = ["AI_GENERATED", "FALLBACK_TEMPLATE"] as const;
export type RecommendationSource = typeof RECOMMENDATION_SOURCES[number];

export const RECOMMENDATION_WARNING_CODES = ["AI_TIMEOUT", "AI_RESPONSE_INVALID"] as const;
export type RecommendationWarningCode = typeof RECOMMENDATION_WARNING_CODES[number];

export interface RecommendationExercise {
    exerciseId: number;
    exerciseName: string;
    plannedSets: number;
    plannedReps: number;
    plannedRpe: number;
    restSeconds: number;
    notes?: string | null;
}

export interface RecommendationWorkoutDay {
    dayNumber: number;
    dayName: string;
    recoveryDaysBeforeNext: number;
    exercises: RecommendationExercise[];
}

export interface NutritionMealSuggestion {
    mealName: string;
    timeSuggest: string;
    foods: string[];
    description: string;
}

export interface MemberRecommendation {
    recommendationId: number;
    workoutPlanId: number;
    workoutPlanStatus: WorkoutPlanStatus;
    recommendationSource: RecommendationSource;
    warningCode?: RecommendationWarningCode | null;
    generatedAt: string;
    calculatedTargets: CalculatedTargets;
    aiSuggestion: {
        splitModel: string;
        explanation: string;
        workoutSchedule: RecommendationWorkoutDay[];
        nutritionPlan: {
            mealStructure: NutritionMealSuggestion[];
        };
    };
}

export interface RecommendationApiSuccess {
    success: true;
    message: string;
    data: MemberRecommendation;
}

export interface RecommendationApiErrorResponse {
    success: false;
    errorCode: string;
    message: string;
    details?: Record<string, unknown>;
}

export function cleanRecommendationText(value: string) {
    return value.trim().replace(/[.]+$/, "");
}

export function toWorkoutPlanPreview(recommendation: MemberRecommendation): WorkoutPlanPreview {
    return {
        workoutPlanId: recommendation.workoutPlanId,
        planName: recommendation.aiSuggestion.splitModel,
        status: recommendation.workoutPlanStatus,
        recommendationSource: recommendation.recommendationSource,
        activatedAt: null,
        splitModel: recommendation.aiSuggestion.splitModel,
        explanation: cleanRecommendationText(recommendation.aiSuggestion.explanation),
        workoutSchedule: recommendation.aiSuggestion.workoutSchedule.map((day) => ({
            dayNumber: day.dayNumber,
            dayName: day.dayName,
            focus: `Nghỉ ${day.recoveryDaysBeforeNext} ngày trước buổi tập tiếp theo.`,
            exercises: day.exercises.map((exercise, index) => ({
                ...exercise,
                notes: exercise.notes ? cleanRecommendationText(exercise.notes) : exercise.notes,
                exerciseOrder: index + 1,
            })),
        })),
    };
}
