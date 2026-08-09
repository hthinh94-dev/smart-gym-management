import { render, screen } from "@testing-library/react";
import { describe, expect, it } from "vitest";
import { SubscriptionStatus } from "./SubscriptionStatus";

const current = {
    subscriptionId: 1,
    memberId: 2,
    packageId: 3,
    packageName: "Gói 90 ngày",
    status: "ACTIVE" as const,
    startDate: "2026-08-08",
    endDate: "2026-11-06",
    daysRemaining: 90,
    approvedAt: "2026-08-08T09:00:00Z",
};

describe("SubscriptionStatus", () => {
    it("hiển thị current ACTIVE, ngày còn lại và thao tác gia hạn", () => {
        render(<SubscriptionStatus current={current} />);

        expect(screen.getByText("ACTIVE")).toBeInTheDocument();
        expect(screen.getByText("Gói 90 ngày")).toBeInTheDocument();
        expect(screen.getByText("90 ngày")).toBeInTheDocument();
        expect(screen.getByText(/không tạo gói ACTIVE thứ hai/i)).toBeInTheDocument();
        expect(screen.getByRole("button", { name: "Gửi yêu cầu gia hạn" })).toBeInTheDocument();
    });

    it("giữ thông tin ACTIVE và khóa gửi lại khi renewal đang PENDING", () => {
        render(<SubscriptionStatus current={current} pendingRenewal={{ activeSubscriptionId: 1, renewalRequestId: 8 }} />);

        expect(screen.getByText("Gói 90 ngày")).toBeInTheDocument();
        expect(screen.getByText("Yêu cầu gia hạn đang PENDING")).toBeInTheDocument();
        expect(screen.queryByRole("button", { name: "Gửi yêu cầu gia hạn" })).not.toBeInTheDocument();
    });

    it("hiển thị snapshot của yêu cầu đăng ký PENDING", () => {
        render(<SubscriptionStatus pending={{ subscriptionId: 1, memberId: 2, packageId: 3, packageName: "Gói 30 ngày", price: 300000, status: "PENDING", requestedAt: "2026-08-08T09:00:00Z" }} pendingDurationDays={30} />);

        expect(screen.getByText("PENDING")).toBeInTheDocument();
        expect(screen.getByText("Gói 30 ngày")).toBeInTheDocument();
        expect(screen.getByText("30 ngày")).toBeInTheDocument();
        expect(screen.getByText(/chờ quản trị viên phê duyệt/i)).toBeInTheDocument();
    });
});
