import { afterEach, describe, expect, it, vi } from "vitest";
import { httpClient } from "../../../../lib/httpClient";
import { getAdminExpiringSubscriptions } from "./expiringSubscriptionsApi";

afterEach(() => vi.restoreAllMocks());

describe("expiringSubscriptionsApi", () => {
    it("gọi endpoint Admin với chu kỳ 30 ngày và sắp xếp tăng dần", async () => {
        const later = { subscriptionId: 2, memberId: 2, memberFullName: "Hội viên B", memberEmail: "b@example.com", packageName: "Gói 90 ngày", startDate: "2026-06-01", endDate: "2026-08-30", daysRemaining: 21, expiryLevel: "EARLY_WARNING" };
        const urgent = { ...later, subscriptionId: 1, memberId: 1, memberFullName: "Hội viên A", memberEmail: "a@example.com", daysRemaining: 1, expiryLevel: "URGENT" };
        vi.spyOn(httpClient, "get").mockResolvedValue({ status: 200, data: { success: true, message: "ok", data: [later, urgent] } });

        await expect(getAdminExpiringSubscriptions()).resolves.toEqual([urgent, later]);
        expect(httpClient.get).toHaveBeenCalledWith("/admin/subscriptions/expiring", { params: { withinDays: 30 } });
    });

    it("từ chối response có ngày còn lại ngoài contract", async () => {
        vi.spyOn(httpClient, "get").mockResolvedValue({ status: 200, data: { success: true, message: "ok", data: [{ subscriptionId: 1, daysRemaining: 0 }] } });
        await expect(getAdminExpiringSubscriptions()).rejects.toMatchObject({ errorCode: "SYS-001" });
    });
});
