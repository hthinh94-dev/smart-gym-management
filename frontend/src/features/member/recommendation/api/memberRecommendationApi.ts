import axios from "axios";
import { httpClient } from "../../../../lib/httpClient";
import {
    RECOMMENDATION_SOURCES,
    RECOMMENDATION_WARNING_CODES,
    type MemberRecommendation,
    type NutritionMealSuggestion,
    type RecommendationApiErrorResponse,
    type RecommendationApiSuccess,
    type RecommendationExercise,
    type RecommendationWorkoutDay,
} from "../types/recommendation.types";

export const RECOMMENDATION_QUERY_KEY = ["member-recommendation", "latest"] as const;
export const RECOMMENDATION_GENERATE_TIMEOUT_MS = 30_000;

function isRecord(value: unknown): value is Record<string, unknown> {
    return value !== null && typeof value === "object";
}

function isFiniteNumber(value: unknown): value is number {
    return typeof value === "number" && Number.isFinite(value);
}

function isPositiveInteger(value: unknown): value is number {
    return typeof value === "number" && Number.isInteger(value) && value > 0;
}

function isCalculatedTargets(value: unknown): value is MemberRecommendation["calculatedTargets"] {
    return isRecord(value)
        && isFiniteNumber(value.bmi)
        && isFiniteNumber(value.bmr)
        && isFiniteNumber(value.tdee)
        && isFiniteNumber(value.dailyCaloriesKcal)
        && isFiniteNumber(value.proteinGrams)
        && isFiniteNumber(value.fatGrams)
        && isFiniteNumber(value.carbGrams);
}

function isRecommendationExercise(value: unknown): value is RecommendationExercise {
    return isRecord(value)
        && isPositiveInteger(value.exerciseId)
        && typeof value.exerciseName === "string" && value.exerciseName.trim().length > 0
        && isPositiveInteger(value.plannedSets) && value.plannedSets <= 5
        && isPositiveInteger(value.plannedReps) && value.plannedReps <= 30
        && isFiniteNumber(value.plannedRpe) && value.plannedRpe >= 6 && value.plannedRpe <= 9
        && isPositiveInteger(value.restSeconds) && value.restSeconds >= 30 && value.restSeconds <= 300
        && (value.notes === undefined || value.notes === null || typeof value.notes === "string");
}

function isWorkoutDay(value: unknown): value is RecommendationWorkoutDay {
    return isRecord(value)
        && isPositiveInteger(value.dayNumber)
        && typeof value.dayName === "string" && value.dayName.trim().length > 0
        && Number.isInteger(value.recoveryDaysBeforeNext) && value.recoveryDaysBeforeNext >= 1 && value.recoveryDaysBeforeNext <= 3
        && Array.isArray(value.exercises) && value.exercises.length > 0
        && value.exercises.every(isRecommendationExercise);
}

export function isMeal(value: unknown): value is NutritionMealSuggestion {
    return isRecord(value)
        && typeof value.mealName === "string" && value.mealName.trim().length > 0
        && typeof value.timeSuggest === "string" && value.timeSuggest.trim().length > 0
        && Array.isArray(value.foods) && value.foods.length > 0
        && value.foods.every((food) => typeof food === "string" && food.trim().length > 0)
        && typeof value.description === "string" && value.description.trim().length > 0;
}

