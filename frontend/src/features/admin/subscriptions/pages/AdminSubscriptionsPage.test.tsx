import { QueryClient, QueryClientProvider } from "@tanstack/react-query";
import { render, screen, within } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { afterEach, describe, expect, it, vi } from "vitest";
import { httpClient } from "../../../../lib/httpClient";
import type { AdminSubscriptionRequest } from "../types/adminSubscription.types";
import { AdminSubscriptionsPage } from "./AdminSubscriptionsPage";

const newRequest: AdminSubscriptionRequest = {
    requestId: 7,
    requestType: "NEW_SUBSCRIPTION",
    memberId: 3,
    memberName: "Nguyễn Văn A",
    memberEmail: "a@example.com",
    subscriptionId: 7,
    packageId: 2,
    packageName: "Starter 30",
    status: "PENDING",
    requestedAt: "2026-08-08T08:00:00Z",
};
const renewalRequest: AdminSubscriptionRequest = {
    ...newRequest,
    requestType: "RENEWAL",
    requestId: 8,
    subscriptionId: 4,
    packageName: "Standard 90",
    startDate: "2026-06-01",
    endDate: "2026-08-30",
    previousEndDate: "2026-08-30",
};

function page(items = [newRequest]) {
    return { success: true, message: "ok", data: { content: items, totalElements: items.length, totalPages: 1, currentPage: 0, pageSize: 20 } };
}

function approval(requestType: "NEW_SUBSCRIPTION" | "RENEWAL") {
    return {
        success: true,
        message: "Đã duyệt",
        data: {
            subscriptionId: requestType === "RENEWAL" ? 4 : 7,
            memberId: 3,
            packageId: 2,
            packageName: requestType === "RENEWAL" ? "Standard 90" : "Starter 30",
            status: "ACTIVE",
            requestType,
            approvedBy: "admin@smartgym.com",
            approvedAt: "2026-08-09T08:00:00Z",
        },
    };
}

function renderPage() {
    const client = new QueryClient({ defaultOptions: { queries: { retry: false } } });
    return render(<QueryClientProvider client={client}><AdminSubscriptionsPage /></QueryClientProvider>);
}

afterEach(() => vi.restoreAllMocks());

describe("AdminSubscriptionsPage", () => {
    it("hiển thị request PENDING và lọc theo loại yêu cầu", async () => {
        const get = vi.spyOn(httpClient, "get").mockResolvedValue({ status: 200, data: page() });
        const user = userEvent.setup();
        renderPage();

        expect(await screen.findByText("Starter 30")).toBeInTheDocument();
        await user.selectOptions(screen.getByLabelText("Loại yêu cầu"), "RENEWAL");

        expect(get).toHaveBeenLastCalledWith("/admin/subscriptions", {
            params: { status: "PENDING", requestType: "RENEWAL", page: 0, size: 20 },
        });
    });

    it("duyệt đăng ký mới với đúng requestType và invalidate danh sách", async () => {
        vi.spyOn(httpClient, "get").mockResolvedValue({ status: 200, data: page() });
        const post = vi.spyOn(httpClient, "post").mockResolvedValue({ status: 200, data: approval("NEW_SUBSCRIPTION") });
        const user = userEvent.setup();
        renderPage();

        await user.click(await screen.findByRole("button", { name: "Duyệt" }));
        await user.click(screen.getByRole("button", { name: "Xác nhận duyệt" }));

        expect(post).toHaveBeenCalledWith("/admin/subscriptions/7/approve", { requestType: "NEW_SUBSCRIPTION" });
        expect(await screen.findByRole("status")).toHaveTextContent("Đã duyệt yêu cầu gói tập");
    });

    it("hiển thị thao tác hủy renewal và duyệt đúng loại", async () => {
        vi.spyOn(httpClient, "get").mockResolvedValue({ status: 200, data: page([renewalRequest]) });
        const post = vi.spyOn(httpClient, "post").mockResolvedValue({ status: 200, data: approval("RENEWAL") });
        const user = userEvent.setup();
        renderPage();

        const row = (await screen.findByText("Standard 90")).closest("tr");
        expect(row).not.toBeNull();
        expect(within(row!).getByRole("button", { name: "Hủy" })).toBeInTheDocument();
        await user.click(within(row!).getByRole("button", { name: "Duyệt" }));
        expect(screen.getByRole("heading", { name: "Duyệt gia hạn gói tập" })).toBeInTheDocument();
        await user.click(screen.getByRole("button", { name: "Xác nhận duyệt" }));

        expect(post).toHaveBeenCalledWith("/admin/subscriptions/8/approve", { requestType: "RENEWAL" });
    });

    it("hủy đăng ký mới với requestType không mơ hồ", async () => {
        vi.spyOn(httpClient, "get").mockResolvedValue({ status: 200, data: page() });
        const post = vi.spyOn(httpClient, "post").mockResolvedValue({
            status: 200,
            data: { success: true, message: "Đã hủy", data: { subscriptionId: 7, status: "CANCELLED", cancelledBy: "admin@smartgym.com", cancelledAt: "2026-08-09T08:00:00Z" } },
        });
        const user = userEvent.setup();
        renderPage();

        await user.click(await screen.findByRole("button", { name: "Hủy" }));
        await user.click(screen.getByRole("button", { name: "Xác nhận hủy" }));

        expect(post).toHaveBeenCalledWith("/admin/subscriptions/7/cancel", { requestType: "NEW_SUBSCRIPTION" });
        expect(await screen.findByRole("status")).toHaveTextContent("Đã hủy yêu cầu đăng ký");
    });

    it("hủy renewal PENDING qua endpoint riêng", async () => {
        vi.spyOn(httpClient, "get").mockResolvedValue({ status: 200, data: page([renewalRequest]) });
        const post = vi.spyOn(httpClient, "post").mockResolvedValue({
            status: 200,
            data: { success: true, message: "Đã hủy", data: { renewalRequestId: 8, status: "CANCELLED", activeSubscriptionId: 4, cancelledBy: "admin@smartgym.com", cancelledAt: "2026-08-09T08:00:00Z" } },
        });
        const user = userEvent.setup();
        renderPage();

        const row = (await screen.findByText("Standard 90")).closest("tr");
        await user.click(within(row!).getByRole("button", { name: "Hủy" }));
        await user.click(screen.getByRole("button", { name: "Xác nhận hủy" }));

        expect(post).toHaveBeenCalledWith("/admin/renewal-requests/8/cancel");
    });

    it("hiển thị CON-001 trong dialog để Admin không thao tác mù", async () => {
        vi.spyOn(httpClient, "get").mockResolvedValue({ status: 200, data: page() });
        vi.spyOn(httpClient, "post").mockRejectedValue({
            isAxiosError: true,
            response: { status: 409, data: { success: false, errorCode: "CON-001", message: "conflict", details: { retryAfterReload: true } } },
        });
        const user = userEvent.setup();
        renderPage();

        await user.click(await screen.findByRole("button", { name: "Duyệt" }));
        await user.click(screen.getByRole("button", { name: "Xác nhận duyệt" }));

        expect(await screen.findByRole("alert")).toHaveTextContent("Dữ liệu vừa được cập nhật ở nơi khác");
    });
});
