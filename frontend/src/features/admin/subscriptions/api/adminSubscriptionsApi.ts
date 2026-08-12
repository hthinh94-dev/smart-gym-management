import axios from "axios";
import { httpClient } from "../../../../lib/httpClient";
import type {
    AdminSubscriptionErrorCode,
    AdminSubscriptionErrorResponse,
    AdminSubscriptionPage,
    AdminSubscriptionRequest,
    AdminSubscriptionSuccess,
    ApproveSubscriptionResponse,
    CancelSubscriptionResponse,
    SubscriptionRequestType,
} from "../types/adminSubscription.types";

const ERROR_CODES = new Set<AdminSubscriptionErrorCode>([
    "SUB-003", "SUB-004", "SUB-005", "SUB-006", "CON-001", "VAL-001",
    "ACC-004", "ACC-005", "ACC-006", "AUTH-002", "NETWORK-001", "SYS-001",
]);

function isRecord(value: unknown): value is Record<string, unknown> {
    return value !== null && typeof value === "object";
}

function isOptionalString(value: unknown) {
    return value === undefined || typeof value === "string";
}

function isRequestType(value: unknown): value is SubscriptionRequestType {
    return value === "NEW_SUBSCRIPTION" || value === "RENEWAL";
}

export function isAdminSubscriptionRequest(value: unknown): value is AdminSubscriptionRequest {
    return isRecord(value)
        && Number.isInteger(value.requestId)
        && isRequestType(value.requestType)
        && Number.isInteger(value.memberId)
        && typeof value.memberName === "string"
        && typeof value.memberEmail === "string"
        && Number.isInteger(value.subscriptionId)
        && Number.isInteger(value.packageId)
        && typeof value.packageName === "string"
        && typeof value.status === "string"
        && typeof value.requestedAt === "string"
        && isOptionalString(value.startDate)
        && isOptionalString(value.endDate)
        && isOptionalString(value.previousEndDate)
        && isOptionalString(value.newEndDate);
}

export function isAdminSubscriptionPage(value: unknown): value is AdminSubscriptionPage {
    return isRecord(value)
        && Array.isArray(value.content)
        && value.content.every(isAdminSubscriptionRequest)
        && Number.isInteger(value.totalElements)
        && Number(value.totalElements) >= 0
        && Number.isInteger(value.totalPages)
        && Number(value.totalPages) >= 0
        && Number.isInteger(value.currentPage)
        && Number(value.currentPage) >= 0
        && Number.isInteger(value.pageSize)
        && Number(value.pageSize) > 0;
}

export function isApproveSubscriptionResponse(value: unknown): value is ApproveSubscriptionResponse {
    return isRecord(value)
        && Number.isInteger(value.subscriptionId)
        && Number.isInteger(value.memberId)
        && Number.isInteger(value.packageId)
        && typeof value.packageName === "string"
        && typeof value.status === "string"
        && isRequestType(value.requestType)
        && (value.renewalRequestId === undefined || Number.isInteger(value.renewalRequestId))
        && isOptionalString(value.renewalRequestStatus)
        && isOptionalString(value.startDate)
        && isOptionalString(value.endDate)
        && isOptionalString(value.previousEndDate)
        && isOptionalString(value.newEndDate)
        && typeof value.approvedBy === "string"
        && typeof value.approvedAt === "string";
}

export function isCancelSubscriptionResponse(value: unknown): value is CancelSubscriptionResponse {
    return isRecord(value)
        && Number.isInteger(value.subscriptionId)
        && value.status === "CANCELLED"
        && typeof value.cancelledBy === "string"
        && typeof value.cancelledAt === "string";
}

function isApiError(value: unknown): value is AdminSubscriptionErrorResponse {
    return isRecord(value)
        && value.success === false
        && typeof value.errorCode === "string"
        && ERROR_CODES.has(value.errorCode as AdminSubscriptionErrorCode)
        && typeof value.message === "string"
        && (value.details === undefined || isRecord(value.details));
}

function isSuccess<T>(value: unknown, isData: (data: unknown) => data is T): value is AdminSubscriptionSuccess<T> {
    return isRecord(value)
        && value.success === true
        && typeof value.message === "string"
        && isData(value.data);
}

export class AdminSubscriptionsApiError extends Error {
    errorCode: AdminSubscriptionErrorCode;
    details: Record<string, unknown>;

    constructor(errorCode: AdminSubscriptionErrorCode, message: string, details: Record<string, unknown> = {}) {
        super(message);
        this.name = "AdminSubscriptionsApiError";
        this.errorCode = errorCode;
        this.details = details;
    }
}

async function execute<T>(
    call: () => Promise<{ status: number; data: unknown }>,
    isData: (data: unknown) => data is T,
): Promise<AdminSubscriptionSuccess<T>> {
    let response: { status: number; data: unknown };
    try {
        response = await call();
    } catch (error) {
        if (!axios.isAxiosError(error) || !error.response) {
            throw new AdminSubscriptionsApiError("NETWORK-001", "Không thể kết nối đến hệ thống");
        }
        response = { status: error.response.status, data: error.response.data };
    }

    if (isApiError(response.data)) {
        throw new AdminSubscriptionsApiError(
            response.data.errorCode,
            response.data.message,
            response.data.details ?? {},
        );
    }
    if (response.status < 200 || response.status >= 300 || !isSuccess(response.data, isData)) {
        throw new AdminSubscriptionsApiError("SYS-001", "Phản hồi subscription không đúng contract");
    }
    return response.data;
}

export function getAdminSubscriptions(filters: {
    status?: "PENDING" | "ACTIVE";
    requestType?: SubscriptionRequestType;
    page: number;
    size: number;
}) {
    return execute(
        () => httpClient.get("/admin/subscriptions", {
            params: {
                status: filters.status ?? "PENDING",
                requestType: filters.requestType || undefined,
                page: filters.page,
                size: filters.size,
            },
        }),
        isAdminSubscriptionPage,
    ).then((response) => response.data);
}

export function approveSubscription(id: number, requestType: SubscriptionRequestType) {
    return execute(
        () => httpClient.post(`/admin/subscriptions/${id}/approve`, { requestType }),
        isApproveSubscriptionResponse,
    );
}

export function cancelSubscription(id: number) {
    return execute(
        () => httpClient.post(`/admin/subscriptions/${id}/cancel`, { requestType: "NEW_SUBSCRIPTION" }),
        isCancelSubscriptionResponse,
    );
}

export function cancelRenewalRequest(id: number) {
    return execute(
        () => httpClient.post(`/admin/renewal-requests/${id}/cancel`),
        isCancelRenewalResponse,
    );
}

function isCancelRenewalResponse(value: unknown): value is { renewalRequestId: number; status: "CANCELLED"; activeSubscriptionId: number; cancelledBy: string; cancelledAt: string } {
    return isRecord(value)
        && Number.isInteger(value.renewalRequestId)
        && value.status === "CANCELLED"
        && Number.isInteger(value.activeSubscriptionId)
        && typeof value.cancelledBy === "string"
        && typeof value.cancelledAt === "string";
}
