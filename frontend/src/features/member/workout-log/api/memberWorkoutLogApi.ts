import axios from "axios";
import { httpClient } from "../../../../lib/httpClient";
import { WORKOUT_LOG_ERROR_CODES, type WorkoutLog, type WorkoutLogApiErrorResponse, type WorkoutLogApiSuccess, type WorkoutLogExerciseHistory, type WorkoutLogFilters, type WorkoutLogPage, type WorkoutLogRequest, type WorkoutLogErrorCode } from "../types/workoutLog.types";

function record(value: unknown): value is Record<string, unknown> { return value !== null && typeof value === "object"; }
function positiveInteger(value: unknown): value is number { return typeof value === "number" && Number.isInteger(value) && value > 0; }
function isLog(value: unknown): value is WorkoutLog {
    return record(value) && positiveInteger(value.logId) && positiveInteger(value.memberId)
        && positiveInteger(value.exerciseId) && typeof value.exerciseName === "string"
        && positiveInteger(value.workoutPlanDetailId) && typeof value.logDate === "string"
        && Number.isInteger(value.actualSets) && Number.isInteger(value.actualReps)
        && typeof value.weightUsedKg === "number" && typeof value.actualRpe === "number"
        && (value.notes === undefined || value.notes === null || typeof value.notes === "string")
        && (value.createdAt === undefined || typeof value.createdAt === "string")
        && (value.updatedAt === undefined || typeof value.updatedAt === "string");
}
function isPage(value: unknown): value is WorkoutLogPage {
    return record(value) && Array.isArray(value.content) && value.content.every(isLog)
        && ["totalElements", "totalPages", "currentPage", "pageSize"].every((key) => typeof value[key] === "number" && Number.isInteger(value[key] as number) && (key === "pageSize" ? (value[key] as number) > 0 : (value[key] as number) >= 0));
}
function isHistoryItem(value: unknown) { return record(value) && typeof value.logDate === "string" && typeof value.maxWeightUsedKg === "number" && typeof value.totalSets === "number" && typeof value.avgReps === "number" && typeof value.avgRpe === "number"; }
function isExerciseHistory(value: unknown): value is WorkoutLogExerciseHistory { return record(value) && positiveInteger(value.exerciseId) && typeof value.exerciseName === "string" && Array.isArray(value.history) && value.history.every(isHistoryItem); }
function isError(value: unknown): value is WorkoutLogApiErrorResponse { return record(value) && value.success === false && typeof value.errorCode === "string" && WORKOUT_LOG_ERROR_CODES.includes(value.errorCode as WorkoutLogErrorCode) && typeof value.message === "string" && (value.details === undefined || record(value.details)); }
function isSuccess<T>(value: unknown, check: (data: unknown) => data is T): value is WorkoutLogApiSuccess<T> { return record(value) && value.success === true && typeof value.message === "string" && check(value.data); }

export class MemberWorkoutLogApiError extends Error {
    constructor(public errorCode: WorkoutLogErrorCode, message: string, public details: Record<string, unknown> = {}) { super(message); this.name = "MemberWorkoutLogApiError"; }
}

async function request<T>(call: () => Promise<{ status: number; data: unknown }>, check: (data: unknown) => data is T, fallback: string): Promise<{ status: number; message: string; data: T }> {
    let response: { status: number; data: unknown };
    try { response = await call(); } catch (error) {
        if (!axios.isAxiosError(error) || !error.response) throw new MemberWorkoutLogApiError("NETWORK-001", "Không thể kết nối đến hệ thống");
        response = { status: error.response.status, data: error.response.data };
    }
    if (isError(response.data)) throw new MemberWorkoutLogApiError(response.data.errorCode, response.data.message, response.data.details ?? {});
    if (response.status < 200 || response.status >= 300 || !isSuccess(response.data, check)) throw new MemberWorkoutLogApiError("SYS-001", fallback);
    return { status: response.status, message: response.data.message, data: response.data.data };
}

export function upsertWorkoutLog(payload: WorkoutLogRequest) { return request(() => httpClient.post("/member/workout-logs", payload), isLog, "Phản hồi ghi nhật ký không đúng contract"); }

export function getWorkoutLogHistory(filters: WorkoutLogFilters) {
    const params: Record<string, string | number> = { page: filters.page, size: filters.size };
    if (filters.startDate) params.startDate = filters.startDate;
    if (filters.endDate) params.endDate = filters.endDate;
    if (filters.exerciseId) params.exerciseId = filters.exerciseId;
    return request(() => httpClient.get("/member/workout-logs", { params }), isPage, "Phản hồi lịch sử nhật ký không đúng contract");
}

export function getWorkoutLogExerciseHistory(exerciseId: number) { return request(() => httpClient.get(`/member/workout-logs/exercises/${exerciseId}`), isExerciseHistory, "Phản hồi lịch sử bài tập không đúng contract"); }

export function workoutLogErrorMessage(error: unknown) {
    if (!(error instanceof MemberWorkoutLogApiError)) return "Không thể xử lý nhật ký tập luyện";
    const messages: Partial<Record<WorkoutLogErrorCode, string>> = {
        "SUB-001": "Bạn cần có gói tập ACTIVE còn hiệu lực để ghi nhật ký",
        "WRK-001": "Bài tập không thuộc giáo án ACTIVE của bạn",
        "EXR-001": "Không tìm thấy bài tập để xem lịch sử",
        "VAL-001": "Dữ liệu nhật ký chưa hợp lệ, vui lòng kiểm tra lại",
        "ACC-004": "Tài khoản đang bị khóa",
        "ACC-005": "Phiên đăng nhập đã hết hạn",
        "ACC-006": "Tài khoản đã bị vô hiệu hóa",
        "NETWORK-001": "Không thể kết nối đến hệ thống",
        "CON-001": "Dữ liệu vừa được cập nhật ở nơi khác, vui lòng tải lại",
        "SYS-001": "Phản hồi hệ thống không đúng contract",
    };
    return messages[error.errorCode] ?? error.message.replace(/[.]+$/, "");
}

export { isLog, isPage, isExerciseHistory };
