import { afterEach, describe, expect, it, vi } from "vitest";
import { httpClient } from "../../../../lib/httpClient";
import { currentWorkoutPlan } from "../test/workoutPlanTestData";
import { getCurrentWorkoutPlan, isCurrentWorkoutPlan, MemberWorkoutPlanApiError } from "./memberWorkoutPlanApi";

afterEach(() => vi.restoreAllMocks());

describe("memberWorkoutPlanApi", () => {
    it("gọi đúng endpoint và parse giáo án hiện hành", async () => {
        const get = vi.spyOn(httpClient, "get").mockResolvedValue({ status: 200, data: { success: true, message: "Lấy giáo án thành công", data: currentWorkoutPlan } });
        await expect(getCurrentWorkoutPlan()).resolves.toEqual(currentWorkoutPlan);
        expect(get).toHaveBeenCalledWith("/member/workout-plans/current");
    });

    it("giữ nguyên WRK-001 để giao diện xử lý trạng thái chưa có giáo án", async () => {
        vi.spyOn(httpClient, "get").mockRejectedValue({ isAxiosError: true, response: { status: 404, data: { success: false, errorCode: "WRK-001", message: "Không tìm thấy giáo án ACTIVE", details: { requiredPlanStatus: "ACTIVE" } } } });
        await expect(getCurrentWorkoutPlan()).rejects.toMatchObject({ name: "MemberWorkoutPlanApiError", errorCode: "WRK-001" });
    });

    it("phân biệt lỗi mạng và response sai contract", async () => {
        vi.spyOn(httpClient, "get").mockRejectedValueOnce(new Error("offline"));
        await expect(getCurrentWorkoutPlan()).rejects.toMatchObject({ errorCode: "NETWORK-001" });
        vi.spyOn(httpClient, "get").mockResolvedValueOnce({ status: 200, data: { success: true, message: "ok", data: { ...currentWorkoutPlan, status: "DRAFT" } } });
        await expect(getCurrentWorkoutPlan()).rejects.toEqual(expect.objectContaining<MemberWorkoutPlanApiError>({ errorCode: "SYS-001" }));
    });

    it("từ chối bài tập thiếu dữ liệu định lượng", () => {
        const invalid = { ...currentWorkoutPlan, workoutSchedule: [{ ...currentWorkoutPlan.workoutSchedule[0], exercises: [{ exerciseId: 12, exerciseName: "Press" }] }] };
        expect(isCurrentWorkoutPlan(invalid)).toBe(false);
    });
});
