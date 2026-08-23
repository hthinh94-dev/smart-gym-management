import { afterEach, describe, expect, it, vi } from "vitest";
import { httpClient } from "../../../../lib/httpClient";
import { getAdminStatistics } from "./adminStatisticsApi";
afterEach(() => vi.restoreAllMocks());
const data = { totalMembers: 25, activeSubscriptions: 12, totalExercises: 40, totalConfirmedSubscriptionValue: 12500000, generatedAt: "2026-08-23T01:00:00Z" };
describe("adminStatisticsApi", () => {
    it("gọi đúng summary endpoint và parse số liệu", async () => { const get = vi.spyOn(httpClient, "get").mockResolvedValue({ status: 200, data: { success: true, message: "ok", data } }); await expect(getAdminStatistics()).resolves.toEqual(data); expect(get).toHaveBeenCalledWith("/admin/statistics/summary"); });
    it("map lỗi quyền và lỗi mạng", async () => { vi.spyOn(httpClient, "get").mockRejectedValueOnce({ isAxiosError: true, response: { status: 403, data: { success: false, errorCode: "AUTH-002", message: "forbidden" } } }); await expect(getAdminStatistics()).rejects.toMatchObject({ errorCode: "AUTH-002" }); vi.spyOn(httpClient, "get").mockRejectedValueOnce(new Error("offline")); await expect(getAdminStatistics()).rejects.toMatchObject({ errorCode: "NETWORK-001" }); });
});
