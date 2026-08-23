export const NOTIFICATION_ERROR_CODES = ["ACC-004", "ACC-005", "ACC-006", "AUTH-002", "NOT-001", "VAL-001", "NETWORK-001", "SYS-001"] as const;
export type NotificationErrorCode = typeof NOTIFICATION_ERROR_CODES[number];

export type NotificationItem = {
    id: number;
    type: string;
    title: string;
    message: string;
    targetUrl: string | null;
    isRead: boolean;
    readAt: string | null;
    createdAt: string;
};

export type NotificationPage = { content: NotificationItem[]; totalElements: number; totalPages: number; currentPage: number; pageSize: number };
export type NotificationFilters = { page: number; size: number; unreadOnly: boolean };
export type NotificationUnreadCount = { unreadCount: number };
export type NotificationReadAll = { updatedCount: number };
export type NotificationSuccess<T> = { success: true; message: string; data: T };
export type NotificationErrorResponse = { success: false; errorCode: NotificationErrorCode; message: string; details?: Record<string, unknown> };
