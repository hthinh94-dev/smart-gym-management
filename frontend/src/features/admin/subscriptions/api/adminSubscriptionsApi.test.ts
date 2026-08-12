import { afterEach, describe, expect, it, vi } from "vitest";
import { httpClient } from "../../../../lib/httpClient";
import {
    approveSubscription,
    cancelSubscription,
    getAdminSubscriptions,
} from "./adminSubscriptionsApi";

afterEach(() => vi.restoreAllMocks());

describe("adminSubscriptionsApi", () => {
    it("gửi bộ lọc danh sách và parse PageResponse", async () => {
        const data = { content: [], totalElements: 0, totalPages: 0, currentPage: 0, pageSize: 20 };
        vi.spyOn(httpClient, "get").mockResolvedValue({ status: 200, data: { success: true, message: "ok", data } });

        await expect(getAdminSubscriptions({ status: "PENDING", requestType: "RENEWAL", page: 0, size: 20 })).resolves.toEqual(data);
        expect(httpClient.get).toHaveBeenCalledWith("/admin/subscriptions", {
            params: { status: "PENDING", requestType: "RENEWAL", page: 0, size: 20 },
        });
    });

    it("giữ nguyên errorCode nghiệp vụ từ backend", async () => {
        vi.spyOn(httpClient, "get").mockRejectedValue({
            isAxiosError: true,
            response: { status: 400, data: { success: false, errorCode: "VAL-001", message: "invalid", details: {} } },
        });

        await expect(getAdminSubscriptions({ page: 0, size: 20 })).rejects.toMatchObject({ errorCode: "VAL-001" });
    });

    it("phân biệt lỗi mạng với lỗi contract", async () => {
        vi.spyOn(httpClient, "get").mockRejectedValueOnce(new Error("offline"));
        await expect(getAdminSubscriptions({ page: 0, size: 20 })).rejects.toMatchObject({ errorCode: "NETWORK-001" });

        vi.spyOn(httpClient, "get").mockResolvedValueOnce({ status: 200, data: { success: true, message: "ok", data: {} } });
        await expect(getAdminSubscriptions({ page: 0, size: 20 })).rejects.toMatchObject({ errorCode: "SYS-001" });
    });

    it("không chấp nhận approval response thiếu contract", async () => {
        vi.spyOn(httpClient, "post").mockResolvedValue({ status: 200, data: { success: true, message: "ok", data: { subscriptionId: 1 } } });

        await expect(approveSubscription(1, "NEW_SUBSCRIPTION")).rejects.toMatchObject({ errorCode: "SYS-001" });
    });

    it("hủy subscription luôn gửi loại NEW_SUBSCRIPTION", async () => {
        vi.spyOn(httpClient, "post").mockResolvedValue({
            status: 200,
            data: { success: true, message: "ok", data: { subscriptionId: 1, status: "CANCELLED", cancelledBy: "admin@smartgym.com", cancelledAt: "2026-08-09T08:00:00Z" } },
        });

        await cancelSubscription(1);
        expect(httpClient.post).toHaveBeenCalledWith("/admin/subscriptions/1/cancel", { requestType: "NEW_SUBSCRIPTION" });
    });
});
