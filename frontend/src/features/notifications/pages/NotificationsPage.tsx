import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import { useState } from "react";
import { useNavigate } from "react-router-dom";
import { getNotifications, markAllNotificationsRead, markNotificationRead, notificationErrorMessage } from "../api/notificationApi";
import { NOTIFICATION_LIST_KEY, NOTIFICATION_UNREAD_COUNT_KEY } from "../components/NotificationDropdown";
import { NotificationList } from "../components/NotificationList";
import type { NotificationItem as Notification } from "../types/notification.types";

function safeTargetUrl(value: string | null) { return value && value.startsWith("/") && !value.startsWith("//") ? value : null; }
export function NotificationsPage() {
    const client = useQueryClient(); const navigate = useNavigate(); const [page, setPage] = useState(0); const [unreadOnly, setUnreadOnly] = useState(false);
    const query = useQuery({ queryKey: [...NOTIFICATION_LIST_KEY, page, unreadOnly], queryFn: () => getNotifications({ page, size: 20, unreadOnly }), retry: false });
    const readMutation = useMutation({ mutationFn: markNotificationRead, onSuccess: async () => { await client.invalidateQueries({ queryKey: NOTIFICATION_LIST_KEY }); await client.invalidateQueries({ queryKey: NOTIFICATION_UNREAD_COUNT_KEY }); } });
    const allMutation = useMutation({ mutationFn: markAllNotificationsRead, onSuccess: async () => { await client.invalidateQueries({ queryKey: NOTIFICATION_LIST_KEY }); await client.invalidateQueries({ queryKey: NOTIFICATION_UNREAD_COUNT_KEY }); } });
    function select(item: Notification) { if (!item.isRead) readMutation.mutate(item.id); const target = safeTargetUrl(item.targetUrl); if (target) navigate(target); }
    const data = query.data; const totalPages = Math.max(data?.totalPages ?? 1, 1); const currentPage = data?.currentPage ?? page;
    return <main className="notifications-page" id="main-content"><header className="notifications-heading"><div><p className="page-eyebrow">Trung tâm thông báo</p><h1>Thông báo</h1><p>Cập nhật mới nhất dành cho tài khoản của bạn</p></div><button type="button" disabled={allMutation.isPending || !data?.content.some((item) => !item.isRead)} onClick={() => allMutation.mutate()}>Đánh dấu tất cả đã đọc</button></header><div className="notifications-toolbar"><label><input type="checkbox" checked={unreadOnly} onChange={(event) => { setUnreadOnly(event.target.checked); setPage(0); }} /> Chỉ xem chưa đọc</label></div>{query.isLoading && <p className="notification-page-state" role="status">Đang tải thông báo</p>}{query.isError && <div className="notification-error notification-page-error" role="alert"><span>{notificationErrorMessage(query.error)}</span><button type="button" onClick={() => void query.refetch()}>Thử lại</button></div>}{query.isSuccess && data.content.length === 0 && <p className="notification-page-state">Không có thông báo phù hợp</p>}{data && data.content.length > 0 && <NotificationList items={data.content} onSelect={select} />}<footer className="notification-pagination"><span>Trang <strong>{currentPage + 1}</strong> / <strong>{totalPages}</strong></span><button type="button" disabled={currentPage === 0 || query.isFetching} onClick={() => setPage(currentPage - 1)}>Trước</button><button type="button" disabled={currentPage + 1 >= totalPages || query.isFetching} onClick={() => setPage(currentPage + 1)}>Sau</button></footer></main>;
}
