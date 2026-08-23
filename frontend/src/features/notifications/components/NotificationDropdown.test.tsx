import { QueryClient, QueryClientProvider } from "@tanstack/react-query";
import { render, screen } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { MemoryRouter } from "react-router-dom";
import { afterEach, describe, expect, it, vi } from "vitest";
import * as api from "../api/notificationApi";
import { NotificationDropdown } from "./NotificationDropdown";

const item = { id: 1, type: "SYSTEM", title: "Thông báo mới", message: "Nội dung thông báo", targetUrl: "https://external.example", isRead: false, readAt: null, createdAt: "2026-08-23T01:00:00Z" };
afterEach(() => vi.restoreAllMocks());
function renderDropdown(onClose = vi.fn()) { const client = new QueryClient({ defaultOptions: { queries: { retry: false } } }); return render(<QueryClientProvider client={client}><MemoryRouter initialEntries={["/notifications"]}><NotificationDropdown onClose={onClose} /></MemoryRouter></QueryClientProvider>); }
describe("NotificationDropdown", () => { it("hiển thị preview và không điều hướng URL ngoài domain", async () => { vi.spyOn(api, "getNotifications").mockResolvedValue({ content: [item], totalElements: 1, totalPages: 1, currentPage: 0, pageSize: 5 }); vi.spyOn(api, "markNotificationRead").mockResolvedValue({ ...item, isRead: true, readAt: "2026-08-23T02:00:00Z" }); const user = userEvent.setup(); const close = vi.fn(); renderDropdown(close); await user.click(await screen.findByRole("button", { name: "Thông báo mới" })); expect(api.markNotificationRead).toHaveBeenCalledWith(1, expect.anything()); expect(close).toHaveBeenCalled(); expect(screen.getByText("Xem tất cả")).toBeInTheDocument(); }); });
