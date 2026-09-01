import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import { Link, useLocation, useNavigate } from "react-router-dom";
import { getNotifications, markNotificationRead, notificationErrorMessage } from "../api/notificationApi";
import type { NotificationItem as Notification } from "../types/notification.types";
import { NotificationList } from "./NotificationList";
import { safeNotificationTarget } from "../utils/safeNotificationTarget";

export const NOTIFICATION_UNREAD_COUNT_KEY = ["notifications", "unread-count"] as const;
export const NOTIFICATION_LIST_KEY = ["notifications", "list"] as const;

export function NotificationDropdown({ onClose }: { onClose: () => void }) {
    const client = useQueryClient(); const navigate = useNavigate(); const location = useLocation();
    const allNotificationsPath = location.pathname.startsWith("/admin") ? "/admin/notifications"
        : location.pathname.startsWith("/pt") ? "/pt/notifications" : "/member/notifications";
    const query = useQuery({ queryKey: [...NOTIFICATION_LIST_KEY, "preview"], queryFn: () => getNotifications({ page: 0, size: 5, unreadOnly: false }), retry: false });
    const readMutation = useMutation({ mutationFn: markNotificationRead, onSuccess: async () => { await client.invalidateQueries({ queryKey: NOTIFICATION_UNREAD_COUNT_KEY }); await client.invalidateQueries({ queryKey: NOTIFICATION_LIST_KEY }); } });
    function select(item: Notification) { if (!item.isRead) readMutation.mutate(item.id); const target = safeNotificationTarget(item.targetUrl); onClose(); if (target && target !== location.pathname) navigate(target); }
    return <section className="notification-dropdown" role="dialog" aria-label="Thông báo"><header><div><p className="page-eyebrow">Trung tâm thông báo</p><h2>Thông báo gần đây</h2></div><button type="button" aria-label="Đóng thông báo" onClick={onClose}>×</button></header>{query.isLoading && <p className="notification-state" role="status">Đang tải thông báo</p>}{query.isError && <div className="notification-error" role="alert"><span>{notificationErrorMessage(query.error)}</span><button type="button" onClick={() => void query.refetch()}>Thử lại</button></div>}{query.isSuccess && query.data.content.length === 0 && <p className="notification-state">Bạn chưa có thông báo nào</p>}{query.data && query.data.content.length > 0 && <NotificationList items={query.data.content} onSelect={select} />}<footer><Link to={allNotificationsPath} onClick={onClose}>Xem tất cả</Link></footer></section>;
}
