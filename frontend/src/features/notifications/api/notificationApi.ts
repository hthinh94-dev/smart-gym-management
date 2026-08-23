import axios from "axios";
import { httpClient } from "../../../lib/httpClient";
import { NOTIFICATION_ERROR_CODES, type NotificationErrorCode, type NotificationErrorResponse, type NotificationPage, type NotificationFilters, type NotificationItem, type NotificationReadAll, type NotificationSuccess, type NotificationUnreadCount } from "../types/notification.types";

function record(value: unknown): value is Record<string, unknown> { return value !== null && typeof value === "object"; }
function positiveInteger(value: unknown): value is number { return typeof value === "number" && Number.isInteger(value) && value > 0; }
function isNotification(value: unknown): value is NotificationItem { return record(value) && positiveInteger(value.id) && typeof value.type === "string" && typeof value.title === "string" && typeof value.message === "string" && (typeof value.targetUrl === "string" || value.targetUrl === null) && typeof value.isRead === "boolean" && (typeof value.readAt === "string" || value.readAt === null) && typeof value.createdAt === "string"; }
function isPage(value: unknown): value is NotificationPage { return record(value) && Array.isArray(value.content) && value.content.every(isNotification) && ["totalElements", "totalPages", "currentPage", "pageSize"].every((key) => typeof value[key] === "number" && Number.isInteger(value[key] as number) && (key === "pageSize" ? (value[key] as number) > 0 : (value[key] as number) >= 0)); }
function isUnreadCount(value: unknown): value is NotificationUnreadCount { return record(value) && typeof value.unreadCount === "number" && Number.isInteger(value.unreadCount) && value.unreadCount >= 0; }
function isReadAll(value: unknown): value is NotificationReadAll { return record(value) && typeof value.updatedCount === "number" && Number.isInteger(value.updatedCount) && value.updatedCount >= 0; }
function isError(value: unknown): value is NotificationErrorResponse { return record(value) && value.success === false && typeof value.errorCode === "string" && NOTIFICATION_ERROR_CODES.includes(value.errorCode as NotificationErrorCode) && typeof value.message === "string"; }
function isSuccess<T>(value: unknown, check: (data: unknown) => data is T): value is NotificationSuccess<T> { return record(value) && value.success === true && typeof value.message === "string" && check(value.data); }

export class NotificationApiError extends Error { constructor(public errorCode: NotificationErrorCode, message: string, public details: Record<string, unknown> = {}) { super(message); this.name = "NotificationApiError"; } }

async function request<T>(call: () => Promise<{ status: number; data: unknown }>, check: (data: unknown) => data is T, fallback: string): Promise<T> {
    let response: { status: number; data: unknown };
    try { response = await call(); } catch (error) { if (!axios.isAxiosError(error) || !error.response) throw new NotificationApiError("NETWORK-001", "Không thể kết nối đến hệ thống"); response = { status: error.response.status, data: error.response.data }; }
    if (isError(response.data)) throw new NotificationApiError(response.data.errorCode, response.data.message, response.data.details ?? {});
    if (response.status < 200 || response.status >= 300 || !isSuccess(response.data, check)) throw new NotificationApiError("SYS-001", fallback);
    return response.data.data;
}

export function getNotifications(filters: NotificationFilters) { return request(() => httpClient.get("/notifications", { params: filters }), isPage, "Phản hồi danh sách thông báo không đúng contract"); }
export function getUnreadNotificationCount() { return request(() => httpClient.get("/notifications/unread-count"), isUnreadCount, "Phản hồi số thông báo chưa đọc không đúng contract"); }
export function markNotificationRead(id: number) { return request(() => httpClient.patch(`/notifications/${id}/read`), isNotification, "Phản hồi đánh dấu thông báo không đúng contract"); }
export function markAllNotificationsRead() { return request(() => httpClient.patch("/notifications/read-all"), isReadAll, "Phản hồi đánh dấu tất cả thông báo không đúng contract"); }

export function notificationErrorMessage(error: unknown) { if (!(error instanceof NotificationApiError)) return "Không thể tải thông báo"; const messages: Partial<Record<NotificationErrorCode, string>> = { "ACC-004": "Tài khoản đang bị khóa", "ACC-005": "Phiên đăng nhập đã hết hạn", "ACC-006": "Tài khoản đã bị vô hiệu hóa", "AUTH-002": "Tài khoản không có quyền xem thông báo", "NOT-001": "Không tìm thấy thông báo", "VAL-001": "Tham số thông báo không hợp lệ", "NETWORK-001": "Không thể kết nối đến hệ thống", "SYS-001": "Phản hồi thông báo không đúng contract" }; return messages[error.errorCode] ?? error.message.replace(/[.]+$/, ""); }
export { isNotification, isPage, isUnreadCount, isReadAll };
