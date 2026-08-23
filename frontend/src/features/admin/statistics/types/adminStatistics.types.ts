export type AdminStatistics = { totalMembers: number; activeSubscriptions: number; totalExercises: number; totalConfirmedSubscriptionValue: number; generatedAt: string };
export type AdminStatisticsErrorCode = "ACC-004" | "ACC-005" | "ACC-006" | "AUTH-002" | "NETWORK-001" | "SYS-001";
export type AdminStatisticsErrorResponse = { success: false; errorCode: AdminStatisticsErrorCode; message: string; details?: Record<string, unknown> };
