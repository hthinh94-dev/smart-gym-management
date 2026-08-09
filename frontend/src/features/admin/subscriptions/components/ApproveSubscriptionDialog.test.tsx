import { render, screen } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { describe, expect, it, vi } from "vitest";
import { ApproveSubscriptionDialog } from "./ApproveSubscriptionDialog";

const item = { requestId: 1, requestType: "RENEWAL" as const, memberId: 2, memberName: "Member", memberEmail: "member@example.com", subscriptionId: 4, packageId: 3, packageName: "Pro", status: "PENDING" as const, requestedAt: "2026-08-08T08:00:00Z" };
describe("ApproveSubscriptionDialog", () => { it("xác nhận và khóa nút khi đang xử lý", async () => { const onConfirm = vi.fn(); const user = userEvent.setup(); render(<ApproveSubscriptionDialog item={item} isPending={false} onConfirm={onConfirm} onCancel={vi.fn()} />); await user.click(screen.getByRole("button", { name: "Xác nhận duyệt" })); expect(onConfirm).toHaveBeenCalledOnce(); }); it("hiển thị trạng thái đang duyệt", () => { render(<ApproveSubscriptionDialog item={item} isPending onConfirm={vi.fn()} onCancel={vi.fn()} />); expect(screen.getByRole("button", { name: "Đang duyệt" })).toBeDisabled(); }); });
