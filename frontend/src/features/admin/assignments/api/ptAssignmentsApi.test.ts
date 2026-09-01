import { afterEach, describe, expect, it, vi } from "vitest";
import { httpClient } from "../../../../lib/httpClient";
import { createPtAssignment, deactivatePtAssignment, getPtAssignments } from "./ptAssignmentsApi";

const item = { id: 8, ptUserId: 20, ptFullName: "PT Local", ptEmail: "pt@test.local", memberUserId: 101, memberFullName: "Member Local", memberEmail: "member@test.local", active: true, assignedAt: "2026-08-29T08:00:00Z" };
afterEach(() => vi.restoreAllMocks());

describe("ptAssignmentsApi", () => {
    it("gọi đúng list/create/deactivate contract", async () => {
        const get = vi.spyOn(httpClient, "get").mockResolvedValue({ status: 200, data: { success: true, message: "ok", data: [item] } });
        const post = vi.spyOn(httpClient, "post").mockResolvedValue({ status: 201, data: { success: true, message: "ok", data: item } });
        const remove = vi.spyOn(httpClient, "delete").mockResolvedValue({ status: 200, data: { success: true, message: "ok", data: { ...item, active: false } } });

        expect(await getPtAssignments()).toHaveLength(1);
        expect(await createPtAssignment(20, 101)).toEqual(item);
        expect((await deactivatePtAssignment(8)).active).toBe(false);
        expect(get).toHaveBeenCalledWith("/admin/pt-assignments");
        expect(post).toHaveBeenCalledWith("/admin/pt-assignments", { ptUserId: 20, memberUserId: 101 });
        expect(remove).toHaveBeenCalledWith("/admin/pt-assignments/8");
    });
});
