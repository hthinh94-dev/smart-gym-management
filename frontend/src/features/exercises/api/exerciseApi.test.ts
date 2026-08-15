import { afterEach, describe, expect, it, vi } from "vitest";
import { httpClient } from "../../../lib/httpClient";
import { getExercise, getExercises } from "./exerciseApi";

export const exercise = { id: 1, name: "Dumbbell Bench Press", primaryMuscleGroup: "CHEST" as const, secondaryMuscleGroups: ["ARMS" as const], movementPattern: "PUSH" as const, targetBodyRegions: ["UPPER_BODY" as const], equipmentRequired: ["DUMBBELL" as const, "BENCH" as const], difficultyLevel: "BEGINNER" as const, contraindicationTags: ["WRIST_FLEXION_LIMITED" as const], instructionText: "Giữ lưng ổn định và đẩy tạ có kiểm soát", createdAt: "2026-08-13T08:00:00Z", updatedAt: "2026-08-13T08:00:00Z" };
export function page(items = [exercise]) { return { content: items, totalElements: items.length, totalPages: items.length ? 1 : 0, currentPage: 0, pageSize: 10 }; }
afterEach(() => vi.restoreAllMocks());
describe("exerciseApi", () => {
    it("gửi đúng query search, filter và pagination", async () => { const get = vi.spyOn(httpClient, "get").mockResolvedValue({ status: 200, data: { success: true, message: "ok", data: page() } }); await getExercises({ page: 2, size: 10, search: " press ", muscleGroup: "CHEST", equipment: "DUMBBELL", difficulty: "BEGINNER" }); expect(get).toHaveBeenCalledWith("/exercises", { params: { page: 2, size: 10, search: "press", muscleGroup: "CHEST", equipment: "DUMBBELL", difficulty: "BEGINNER" } }); });
    it("gọi detail và từ chối response sai contract", async () => { vi.spyOn(httpClient, "get").mockResolvedValueOnce({ status: 200, data: { success: true, message: "ok", data: exercise } }).mockResolvedValueOnce({ status: 200, data: { success: true, message: "ok", data: { id: 1 } } }); await expect(getExercise(1)).resolves.toEqual(exercise); expect(httpClient.get).toHaveBeenNthCalledWith(1, "/exercises/1"); await expect(getExercise(1)).rejects.toMatchObject({ errorCode: "SYS-001" }); });
});
