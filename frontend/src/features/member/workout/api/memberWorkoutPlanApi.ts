import axios from "axios";
import { httpClient } from "../../../../lib/httpClient";
import { WORKOUT_PLAN_SOURCES, type CurrentWorkoutPlan, type WorkoutDay, type WorkoutPlanErrorResponse, type WorkoutPlanExercise } from "../types/workoutPlan.types";

function isRecord(value: unknown): value is Record<string, unknown> {
    return value !== null && typeof value === "object";
}

function isWorkoutPlanExercise(value: unknown): value is WorkoutPlanExercise {
    return isRecord(value)
        && Number.isInteger(value.exerciseId) && value.exerciseId > 0
        && typeof value.exerciseName === "string" && value.exerciseName.trim().length > 0
        && Number.isInteger(value.exerciseOrder) && value.exerciseOrder > 0
        && Number.isInteger(value.plannedSets) && value.plannedSets >= 1 && value.plannedSets <= 5
        && Number.isInteger(value.plannedReps) && value.plannedReps >= 1 && value.plannedReps <= 30
        && typeof value.plannedRpe === "number" && value.plannedRpe >= 6 && value.plannedRpe <= 9
        && Number.isInteger(value.restSeconds) && value.restSeconds >= 30 && value.restSeconds <= 300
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
        && Array.isArray(value.workoutSchedule) && value.workoutSchedule.every(isWorkoutDay);
}

function isSuccess(value: unknown): value is { success: true; message: string; data: CurrentWorkoutPlan } {
    return isRecord(value) && value.success === true && typeof value.message === "string" && isCurrentWorkoutPlan(value.data);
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
    if (response.status < 200 || response.status >= 300 || !isSuccess(response.data) || !check(response.data.data)) {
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

export { isError as isWorkoutPlanError, isWorkoutPlanExercise, isWorkoutDay };
