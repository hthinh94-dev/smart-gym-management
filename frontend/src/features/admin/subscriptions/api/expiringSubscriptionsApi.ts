import { httpClient } from "../../../../lib/httpClient";
import { executeExpiringSubscriptionsRequest } from "../../../membership/subscription/api/expiringSubscriptionContract";

export function getAdminExpiringSubscriptions(withinDays = 30) {
    return executeExpiringSubscriptionsRequest(() => httpClient.get("/admin/subscriptions/expiring", {
        params: { withinDays },
    }));
}
