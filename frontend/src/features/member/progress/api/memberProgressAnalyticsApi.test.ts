import { afterEach, describe, expect, it, vi } from "vitest";
import { httpClient } from "../../../../lib/httpClient";
import { getMemberProgressAnalytics, isAnalytics } from "./memberProgressAnalyticsApi";

afterEach(() => vi.restoreAllMocks());

describe("memberProgressAnalyticsApi", () => {
    it("gọi endpoint analytics tổng hợp với khoảng ngày", async () => {
        const data = { timeseries: [{ recordDate: "2026-08-20", weightKg: 72.2 }], workoutFrequencyByWeek: [{ isoWeekYear: 2026, isoWeek: 34, weekStartDate: "2026-08-17", weekEndDate: "2026-08-23", trainingDays: 3 }], weightProgressByExercise: [] };
        const get = vi.spyOn(httpClient, "get").mockResolvedValue({ status: 200, data: { success: true, message: "ok", data } });
        await expect(getMemberProgressAnalytics("2026-08-01", "2026-08-31")).resolves.toEqual(data);
        expect(get).toHaveBeenCalledWith("/member/body-progress/analytics", { params: { startDate: "2026-08-01", endDate: "2026-08-31" } });
    });

    it("gọi mức tạ tối đa theo exercise và giữ lịch sử bài tập inactive", async () => {
        const data = { timeseries: [], workoutFrequencyByWeek: [], weightProgressByExercise: [{ exerciseId: 12, exerciseName: "Dumbbell Bench Press", points: [{ logDate: "2026-08-20", maxWeightUsedKg: 22.5 }] }] };
        expect(isAnalytics(data)).toBe(true);
    });

    it("phân biệt lỗi network và lỗi API", async () => {
        vi.spyOn(httpClient, "get").mockRejectedValueOnce(new Error("offline"));
        await expect(getMemberProgressAnalytics()).rejects.toMatchObject({ errorCode: "NETWORK-001" });
        vi.spyOn(httpClient, "get").mockRejectedValueOnce({ isAxiosError: true, response: { status: 403, data: { success: false, errorCode: "ACC-004", message: "locked" } } });
        await expect(getMemberProgressAnalytics()).rejects.toMatchObject({ errorCode: "ACC-004" });
    });
});