export function isMemberRecommendation(value: unknown): value is MemberRecommendation {
    if (!isRecord(value)
        || !isPositiveInteger(value.recommendationId)
        || !isPositiveInteger(value.workoutPlanId)
        || typeof value.workoutPlanStatus !== "string"
        || !["DRAFT", "ACTIVE", "ARCHIVED"].includes(value.workoutPlanStatus)
        || typeof value.recommendationSource !== "string"
        || !RECOMMENDATION_SOURCES.includes(value.recommendationSource as typeof RECOMMENDATION_SOURCES[number])
        || typeof value.generatedAt !== "string"
        || !isCalculatedTargets(value.calculatedTargets)
        || !isRecord(value.aiSuggestion)) {
        return false;
    }

    const suggestion = value.aiSuggestion;
    const warningIsValid = value.recommendationSource === "AI_GENERATED"
        ? value.warningCode === undefined || value.warningCode === null
        : typeof value.warningCode === "string"
            && RECOMMENDATION_WARNING_CODES.includes(value.warningCode as typeof RECOMMENDATION_WARNING_CODES[number]);

    return warningIsValid
        && typeof suggestion.splitModel === "string" && suggestion.splitModel.trim().length > 0
        && typeof suggestion.explanation === "string" && suggestion.explanation.trim().length > 0
        && Array.isArray(suggestion.workoutSchedule) && suggestion.workoutSchedule.length > 0
        && suggestion.workoutSchedule.every((day, dayIndex) => isWorkoutDay(day)
            && day.dayNumber === dayIndex + 1
            && new Set(day.exercises.map((exercise) => exercise.exerciseId)).size === day.exercises.length)
        && isRecord(suggestion.nutritionPlan)
        && Array.isArray(suggestion.nutritionPlan.mealStructure)
        && suggestion.nutritionPlan.mealStructure.length > 0
        && suggestion.nutritionPlan.mealStructure.every(isMeal);
}

function isSuccess(value: unknown): value is RecommendationApiSuccess {
    return isRecord(value)
        && value.success === true
        && typeof value.message === "string"
        && isMemberRecommendation(value.data);
}

function isError(value: unknown): value is RecommendationApiErrorResponse {
    return isRecord(value)
        && value.success === false
        && typeof value.errorCode === "string"
        && typeof value.message === "string"
        && (value.details === undefined || isRecord(value.details));
}

export class MemberRecommendationApiError extends Error {
    constructor(
        public errorCode: string,
        message: string,
        public details: Record<string, unknown> = {},
        public status?: number,
    ) {
        super(message);
        this.name = "MemberRecommendationApiError";
    }
}

async function executeRecommendationRequest(
    request: () => Promise<{ status: number; data: unknown }>,
    requireDraft = false,
) {
    let response: { status: number; data: unknown };
    try {
        response = await request();
    } catch (error) {
        if (!axios.isAxiosError(error) || !error.response) {
            throw new MemberRecommendationApiError("NETWORK-001", "Không thể kết nối đến hệ thống");
        }
        response = { status: error.response.status, data: error.response.data };
    }

    if (isError(response.data)) {
        throw new MemberRecommendationApiError(
            response.data.errorCode,
            response.data.message,
            response.data.details ?? {},
            response.status,
        );
    }
    if (response.status < 200 || response.status >= 300 || !isSuccess(response.data)
        || (requireDraft && response.data.data.workoutPlanStatus !== "DRAFT")) {
        throw new MemberRecommendationApiError(
            "SYS-001",
            "Phản hồi đề xuất không đúng contract",
            {},
            response.status,
        );
    }
    return response.data.data;
}

export function generateMemberRecommendation() {
    return executeRecommendationRequest(() => httpClient.post(
        "/member/recommendations",
        {},
        { timeout: RECOMMENDATION_GENERATE_TIMEOUT_MS },
    ), true);
}

export function getLatestMemberRecommendation() {
    return executeRecommendationRequest(() => httpClient.get("/member/recommendations/latest"));
}

export function isMissingRecommendation(error: unknown) {
    return error instanceof MemberRecommendationApiError && error.status === 404;
}

export function recommendationErrorMessage(error: unknown) {
    if (!(error instanceof MemberRecommendationApiError)) return "Không thể xử lý đề xuất lúc này";
    const messages: Record<string, string> = {
        "AI-001": "Không thể tạo lộ trình an toàn tại thời điểm hiện tại, vui lòng thử lại sau",
        "SUB-001": "Bạn cần có gói tập ACTIVE còn hiệu lực để tạo đề xuất",
        "VAL-001": "Hồ sơ thể trạng và dinh dưỡng chưa đầy đủ để tạo đề xuất",
        "ACC-004": "Tài khoản đang bị khóa",
        "ACC-005": "Phiên đăng nhập đã hết hạn",
        "ACC-006": "Tài khoản đã bị vô hiệu hóa",
        "AUTH-002": "Tài khoản không có quyền sử dụng chức năng này",
        "NETWORK-001": "Không thể kết nối đến hệ thống",
        "SYS-001": "Phản hồi hệ thống không đúng contract",
    };
    return messages[error.errorCode] ?? error.message.replace(/[.]+$/, "");
}
