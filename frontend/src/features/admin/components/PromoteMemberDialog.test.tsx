import { render, screen } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { describe, expect, it, vi } from "vitest";
import type { AdminUser } from "../types/adminUser.types";
import { PromoteMemberDialog } from "./PromoteMemberDialog";

const user: AdminUser = { id: 101, fullName: "Nguyễn Văn An", email: "an@gmail.com", role: "ROLE_MEMBER", accountStatus: "ACTIVE", createdAt: "2026-07-15T08:00:00Z", hasActiveSubscription: true };
describe("PromoteMemberDialog", () => {
    it("hiển thị role cũ/mới và xác nhận một lần", async () => {
        const onConfirm = vi.fn(); const click = userEvent.setup();
        render(<PromoteMemberDialog user={user} isPending={false} onClose={vi.fn()} onConfirm={onConfirm} />);
        expect(screen.getByText("MEMBER")).toBeInTheDocument(); expect(screen.getByText("PT")).toBeInTheDocument();
        await click.click(screen.getByRole("button", { name: "Xác nhận chuyển thành PT" }));
        expect(onConfirm).toHaveBeenCalledOnce();
    });
    it("khóa các nút khi request đang chạy và hiển thị lỗi", () => {
        render(<PromoteMemberDialog user={user} isPending apiError="VAL-001 · Không hợp lệ" onClose={vi.fn()} onConfirm={vi.fn()} />);
        expect(screen.getByRole("alert")).toHaveTextContent("VAL-001");
        expect(screen.getByRole("button", { name: "Đang chuyển" })).toBeDisabled();
        expect(screen.getByRole("button", { name: "Hủy" })).toBeDisabled();
    });
});
