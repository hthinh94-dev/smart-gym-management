import axios from "axios";
import type { ExpiringSubscription } from "../types/expiringSubscription.types";

export type ExpiringSubscriptionErrorCode =
    | "ACC-004"
    | "ACC-005"
    | "ACC-006"
    | "AUTH-002"
    | "VAL-001"
    | "NETWORK-001"
    | "SYS-001";

type ApiSuccess<T> = { success: true; message: string; data: T };

const ERROR_CODES = new Set<ExpiringSubscriptionErrorCode>([
    "ACC-004", "ACC-005", "ACC-006", "AUTH-002", "VAL-001", "NETWORK-001", "SYS-001",
]);

function isRecord(value: unknown): value is Record<string, unknown> {
    return value !== null && typeof value === "object";
}

function isExpiryLevel(value: unknown) {
    return value === "URGENT" || value === "EXPIRING_SOON" || value === "EARLY_WARNING";
}

export function isExpiringSubscription(value: unknown): value is ExpiringSubscription {
    return isRecord(value)
        && Number.isInteger(value.subscriptionId)
        && Number.isInteger(value.memberId)
        && typeof value.memberFullName === "string"
        && typeof value.memberEmail === "string"
        && typeof value.packageName === "string"
        && typeof value.startDate === "string"
        && typeof value.endDate === "string"
        && Number.isInteger(value.daysRemaining)
        && Number(value.daysRemaining) >= 1
        && Number(value.daysRemaining) <= 30
        && isExpiryLevel(value.expiryLevel);
}

function isSuccess(value: unknown): value is ApiSuccess<ExpiringSubscription[]> {
    return isRecord(value)
        && value.success === true
        && typeof value.message === "string"
        && Array.isArray(value.data)
        && value.data.every(isExpiringSubscription);
}

function isApiError(value: unknown): value is {
    success: false;
    errorCode: ExpiringSubscriptionErrorCode;
    message: string;
    details?: Record<string, unknown>;
} {
    return isRecord(value)
        && value.success === false
        && typeof value.errorCode === "string"
        && ERROR_CODES.has(value.errorCode as ExpiringSubscriptionErrorCode)
        && typeof value.message === "string"
        && (value.details === undefined || isRecord(value.details));
}

export class ExpiringSubscriptionsApiError extends Error {
    errorCode: ExpiringSubscriptionErrorCode;
    details: Record<string, unknown>;

    constructor(errorCode: ExpiringSubscriptionErrorCode, message: string, details: Record<string, unknown> = {}) {
        super(message);
        this.name = "ExpiringSubscriptionsApiError";
        this.errorCode = errorCode;
        this.details = details;
    }
}

export async function executeExpiringSubscriptionsRequest(
    call: () => Promise<{ status: number; data: unknown }>,
) {
    let response: { status: number; data: unknown };
    try {
        response = await call();
    } catch (error) {
        if (!axios.isAxiosError(error) || !error.response) {
            throw new ExpiringSubscriptionsApiError("NETWORK-001", "Không thể kết nối đến hệ thống");
        }
        response = { status: error.response.status, data: error.response.data };
    }

    if (isApiError(response.data)) {
        throw new ExpiringSubscriptionsApiError(
            response.data.errorCode,
            response.data.message,
            response.data.details ?? {},
        );
    }
    if (response.status < 200 || response.status >= 300 || !isSuccess(response.data)) {
        throw new ExpiringSubscriptionsApiError("SYS-001", "Phản hồi gói tập sắp hết hạn không đúng contract");
    }
    return [...response.data.data].sort((left, right) => left.daysRemaining - right.daysRemaining);
}

export function expiringSubscriptionsErrorMessage(error: unknown) {
    if (!(error instanceof ExpiringSubscriptionsApiError)) return "SYS-001 · Không thể tải dữ liệu";
    const messages: Record<ExpiringSubscriptionErrorCode, string> = {
        "ACC-004": "ACC-004 · Tài khoản đang bị khóa",
        "ACC-005": "ACC-005 · Phiên đăng nhập đã hết hạn",
        "ACC-006": "ACC-006 · Tài khoản đã bị vô hiệu hóa",
        "AUTH-002": "AUTH-002 · Tài khoản không có quyền xem dữ liệu này",
        "VAL-001": "VAL-001 · Khoảng thời gian lọc không hợp lệ",
        "NETWORK-001": "NETWORK-001 · Không thể kết nối đến hệ thống",
        "SYS-001": "SYS-001 · Phản hồi hệ thống không đúng contract",
    };
    return messages[error.errorCode];
}
