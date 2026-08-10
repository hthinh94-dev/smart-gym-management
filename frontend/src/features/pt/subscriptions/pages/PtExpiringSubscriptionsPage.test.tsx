import { QueryClient, QueryClientProvider } from "@tanstack/react-query";
import { render, screen } from "@testing-library/react";
import { afterEach, describe, expect, it, vi } from "vitest";
import { httpClient } from "../../../../lib/httpClient";
import { PtExpiringSubscriptionsPage } from "./PtExpiringSubscriptionsPage";

function renderPage() {
    const client = new QueryClient({ defaultOptions: { queries: { retry: false } } });
    render(<QueryClientProvider client={client}><PtExpiringSubscriptionsPage /></QueryClientProvider>);
}

afterEach(() => vi.restoreAllMocks());

describe("PtExpiringSubscriptionsPage", () => {
    it("chỉ hiển thị hội viên backend trả về và không có thao tác ghi", async () => {
        vi.spyOn(httpClient, "get").mockResolvedValue({ status: 200, data: { success: true, message: "ok", data: [{ subscriptionId: 1, memberId: 7, memberFullName: "Nguyễn Minh Khang", memberEmail: "assigned@example.com", packageName: "Gói 30 ngày", startDate: "2026-07-10", endDate: "2026-08-14", daysRemaining: 5, expiryLevel: "URGENT" }] } });
        renderPage();

        expect(await screen.findByText("Nguyễn Minh Khang")).toBeInTheDocument();
        expect(screen.getByText("assigned@example.com")).toBeInTheDocument();
        expect(screen.queryByText("Hội viên ngoài phân công")).not.toBeInTheDocument();
        expect(screen.queryByRole("button", { name: /duyệt|hủy|gia hạn/i })).not.toBeInTheDocument();
    });

    it("hiển thị loading, empty và lỗi theo query state", async () => {
        const get = vi.spyOn(httpClient, "get").mockReturnValueOnce(new Promise(() => {}));
        const first = new QueryClient({ defaultOptions: { queries: { retry: false } } });
        const loading = render(<QueryClientProvider client={first}><PtExpiringSubscriptionsPage /></QueryClientProvider>);
        expect(screen.getByRole("status")).toHaveTextContent("Đang tải hội viên được phân công");
        loading.unmount();

        get.mockResolvedValueOnce({ status: 200, data: { success: true, message: "ok", data: [] } });
        renderPage();
        expect(await screen.findByRole("heading", { name: "Chưa có hội viên cần theo dõi" })).toBeInTheDocument();
    });

    it("hiển thị lỗi kết nối mà không tạo dữ liệu thay thế", async () => {
        vi.spyOn(httpClient, "get").mockRejectedValue(new Error("offline"));
        renderPage();
        expect(await screen.findByRole("alert")).toHaveTextContent("NETWORK-001");
        expect(screen.queryByRole("table")).not.toBeInTheDocument();
    });
});
