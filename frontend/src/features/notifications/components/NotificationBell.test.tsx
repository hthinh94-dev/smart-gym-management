import { QueryClient, QueryClientProvider } from "@tanstack/react-query";
import { render, screen } from "@testing-library/react";
import { MemoryRouter } from "react-router-dom";
import { afterEach, describe, expect, it, vi } from "vitest";
import userEvent from "@testing-library/user-event";
import { NotificationBell } from "./NotificationBell";
import * as api from "../api/notificationApi";

vi.mock("./NotificationDropdown", () => ({ NotificationDropdown: () => <div>Danh sách thông báo</div>, NOTIFICATION_UNREAD_COUNT_KEY: ["notifications", "unread-count"] }));
afterEach(() => vi.restoreAllMocks());
function renderBell() { const client = new QueryClient({ defaultOptions: { queries: { retry: false } } }); return render(<QueryClientProvider client={client}><MemoryRouter><NotificationBell /></MemoryRouter></QueryClientProvider>); }
describe("NotificationBell", () => {
    it.each([[0, ""], [1, "1"], [99, "99"], [100, "99+"]])("hiển thị badge đúng với %s", async (count, badge) => { vi.spyOn(api, "getUnreadNotificationCount").mockResolvedValue({ unreadCount: count }); renderBell(); const button = await screen.findByRole("button", { name: count ? `Thông báo, ${count} chưa đọc` : "Thông báo" }); if (badge) expect(button).toHaveTextContent(badge); else expect(button).not.toHaveTextContent("99"); });
    it("polling lại sau 45 giây và dừng khi unmount", async () => { vi.useFakeTimers(); const request = vi.spyOn(api, "getUnreadNotificationCount").mockResolvedValue({ unreadCount: 1 }); const view = renderBell(); await vi.advanceTimersByTimeAsync(45_000); expect(request).toHaveBeenCalledTimes(2); view.unmount(); await vi.advanceTimersByTimeAsync(45_000); expect(request).toHaveBeenCalledTimes(2); vi.useRealTimers(); });
    it("refetch unread count ngay khi mở chuông", async () => { const request = vi.spyOn(api, "getUnreadNotificationCount").mockResolvedValue({ unreadCount: 0 }); const user = userEvent.setup(); renderBell(); await user.click(await screen.findByRole("button", { name: "Thông báo" })); await vi.waitFor(() => expect(request).toHaveBeenCalledTimes(2)); expect(screen.getByText("Danh sách thông báo")).toBeInTheDocument(); });
});
