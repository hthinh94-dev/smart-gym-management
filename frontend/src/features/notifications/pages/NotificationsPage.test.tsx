import { QueryClient, QueryClientProvider } from "@tanstack/react-query";
import { render, screen } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { MemoryRouter } from "react-router-dom";
import { afterEach, describe, expect, it, vi } from "vitest";
import * as api from "../api/notificationApi";
import { NotificationsPage } from "./NotificationsPage";

afterEach(() => vi.restoreAllMocks());
function renderPage() { const client = new QueryClient({ defaultOptions: { queries: { retry: false } } }); return render(<QueryClientProvider client={client}><MemoryRouter initialEntries={["/notifications"]}><NotificationsPage /></MemoryRouter></QueryClientProvider>); }
describe("NotificationsPage", () => { it("lọc unread và dùng page bắt đầu từ 0", async () => { const get = vi.spyOn(api, "getNotifications").mockResolvedValue({ content: [], totalElements: 0, totalPages: 0, currentPage: 0, pageSize: 20 }); renderPage(); await screen.findByText("Không có thông báo phù hợp"); await userEvent.setup().click(screen.getByLabelText(/Chỉ xem chưa đọc/)); expect(get).toHaveBeenLastCalledWith({ page: 0, size: 20, unreadOnly: true }); }); it("đánh dấu tất cả đã đọc", async () => { vi.spyOn(api, "getNotifications").mockResolvedValue({ content: [{ id: 1, type: "SYSTEM", title: "Mới", message: "Nội dung", targetUrl: null, isRead: false, readAt: null, createdAt: "2026-08-23T01:00:00Z" }], totalElements: 1, totalPages: 1, currentPage: 0, pageSize: 20 }); const markAll = vi.spyOn(api, "markAllNotificationsRead").mockResolvedValue({ updatedCount: 1 }); renderPage(); await userEvent.setup().click(await screen.findByRole("button", { name: "Đánh dấu tất cả đã đọc" })); expect(markAll).toHaveBeenCalledTimes(1); }); });
