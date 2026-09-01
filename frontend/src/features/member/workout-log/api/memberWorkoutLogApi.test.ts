import { afterEach, describe, expect, it, vi } from "vitest";
import { httpClient } from "../../../../lib/httpClient";
import { getWorkoutLogExerciseHistory, getWorkoutLogHistory, isPage, upsertWorkoutLog } from "./memberWorkoutLogApi";

afterEach(() => vi.restoreAllMocks());

const log = { logId: 8801, memberId: 101, exerciseId: 12, exerciseName: "Dumbbell Bench Press", workoutPlanDetailId: 1055, logDate: "2026-08-20", actualSets: 4, actualReps: 10, weightUsedKg: 22.5, actualRpe: 8, notes: "Ổn định" };

describe("memberWorkoutLogApi", () => {
    it("gửi payload ghi nhật ký và nhận diện bản ghi mới", async () => {
        const post = vi.spyOn(httpClient, "post").mockResolvedValue({ status: 201, data: { success: true, message: "Ghi nhật ký thành công", data: log } });
        await expect(upsertWorkoutLog({ exerciseId: 12, workoutPlanDetailId: 1055, logDate: "2026-08-20", actualSets: 4, actualReps: 10, weightUsedKg: 22.5, actualRpe: 8 })).resolves.toMatchObject({ status: 201, data: log });
        expect(post).toHaveBeenCalledWith("/member/workout-logs", expect.objectContaining({ exerciseId: 12, workoutPlanDetailId: 1055 }));
    });

    it("giữ status 200 cho update-in-place và truyền bộ lọc lịch sử", async () => {
        const get = vi.spyOn(httpClient, "get").mockResolvedValue({ status: 200, data: { success: true, message: "ok", data: { content: [log], totalElements: 1, totalPages: 1, currentPage: 0, pageSize: 10 } } });
        await expect(getWorkoutLogHistory({ page: 0, size: 10, startDate: "2026-08-01", endDate: "2026-08-20" })).resolves.toMatchObject({ data: { content: [log] } });
        expect(get).toHaveBeenCalledWith("/member/workout-logs", { params: { page: 0, size: 10, startDate: "2026-08-01", endDate: "2026-08-20" } });
    });

    it("truyền exerciseId cùng bộ lọc ngày", async () => {
        const get = vi.spyOn(httpClient, "get").mockResolvedValue({ status: 200, data: { success: true, message: "ok", data: { content: [], totalElements: 0, totalPages: 0, currentPage: 0, pageSize: 10 } } });
        await getWorkoutLogHistory({ page: 0, size: 10, startDate: "", endDate: "", exerciseId: 12 });
        expect(get).toHaveBeenCalledWith("/member/workout-logs", { params: { page: 0, size: 10, exerciseId: 12 } });
    });

    it("phân biệt SUB-001 và lỗi mạng", async () => {
        vi.spyOn(httpClient, "post").mockRejectedValueOnce({ isAxiosError: true, response: { status: 403, data: { success: false, errorCode: "SUB-001", message: "Thiếu subscription" } } });
        await expect(upsertWorkoutLog({ exerciseId: 12, workoutPlanDetailId: 1055, logDate: "2026-08-20", actualSets: 4, actualReps: 10, weightUsedKg: 0, actualRpe: 8 })).rejects.toMatchObject({ errorCode: "SUB-001" });
        vi.spyOn(httpClient, "get").mockRejectedValueOnce(new Error("offline"));
        await expect(getWorkoutLogExerciseHistory(12)).rejects.toMatchObject({ errorCode: "NETWORK-001" });
    });

    it("giữ đúng lỗi EXR-001 khi exercise không tồn tại", async () => {
        vi.spyOn(httpClient, "get").mockRejectedValueOnce({
            isAxiosError: true,
            response: { status: 404, data: { success: false, errorCode: "EXR-001", message: "Không tìm thấy bài tập." } },
        });

        await expect(getWorkoutLogExerciseHistory(999)).rejects.toMatchObject({ errorCode: "EXR-001" });
    });

    it("từ chối page không đúng contract", () => {
        expect(isPage({ content: [], totalElements: 0, totalPages: 0, currentPage: 0, pageSize: 10 })).toBe(true);
        expect(isPage({ content: [{ ...log, actualRpe: "8" }], totalElements: 1, totalPages: 1, currentPage: 0, pageSize: 10 })).toBe(false);
    });
});
