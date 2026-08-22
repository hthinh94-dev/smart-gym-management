import axios from "axios";
import { httpClient } from "../../../../lib/httpClient";
import { PROGRESS_ANALYTICS_ERROR_CODES, type ExerciseWeightMax, type MemberProgressAnalytics, type ProgressAnalyticsApiErrorResponse, type ProgressAnalyticsApiSuccess, type ProgressAnalyticsErrorCode, type WorkoutFrequencyPoint } from "../types/progressAnalytics.types";

function record(value: unknown): value is Record<string, unknown> { return value !== null && typeof value === "object"; }
function positiveInteger(value: unknown): value is number { return typeof value === "number" && Number.isInteger(value) && value > 0; }
function isFrequencyPoint(value: unknown): value is WorkoutFrequencyPoint { return record(value) && Number.isInteger(value.isoWeekYear) && Number.isInteger(value.isoWeek) && typeof value.weekStartDate === "string" && typeof value.weekEndDate === "string" && Number.isInteger(value.trainingDays) && value.trainingDays >= 0; }
function isWeightPoint(value: unknown) { return record(value) && typeof value.logDate === "string" && typeof value.maxWeightUsedKg === "number" && value.maxWeightUsedKg >= 0; }
function isExerciseWeightMax(value: unknown): value is ExerciseWeightMax { return record(value) && positiveInteger(value.exerciseId) && typeof value.exerciseName === "string" && Array.isArray(value.points) && value.points.every(isWeightPoint); }
function isAnalytics(value: unknown): value is MemberProgressAnalytics { return record(value) && Array.isArray(value.timeseries) && value.timeseries.every((point) => record(point) && typeof point.recordDate === "string" && typeof point.weightKg === "number") && Array.isArray(value.workoutFrequencyByWeek) && value.workoutFrequencyByWeek.every(isFrequencyPoint) && Array.isArray(value.weightProgressByExercise) && value.weightProgressByExercise.every(isExerciseWeightMax); }
function isError(value: unknown): value is ProgressAnalyticsApiErrorResponse { return record(value) && value.success === false && typeof value.errorCode === "string" && PROGRESS_ANALYTICS_ERROR_CODES.includes(value.errorCode as ProgressAnalyticsErrorCode) && typeof value.message === "string" && (value.details === undefined || record(value.details)); }
function isSuccess<T>(value: unknown, check: (data: unknown) => data is T): value is ProgressAnalyticsApiSuccess<T> { return record(value) && value.success === true && typeof value.message === "string" && check(value.data); }

export class MemberProgressAnalyticsApiError extends Error {
    constructor(public errorCode: ProgressAnalyticsErrorCode, message: string, public details: Record<string, unknown> = {}) { super(message); this.name = "MemberProgressAnalyticsApiError"; }
}

async function request<T>(call: () => Promise<{ status: number; data: unknown }>, check: (data: unknown) => data is T, fallback: string): Promise<T> {
    let response: { status: number; data: unknown };
    try { response = await call(); } catch (error) {
        if (!axios.isAxiosError(error) || !error.response) throw new MemberProgressAnalyticsApiError("NETWORK-001", "Không thể kết nối đến hệ thống");
        response = { status: error.response.status, data: error.response.data };
    }
    if (isError(response.data)) throw new MemberProgressAnalyticsApiError(response.data.errorCode, response.data.message, response.data.details ?? {});
    if (response.status < 200 || response.status >= 300 || !isSuccess(response.data, check)) throw new MemberProgressAnalyticsApiError("SYS-001", fallback);
    return response.data.data;
}

function dateParams(startDate?: string, endDate?: string) {
    const params: Record<string, string> = {};
    if (startDate) params.startDate = startDate;
    if (endDate) params.endDate = endDate;
    return params;
}

export function getMemberProgressAnalytics(startDate?: string, endDate?: string) {
    return request(() => httpClient.get("/member/body-progress/analytics", { params: dateParams(startDate, endDate) }), isAnalytics, "Phản hồi phân tích tiến độ không đúng contract");
}

export function progressAnalyticsErrorMessage(error: unknown) {
    if (!(error instanceof MemberProgressAnalyticsApiError)) return "Không thể tải dữ liệu phân tích tiến độ";
    const messages: Partial<Record<ProgressAnalyticsErrorCode, string>> = {
        "ACC-004": "Tài khoản đang bị khóa",
        "ACC-005": "Phiên đăng nhập đã hết hạn",
        "ACC-006": "Tài khoản đã bị vô hiệu hóa",
        "NETWORK-001": "Không thể kết nối đến hệ thống",
        "SYS-001": "Phản hồi phân tích tiến độ không đúng contract",
        "AUTH-002": "Tài khoản không có quyền xem tiến độ",
        "VAL-001": "Khoảng ngày không hợp lệ",
    };
    return messages[error.errorCode] ?? error.message.replace(/[.]+$/, "");
}

export { isAnalytics, isExerciseWeightMax, isFrequencyPoint };
