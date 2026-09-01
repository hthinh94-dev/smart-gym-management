import type { WorkoutPlanExercise } from "../../workout/types/workoutPlan.types";

export const WORKOUT_LOG_ERROR_CODES = ["SUB-001", "WRK-001", "EXR-001", "VAL-001", "ACC-004", "ACC-005", "ACC-006", "NETWORK-001", "SYS-001", "CON-001"] as const;
export type WorkoutLogErrorCode = typeof WORKOUT_LOG_ERROR_CODES[number];

export type WorkoutLogRequest = {
    exerciseId: number;
    workoutPlanDetailId: number;
    logDate: string;
    actualSets: number;
    actualReps: number;
    weightUsedKg: number;
    actualRpe: number;
    notes?: string;
};

export type WorkoutLog = WorkoutLogRequest & {
    logId: number;
    memberId: number;
    exerciseName: string;
    createdAt?: string;
    updatedAt?: string;
};

export type WorkoutLogHistoryItem = {
    logDate: string;
    maxWeightUsedKg: number;
    totalSets: number;
    avgReps: number;
    avgRpe: number;
};

export type WorkoutLogExerciseHistory = {
    exerciseId: number;
    exerciseName: string;
    history: WorkoutLogHistoryItem[];
};

export type WorkoutLogPage = {
    content: WorkoutLog[];
    totalElements: number;
    totalPages: number;
    currentPage: number;
    pageSize: number;
};

export type WorkoutLogFilters = {
    page: number;
    size: number;
    startDate: string;
    endDate: string;
    exerciseId?: number;
};

export type WorkoutLogApiErrorResponse = {
    success: false;
    errorCode: WorkoutLogErrorCode;
    message: string;
    details?: Record<string, unknown>;
};

export type WorkoutLogApiSuccess<T> = {
    success: true;
    message: string;
    data: T;
};

export type WorkoutLogExerciseOption = WorkoutPlanExercise & { dayName: string; dayNumber: number };
