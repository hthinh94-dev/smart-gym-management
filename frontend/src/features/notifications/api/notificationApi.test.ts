import { afterEach, describe, expect, it, vi } from "vitest";
import { httpClient } from "../../../lib/httpClient";
import { getNotifications, getUnreadNotificationCount, markAllNotificationsRead, markNotificationRead } from "./notificationApi";

afterEach(() => vi.restoreAllMocks());
const item = { id: 1, type: "SUBSCRIPTION", title: "Gói tập đã duyệt", message: "Gói tập của bạn đã được duyệt", targetUrl: "/member/subscription", isRead: false, readAt: null, createdAt: "2026-08-23T01:00:00Z" };
describe("notificationApi", () => {
    it("gọi list, unread count và mark endpoints đúng contract", async () => {
        const get = vi.spyOn(httpClient, "get").mockImplementation((url) => Promise.resolve(url === "/notifications/unread-count" ? { status: 200, data: { success: true, message: "ok", data: { unreadCount: 2 } } } : { status: 200, data: { success: true, message: "ok", data: { content: [item], totalElements: 1, totalPages: 1, currentPage: 0, pageSize: 5 } } }));
        const patch = vi.spyOn(httpClient, "patch").mockImplementation((url) => Promise.resolve(url.endsWith("read-all") ? { status: 200, data: { success: true, message: "ok", data: { updatedCount: 2 } } } : { status: 200, data: { success: true, message: "ok", data: item } }));
        await expect(getNotifications({ page: 0, size: 5, unreadOnly: false })).resolves.toMatchObject({ content: [item] });
        await expect(getUnreadNotificationCount()).resolves.toEqual({ unreadCount: 2 });
        await expect(markNotificationRead(1)).resolves.toEqual(item);
        await expect(markAllNotificationsRead()).resolves.toEqual({ updatedCount: 2 });
        expect(get).toHaveBeenCalledWith("/notifications", { params: { page: 0, size: 5, unreadOnly: false } });
        expect(patch).toHaveBeenCalledWith("/notifications/1/read");
        expect(patch).toHaveBeenCalledWith("/notifications/read-all");
    });
    it("phân biệt lỗi API và lỗi mạng", async () => {
        vi.spyOn(httpClient, "get").mockRejectedValueOnce({ isAxiosError: true, response: { status: 403, data: { success: false, errorCode: "ACC-004", message: "locked" } } });
        await expect(getUnreadNotificationCount()).rejects.toMatchObject({ errorCode: "ACC-004" });
        vi.spyOn(httpClient, "get").mockRejectedValueOnce(new Error("offline"));
        await expect(getUnreadNotificationCount()).rejects.toMatchObject({ errorCode: "NETWORK-001" });
    });
});
