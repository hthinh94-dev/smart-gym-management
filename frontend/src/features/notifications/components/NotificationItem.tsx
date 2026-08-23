import type { NotificationItem as Notification } from "../types/notification.types";

function formatDate(value: string) { return new Intl.DateTimeFormat("vi-VN", { dateStyle: "short", timeStyle: "short" }).format(new Date(value)); }
export function NotificationItem({ item, onSelect }: { item: Notification; onSelect: (item: Notification) => void }) {
    return <button className={`notification-item ${item.isRead ? "is-read" : "is-unread"}`} type="button" aria-label={item.title} onClick={() => onSelect(item)}><span className="notification-item-copy"><strong>{item.title}</strong><span>{item.message}</span><small>{formatDate(item.createdAt)}</small></span><span className="notification-read-state">{item.isRead ? "Đã đọc" : "Chưa đọc"}</span></button>;
}
