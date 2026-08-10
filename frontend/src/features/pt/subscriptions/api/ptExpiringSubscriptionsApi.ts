import { httpClient } from "../../../../lib/httpClient";
import { executeExpiringSubscriptionsRequest } from "../../../membership/subscription/api/expiringSubscriptionContract";

export function getPtExpiringSubscriptions() {
    return executeExpiringSubscriptionsRequest(() => httpClient.get("/pt/subscriptions/expiring"));
}
