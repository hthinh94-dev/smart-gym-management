import axios from "axios";
import { httpClient } from "../../../lib/httpClient";
import { BODY_REGIONS, CONTRAINDICATION_TAGS, DIFFICULTY_LEVELS, EQUIPMENT, MOVEMENT_PATTERNS, MUSCLE_GROUPS, type Exercise, type ExerciseFilters, type ExercisePage } from "../types/exercise.types";

function isRecord(value: unknown): value is Record<string, unknown> { return value !== null && typeof value === "object"; }
function isEnum<T extends string>(values: readonly T[], value: unknown): value is T { return typeof value === "string" && values.includes(value as T); }
function isEnumArray<T extends string>(values: readonly T[], value: unknown): value is T[] { return Array.isArray(value) && value.every((item) => isEnum(values, item)); }
function isStringArray(value: unknown): value is string[] { return Array.isArray(value) && value.every((item) => typeof item === "string"); }

export function isExercise(value: unknown): value is Exercise {
    return isRecord(value) && Number.isInteger(value.id) && typeof value.name === "string"
        && isEnum(MUSCLE_GROUPS, value.primaryMuscleGroup) && isEnumArray(MUSCLE_GROUPS, value.secondaryMuscleGroups)
        && isEnum(MOVEMENT_PATTERNS, value.movementPattern) && isEnumArray(BODY_REGIONS, value.targetBodyRegions)
        && isEnumArray(EQUIPMENT, value.equipmentRequired) && isEnum(DIFFICULTY_LEVELS, value.difficultyLevel)
        && isStringArray(value.contraindicationTags) && value.contraindicationTags.every((tag) => isEnum(CONTRAINDICATION_TAGS, tag))
        && typeof value.instructionText === "string" && (value.isActive === undefined || typeof value.isActive === "boolean")
        && typeof value.createdAt === "string" && typeof value.updatedAt === "string";
}

export function isExercisePage(value: unknown): value is ExercisePage {
    return isRecord(value) && Array.isArray(value.content) && value.content.every(isExercise)
        && Number.isInteger(value.totalElements) && Number(value.totalElements) >= 0
        && Number.isInteger(value.totalPages) && Number(value.totalPages) >= 0
        && Number.isInteger(value.currentPage) && Number(value.currentPage) >= 0
        && Number.isInteger(value.pageSize) && Number(value.pageSize) > 0;
}

function isSuccess<T>(value: unknown, check: (data: unknown) => data is T): value is { success: true; message: string; data: T } {
    return isRecord(value) && value.success === true && typeof value.message === "string" && check(value.data);
}
function isError(value: unknown): value is { success: false; errorCode: string; message: string; details?: Record<string, unknown> } {
    return isRecord(value) && value.success === false && typeof value.errorCode === "string" && typeof value.message === "string" && (value.details === undefined || isRecord(value.details));
}

export class ExerciseApiError extends Error {
    constructor(public errorCode: string, message: string, public details: Record<string, unknown> = {}) { super(message); this.name = "ExerciseApiError"; }
}

export async function executeExerciseRequest<T>(request: () => Promise<{ status: number; data: unknown }>, check: (data: unknown) => data is T) {
    let response: { status: number; data: unknown };
    try { response = await request(); }
    catch (error) {
        if (!axios.isAxiosError(error) || !error.response) throw new ExerciseApiError("NETWORK-001", "Không thể kết nối đến hệ thống");
        response = { status: error.response.status, data: error.response.data };
    }
    if (isError(response.data)) throw new ExerciseApiError(response.data.errorCode, response.data.message, response.data.details ?? {});
    if (response.status < 200 || response.status >= 300 || !isSuccess(response.data, check)) throw new ExerciseApiError("SYS-001", "Phản hồi bài tập không đúng contract");
    return response.data;
}

export function getExercises(filters: ExerciseFilters) {
    const params: Record<string, string | number> = { page: filters.page, size: filters.size };
    if (filters.search.trim()) params.search = filters.search.trim();
    if (filters.muscleGroup) params.muscleGroup = filters.muscleGroup;
    if (filters.equipment) params.equipment = filters.equipment;
    if (filters.difficulty) params.difficulty = filters.difficulty;
    return executeExerciseRequest(() => httpClient.get("/exercises", { params }), isExercisePage).then((response) => response.data);
}

export function getExercise(id: number) {
    return executeExerciseRequest(() => httpClient.get(`/exercises/${id}`), isExercise).then((response) => response.data);
}

export function exerciseErrorMessage(error: unknown) {
    if (!(error instanceof ExerciseApiError)) return "Không thể tải dữ liệu bài tập";
    const messages: Record<string, string> = { "EXR-001": "Không tìm thấy bài tập", "EXR-002": "Tên bài tập đã tồn tại", "VAL-001": "Dữ liệu bài tập không hợp lệ", "ACC-004": "Tài khoản đang bị khóa", "ACC-005": "Phiên đăng nhập đã hết hạn", "ACC-006": "Tài khoản đã bị vô hiệu hóa", "AUTH-002": "Tài khoản không có quyền thực hiện thao tác", "NETWORK-001": "Không thể kết nối đến hệ thống", "SYS-001": "Phản hồi hệ thống không đúng contract" };
    return messages[error.errorCode] ?? error.message.replace(/[.]+$/, "");
}
