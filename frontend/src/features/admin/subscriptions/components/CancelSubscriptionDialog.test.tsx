import { render, screen } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { describe, expect, it, vi } from "vitest";
import { CancelSubscriptionDialog } from "./CancelSubscriptionDialog";

const item = { requestId: 1, requestType: "NEW_SUBSCRIPTION" as const, memberId: 2, memberName: "Member", memberEmail: "member@example.com", subscriptionId: 4, packageId: 3, packageName: "Pro", status: "PENDING" as const, requestedAt: "2026-08-08T08:00:00Z" };
describe("CancelSubscriptionDialog", () => { it("gọi xác nhận hủy", async () => { const onConfirm = vi.fn(); const user = userEvent.setup(); render(<CancelSubscriptionDialog item={item} isPending={false} onConfirm={onConfirm} onCancel={vi.fn()} />); await user.click(screen.getByRole("button", { name: "Xác nhận hủy" })); expect(onConfirm).toHaveBeenCalledOnce(); }); it("khóa thao tác khi đang xử lý", () => { render(<CancelSubscriptionDialog item={item} isPending onConfirm={vi.fn()} onCancel={vi.fn()} />); expect(screen.getByRole("button", { name: "Đang hủy" })).toBeDisabled(); }); });
