import axios from "axios";
import { httpClient } from "../../../../lib/httpClient";
import { EQUIPMENT, type Equipment } from "../../../exercises/types/exercise.types";
import { WORKOUT_PLAN_SOURCES, WORKOUT_PLAN_STATUSES, type CurrentWorkoutPlan, type WorkoutDay, type WorkoutPlanActivationResponse, type WorkoutPlanArchiveResponse, type WorkoutPlanErrorResponse, type WorkoutPlanExercise, type WorkoutPlanExerciseUpdateRequest, type WorkoutPlanExerciseUpdateResponse, type WorkoutPlanPreview } from "../types/workoutPlan.types";
import { isMeal } from "../../recommendation/api/memberRecommendationApi";

function isRecord(value: unknown): value is Record<string, unknown> {
    return value !== null && typeof value === "object";
}

function isEquipmentArray(value: unknown): value is Equipment[] {
    return Array.isArray(value) && value.every((item) => typeof item === "string" && EQUIPMENT.includes(item as Equipment));
}

function isWorkoutPlanExercise(value: unknown): value is WorkoutPlanExercise {
    return isRecord(value)
        && Number.isInteger(value.exerciseId) && value.exerciseId > 0
        && (value.workoutPlanDetailId === undefined || (Number.isInteger(value.workoutPlanDetailId) && value.workoutPlanDetailId > 0))
        && typeof value.exerciseName === "string" && value.exerciseName.trim().length > 0
        && Number.isInteger(value.exerciseOrder) && value.exerciseOrder > 0
        && Number.isInteger(value.plannedSets) && value.plannedSets >= 1 && value.plannedSets <= 5
        && Number.isInteger(value.plannedReps) && value.plannedReps >= 1 && value.plannedReps <= 30
        && typeof value.plannedRpe === "number" && value.plannedRpe >= 6 && value.plannedRpe <= 9
        && Number.isInteger(value.restSeconds) && value.restSeconds >= 30 && value.restSeconds <= 300
        && (value.equipmentRequired === undefined || isEquipmentArray(value.equipmentRequired))
        && (value.notes === undefined || value.notes === null || typeof value.notes === "string");
}

function isWorkoutDay(value: unknown): value is WorkoutDay {
    return isRecord(value)
        && Number.isInteger(value.dayNumber) && value.dayNumber > 0
        && typeof value.dayName === "string" && value.dayName.trim().length > 0
        && (value.focus === undefined || value.focus === null || typeof value.focus === "string")
        && Array.isArray(value.exercises) && value.exercises.every(isWorkoutPlanExercise);
}

export function isCurrentWorkoutPlan(value: unknown): value is CurrentWorkoutPlan {
    return isRecord(value)
        && Number.isInteger(value.workoutPlanId) && value.workoutPlanId > 0
        && typeof value.planName === "string" && value.planName.trim().length > 0
        && value.status === "ACTIVE"
        && typeof value.recommendationSource === "string"
        && WORKOUT_PLAN_SOURCES.includes(value.recommendationSource as typeof WORKOUT_PLAN_SOURCES[number])
        && typeof value.activatedAt === "string"
        && Array.isArray(value.workoutSchedule) && value.workoutSchedule.every(isWorkoutDay)
        && (value.nutritionPlan === undefined || value.nutritionPlan === null
            || (isRecord(value.nutritionPlan) && Array.isArray(value.nutritionPlan.mealStructure)
                && value.nutritionPlan.mealStructure.every(isMeal)));
}

export function isWorkoutPlanPreview(value: unknown): value is WorkoutPlanPreview {
    return isRecord(value)
        && Number.isInteger(value.workoutPlanId) && value.workoutPlanId > 0
        && typeof value.planName === "string" && value.planName.trim().length > 0
        && typeof value.status === "string" && WORKOUT_PLAN_STATUSES.includes(value.status as typeof WORKOUT_PLAN_STATUSES[number])
        && typeof value.recommendationSource === "string"
        && WORKOUT_PLAN_SOURCES.includes(value.recommendationSource as typeof WORKOUT_PLAN_SOURCES[number])
        && (value.activatedAt === undefined || value.activatedAt === null || typeof value.activatedAt === "string")
        && (value.splitModel === undefined || typeof value.splitModel === "string")
        && (value.explanation === undefined || value.explanation === null || typeof value.explanation === "string")
        && Array.isArray(value.workoutSchedule) && value.workoutSchedule.every(isWorkoutDay);
}

