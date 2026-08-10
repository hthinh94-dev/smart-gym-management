import { describe, expect, it } from "vitest";
import { getAuthenticatedHomePath } from "./authNavigation";

describe("getAuthenticatedHomePath", () => {
    it("điều hướng từng role về đúng khu vực", () => {
        expect(getAuthenticatedHomePath("ROLE_ADMIN")).toBe("/admin/users");
        expect(getAuthenticatedHomePath("ROLE_MEMBER")).toBe("/member");
        expect(getAuthenticatedHomePath("ROLE_PT")).toBe("/pt/subscriptions/expiring");
    });
});
