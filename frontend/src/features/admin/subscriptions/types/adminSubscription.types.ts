export type SubscriptionRequestType = "NEW_SUBSCRIPTION" | "RENEWAL";
export type SubscriptionRequestStatus = "PENDING" | "ACTIVE" | "CANCELLED" | "PROCESSED";

export type AdminSubscriptionRequest = {
    requestId: number;
    requestType: SubscriptionRequestType;
    memberId: number;
    memberName: string;
    memberEmail: string;
    subscriptionId: number;
    packageId: number;
    packageName: string;
    status: SubscriptionRequestStatus;
    requestedAt: string;
    startDate?: string;
    endDate?: string;
    previousEndDate?: string;
    newEndDate?: string;
};

export type AdminSubscriptionPage = {
    content: AdminSubscriptionRequest[];
    totalElements: number;
    totalPages: number;
    currentPage: number;
    pageSize: number;
};

export type ApproveSubscriptionResponse = {
    subscriptionId: number;
    memberId: number;
    packageId: number;
    packageName: string;
    status: string;
    requestType: SubscriptionRequestType;
    renewalRequestId?: number;
    renewalRequestStatus?: string;
    startDate?: string;
    endDate?: string;
    previousEndDate?: string;
    newEndDate?: string;
    approvedBy: string;
    approvedAt: string;
};

export type CancelSubscriptionResponse = {
    subscriptionId: number;
    status: "CANCELLED";
    cancelledBy: string;
    cancelledAt: string;
};

export type AdminSubscriptionErrorCode =
    | "SUB-003"
    | "SUB-004"
    | "SUB-005"
    | "SUB-006"
    | "CON-001"
    | "VAL-001"
    | "ACC-004"
    | "ACC-005"
    | "ACC-006"
    | "AUTH-002"
    | "NETWORK-001"
    | "SYS-001";

export type AdminSubscriptionErrorResponse = {
    success: false;
    errorCode: AdminSubscriptionErrorCode;
    message: string;
    details?: Record<string, unknown>;
};

export type AdminSubscriptionSuccess<T> = {
    success: true;
    message: string;
    data: T;
};