function isWorkoutPlanActivationResponse(value: unknown): value is WorkoutPlanActivationResponse {
    return isRecord(value)
        && Number.isInteger(value.workoutPlanId) && value.workoutPlanId > 0
        && value.previousStatus === "DRAFT"
        && value.status === "ACTIVE"
        && (value.archivedWorkoutPlanId === null || (Number.isInteger(value.archivedWorkoutPlanId) && value.archivedWorkoutPlanId > 0))
        && typeof value.activatedAt === "string";
}

function isWorkoutPlanArchiveResponse(value: unknown): value is WorkoutPlanArchiveResponse {
    return isRecord(value)
        && Number.isInteger(value.workoutPlanId) && value.workoutPlanId > 0
        && (value.previousStatus === "DRAFT" || value.previousStatus === "ACTIVE")
        && value.status === "ARCHIVED"
        && typeof value.archivedAt === "string";
}

function isWorkoutPlanExerciseUpdateResponse(value: unknown): value is WorkoutPlanExerciseUpdateResponse {
    return isRecord(value) && isWorkoutPlanExercise(value.exercise) && typeof value.updatedAt === "string";
}

function isSuccess<T>(value: unknown, check: (data: unknown) => data is T): value is { success: true; message: string; data: T } {
    return isRecord(value) && value.success === true && typeof value.message === "string" && check(value.data);
}

function isError(value: unknown): value is WorkoutPlanErrorResponse {
    return isRecord(value)
        && value.success === false
        && typeof value.errorCode === "string"
        && typeof value.message === "string"
        && (value.details === undefined || isRecord(value.details));
}

export class MemberWorkoutPlanApiError extends Error {
    constructor(public errorCode: string, message: string, public details: Record<string, unknown> = {}) {
        super(message);
        this.name = "MemberWorkoutPlanApiError";
    }
}

export async function executeWorkoutPlanRequest<T>(
    request: () => Promise<{ status: number; data: unknown }>,
    check: (data: unknown) => data is T,
    contractMessage: string,
) {
    let response: { status: number; data: unknown };
    try {
        response = await request();
    } catch (error) {
        if (!axios.isAxiosError(error) || !error.response) {
            throw new MemberWorkoutPlanApiError("NETWORK-001", "Không thể kết nối đến hệ thống");
        }
        response = { status: error.response.status, data: error.response.data };
    }

    if (isError(response.data)) {
        throw new MemberWorkoutPlanApiError(response.data.errorCode, response.data.message, response.data.details ?? {});
    }
    if (response.status < 200 || response.status >= 300 || !isSuccess(response.data, check)) {
        throw new MemberWorkoutPlanApiError("SYS-001", contractMessage);
    }
    return response.data.data;
}

export function getCurrentWorkoutPlan() {
    return executeWorkoutPlanRequest(
        () => httpClient.get("/member/workout-plans/current"),
        isCurrentWorkoutPlan,
        "Phản hồi giáo án hiện hành không đúng contract",
    );
}

export function activateWorkoutPlan(workoutPlanId: number) {
    return executeWorkoutPlanRequest(
        () => httpClient.patch(`/member/workout-plans/${workoutPlanId}/activate`),
        isWorkoutPlanActivationResponse,
        "Phản hồi kích hoạt giáo án không đúng contract",
    );
}

export function archiveWorkoutPlan(workoutPlanId: number) {
    return executeWorkoutPlanRequest(
        () => httpClient.patch(`/member/workout-plans/${workoutPlanId}/archive`),
        isWorkoutPlanArchiveResponse,
        "Phản hồi hủy giáo án không đúng contract",
    );
}

export function updateWorkoutPlanExercise(planId: number, detailId: number, payload: WorkoutPlanExerciseUpdateRequest) {
    return executeWorkoutPlanRequest(
        () => httpClient.patch(`/member/workout-plans/${planId}/exercises/${detailId}`, payload),
        isWorkoutPlanExerciseUpdateResponse,
        "Phản hồi cập nhật bài tập không đúng contract",
    );
}

