import { afterEach, describe, expect, it, vi } from "vitest";
import { httpClient } from "../../../../lib/httpClient";
import { fallbackWorkoutPlan } from "../fixtures/fallbackWorkoutPlan";
import { currentWorkoutPlan } from "../test/workoutPlanTestData";
import { activateWorkoutPlan, archiveWorkoutPlan, getCurrentWorkoutPlan, isCurrentWorkoutPlan, isWorkoutPlanPreview, MemberWorkoutPlanApiError } from "./memberWorkoutPlanApi";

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

    it("chấp nhận thiết bị của fallback preview và từ chối mã thiết bị lạ", () => {
        expect(isWorkoutPlanPreview(fallbackWorkoutPlan)).toBe(true);
        expect(isWorkoutPlanPreview({
            ...fallbackWorkoutPlan,
            workoutSchedule: [{ ...fallbackWorkoutPlan.workoutSchedule[0], exercises: [{ ...fallbackWorkoutPlan.workoutSchedule[0].exercises[0], equipmentRequired: ["UNKNOWN"] }] }],
        })).toBe(false);
    });

    it("gọi PATCH activation đúng plan ID và không gửi memberId", async () => {
        const patch = vi.spyOn(httpClient, "patch").mockResolvedValue({ status: 200, data: { success: true, message: "Kích hoạt giáo án thành công", data: { workoutPlanId: 302, previousStatus: "DRAFT", status: "ACTIVE", archivedWorkoutPlanId: 301, activatedAt: "2026-08-16T08:00:00Z" } } });
        await expect(activateWorkoutPlan(302)).resolves.toMatchObject({ workoutPlanId: 302, status: "ACTIVE" });
        expect(patch).toHaveBeenCalledWith("/member/workout-plans/302/activate");
    });

    it("giữ SUB-001, CON-001 và VAL-001 cho giao diện activation", async () => {
        for (const errorCode of ["SUB-001", "CON-001", "VAL-001"]) {
            vi.spyOn(httpClient, "patch").mockRejectedValueOnce({ isAxiosError: true, response: { status: 400, data: { success: false, errorCode, message: "Lỗi activation" } } });
            await expect(activateWorkoutPlan(302)).rejects.toMatchObject({ errorCode });
        }
    });

    it("gọi PATCH archive đúng owner context và parse ARCHIVED", async () => {
        const patch = vi.spyOn(httpClient, "patch").mockResolvedValue({ status: 200, data: { success: true, message: "Đã hủy", data: { workoutPlanId: 302, previousStatus: "ACTIVE", status: "ARCHIVED", archivedAt: "2026-08-31T10:00:00Z" } } });
        await expect(archiveWorkoutPlan(302)).resolves.toMatchObject({ workoutPlanId: 302, status: "ARCHIVED" });
        expect(patch).toHaveBeenCalledWith("/member/workout-plans/302/archive");
    });
});
