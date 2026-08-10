import { QueryClient, QueryClientProvider } from "@tanstack/react-query";
import { render, screen } from "@testing-library/react";
import { afterEach, describe, expect, it, vi } from "vitest";
import { httpClient } from "../../../../lib/httpClient";
import { ExpiringSubscriptionsPage } from "./ExpiringSubscriptionsPage";

const item = { subscriptionId: 1, memberId: 9, memberFullName: "Trần Hùng Thịnh", memberEmail: "thinh@example.com", packageName: "Gói 90 ngày", startDate: "2026-06-01", endDate: "2026-08-10", daysRemaining: 1, expiryLevel: "URGENT" };

function renderPage() {
    const client = new QueryClient({ defaultOptions: { queries: { retry: false } } });
    return render(<QueryClientProvider client={client}><ExpiringSubscriptionsPage /></QueryClientProvider>);
}

afterEach(() => vi.restoreAllMocks());

describe("ExpiringSubscriptionsPage", () => {
    it("hiển thị loading ổn định", () => {
        vi.spyOn(httpClient, "get").mockReturnValue(new Promise(() => {}));
        renderPage();
        expect(screen.getByRole("status")).toHaveTextContent("Đang tải danh sách sắp hết hạn");
    });

    it("hiển thị empty state", async () => {
        vi.spyOn(httpClient, "get").mockResolvedValue({ status: 200, data: { success: true, message: "ok", data: [] } });
        renderPage();
        expect(await screen.findByRole("heading", { name: "Chưa có gói tập sắp hết hạn" })).toBeInTheDocument();
    });

    it("hiển thị lỗi API độc lập và cho phép thử lại", async () => {
        vi.spyOn(httpClient, "get").mockRejectedValue(new Error("offline"));
        renderPage();
        expect(await screen.findByRole("alert")).toHaveTextContent("NETWORK-001");
        expect(screen.getByRole("button", { name: "Thử lại" })).toBeInTheDocument();
    });

    it("hiển thị dữ liệu và không có thao tác thay đổi gói", async () => {
        vi.spyOn(httpClient, "get").mockResolvedValue({ status: 200, data: { success: true, message: "ok", data: [item] } });
        renderPage();
        expect(await screen.findByText("Trần Hùng Thịnh")).toBeInTheDocument();
        expect(screen.getByText("Khẩn cấp")).toBeInTheDocument();
        expect(screen.queryByRole("button", { name: /duyệt|hủy|gia hạn/i })).not.toBeInTheDocument();
    });
});
