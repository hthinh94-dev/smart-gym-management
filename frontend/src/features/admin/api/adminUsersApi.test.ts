import { afterEach, describe, expect, it, vi } from "vitest";
import { httpClient } from "../../../lib/httpClient";
import { promoteMemberToPt } from "./adminUsersApi";

afterEach(() => vi.restoreAllMocks());
describe("promoteMemberToPt", () => {
    it("gửi đúng targetRole và parse response transition", async () => {
        const patch = vi.spyOn(httpClient, "patch").mockResolvedValue({ status: 200, data: { success: true, message: "Đã chuyển thành PT", data: { userId: 101, email: "an@gmail.com", oldRole: "ROLE_MEMBER", newRole: "ROLE_PT", actorUserId: 1, updatedAt: "2026-08-25T08:00:00Z", result: "SUCCESS" } } });
        await expect(promoteMemberToPt(101)).resolves.toMatchObject({ data: { userId: 101, newRole: "ROLE_PT" } });
        expect(patch).toHaveBeenCalledWith("/admin/users/101/role", { targetRole: "ROLE_PT" });
    });

    it("giữ lỗi API và lỗi mạng", async () => {
        vi.spyOn(httpClient, "patch").mockRejectedValueOnce({ isAxiosError: true, response: { status: 400, data: { success: false, errorCode: "VAL-001", message: "Không hợp lệ" } } });
        await expect(promoteMemberToPt(101)).rejects.toMatchObject({ errorCode: "VAL-001" });
        vi.spyOn(httpClient, "patch").mockRejectedValueOnce(new Error("offline"));
        await expect(promoteMemberToPt(101)).rejects.toMatchObject({ errorCode: "NETWORK-001" });
    });
});
