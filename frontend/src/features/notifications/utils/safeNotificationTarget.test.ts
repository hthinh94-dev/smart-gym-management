import { describe, expect, it } from "vitest";
import { safeNotificationTarget } from "./safeNotificationTarget";

describe("safeNotificationTarget", () => {
    it("chỉ chấp nhận absolute internal path không có backslash", () => {
        expect(safeNotificationTarget("/member/subscription")).toBe("/member/subscription");
        expect(safeNotificationTarget("https://external.example")).toBeNull();
        expect(safeNotificationTarget("//external.example")).toBeNull();
        expect(safeNotificationTarget("/\\external.example")).toBeNull();
        expect(safeNotificationTarget(null)).toBeNull();
    });
});
