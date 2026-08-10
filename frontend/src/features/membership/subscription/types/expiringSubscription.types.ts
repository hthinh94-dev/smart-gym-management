export type ExpirySeverity = "urgent" | "warning" | "early";
export type ExpiryLevel = "URGENT" | "EXPIRING_SOON" | "EARLY_WARNING";

export type ExpiringSubscription = {
    subscriptionId: number;
    memberId: number;
    memberFullName: string;
    memberEmail: string;
    packageName: string;
    startDate: string;
    endDate: string;
    daysRemaining: number;
    expiryLevel: ExpiryLevel;
};

export function getExpirySeverity(daysRemaining: number): ExpirySeverity | undefined {
    if (daysRemaining < 1 || daysRemaining > 30) return undefined;
    if (daysRemaining <= 5) return "urgent";
    if (daysRemaining <= 15) return "warning";
    return "early";
}

export function getExpiryLabel(daysRemaining: number) {
    const severity = getExpirySeverity(daysRemaining);
    if (severity === "urgent") return "Khẩn cấp";
    if (severity === "warning") return "Sắp hết hạn";
    if (severity === "early") return "Nhắc sớm";
    return "Ngoài chu kỳ nhắc";
}