export function workoutPlanErrorMessage(error: unknown) {
    if (!(error instanceof MemberWorkoutPlanApiError)) return "Không thể tải giáo án hiện hành";
    const messages: Record<string, string> = {
        "WRK-001": "Chưa có giáo án hiện hành",
        "ACC-004": "Tài khoản đang bị khóa",
        "ACC-005": "Phiên đăng nhập đã hết hạn",
        "ACC-006": "Tài khoản đã bị vô hiệu hóa",
        "AUTH-002": "Tài khoản không có quyền xem giáo án",
        "NETWORK-001": "Không thể kết nối đến hệ thống",
        "SYS-001": "Phản hồi hệ thống không đúng contract",
    };
    return messages[error.errorCode] ?? error.message.replace(/[.]+$/, "");
}

export function workoutPlanActivationErrorMessage(error: unknown) {
    if (!(error instanceof MemberWorkoutPlanApiError)) return "Không thể kích hoạt giáo án lúc này";
    const messages: Record<string, string> = {
        "SUB-001": "Bạn cần có gói tập ACTIVE còn hiệu lực để kích hoạt giáo án",
        "CON-001": "Giáo án vừa được cập nhật ở nơi khác, vui lòng tải lại dữ liệu",
        "VAL-001": "Chỉ giáo án DRAFT hợp lệ mới được kích hoạt",
        "WRK-001": "Không tìm thấy giáo án hoặc giáo án không thuộc tài khoản của bạn",
        "ACC-004": "Tài khoản đang bị khóa",
        "ACC-005": "Phiên đăng nhập đã hết hạn",
        "ACC-006": "Tài khoản đã bị vô hiệu hóa",
        "AUTH-002": "Tài khoản không có quyền kích hoạt giáo án",
        "NETWORK-001": "Không thể kết nối đến hệ thống",
        "SYS-001": "Phản hồi hệ thống không đúng contract",
    };
    return messages[error.errorCode] ?? error.message.replace(/[.]+$/, "");
}

export function workoutPlanArchiveErrorMessage(error: unknown) {
    if (!(error instanceof MemberWorkoutPlanApiError)) return "Không thể hủy giáo án lúc này";
    const messages: Record<string, string> = {
        "CON-001": "Giáo án vừa được cập nhật ở nơi khác, vui lòng tải lại",
        "VAL-001": "Giáo án không còn ở trạng thái có thể hủy",
        "WRK-001": "Không tìm thấy giáo án hoặc giáo án không thuộc tài khoản của bạn",
        "ACC-004": "Tài khoản đang bị khóa",
        "ACC-005": "Phiên đăng nhập đã hết hạn",
        "ACC-006": "Tài khoản đã bị vô hiệu hóa",
        "AUTH-002": "Tài khoản không có quyền hủy giáo án",
        "NETWORK-001": "Không thể kết nối đến hệ thống",
        "SYS-001": "Phản hồi hệ thống không đúng contract",
    };
    return messages[error.errorCode] ?? error.message.replace(/[.]+$/, "");
}

export function workoutPlanExerciseUpdateErrorMessage(error: unknown) {
    if (!(error instanceof MemberWorkoutPlanApiError)) return "Không thể cập nhật bài tập lúc này";
    const messages: Record<string, string> = {
        "CON-001": "Giáo án vừa được cập nhật ở nơi khác, vui lòng tải lại",
        "VAL-001": "Bài tập đã có lịch sử hoặc dữ liệu chưa hợp lệ",
        "WRK-001": "Không tìm thấy bài tập hoặc giáo án thuộc tài khoản của bạn",
        "EXR-001": "Bài tập không còn hoạt động",
        "SUB-001": "Bạn cần có gói tập ACTIVE còn hiệu lực",
        "ACC-004": "Tài khoản đang bị khóa",
        "ACC-005": "Phiên đăng nhập đã hết hạn",
        "ACC-006": "Tài khoản đã bị vô hiệu hóa",
    };
    return messages[error.errorCode] ?? error.message.replace(/[.]+$/, "");
}

export { isError as isWorkoutPlanError, isWorkoutPlanExercise, isWorkoutDay, isWorkoutPlanActivationResponse, isWorkoutPlanArchiveResponse, isWorkoutPlanExerciseUpdateResponse };
