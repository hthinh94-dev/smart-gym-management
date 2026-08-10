import { afterEach, describe, expect, it, vi } from "vitest";
import { httpClient } from "../../../../lib/httpClient";
import { getPtExpiringSubscriptions } from "./ptExpiringSubscriptionsApi";

afterEach(() => vi.restoreAllMocks());

describe("ptExpiringSubscriptionsApi", () => {
    it("không gửi ptId từ client", async () => {
        const get = vi.spyOn(httpClient, "get").mockResolvedValue({ status: 200, data: { success: true, message: "ok", data: [] } });
        await getPtExpiringSubscriptions();
        expect(get).toHaveBeenCalledWith("/pt/subscriptions/expiring");
    });
});
