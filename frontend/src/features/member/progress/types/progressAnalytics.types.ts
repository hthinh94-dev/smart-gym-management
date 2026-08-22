export const PROGRESS_ANALYTICS_ERROR_CODES = ["ACC-004", "ACC-005", "ACC-006", "AUTH-002", "VAL-001", "NETWORK-001", "SYS-001"] as const;
export type ProgressAnalyticsErrorCode = typeof PROGRESS_ANALYTICS_ERROR_CODES[number];

export type WorkoutFrequencyPoint = {
    isoWeekYear: number;
    isoWeek: number;
    weekStartDate: string;
    weekEndDate: string;
    trainingDays: number;
};

export type WeightMaxPoint = {
    logDate: string;
    maxWeightUsedKg: number;
};

export type ExerciseWeightMax = {
    exerciseId: number;
    exerciseName: string;
    points: WeightMaxPoint[];
};

export type BodyProgressAnalyticsPoint = { recordDate: string; weightKg: number };

export type MemberProgressAnalytics = {
    timeseries: BodyProgressAnalyticsPoint[];
    workoutFrequencyByWeek: WorkoutFrequencyPoint[];
    weightProgressByExercise: ExerciseWeightMax[];
};

export type ProgressAnalyticsApiErrorResponse = {
    success: false;
    errorCode: ProgressAnalyticsErrorCode;
    message: string;
    details?: Record<string, unknown>;
};

export type ProgressAnalyticsApiSuccess<T> = {
    success: true;
    message: string;
    data: T;
};
