import type { NotificationItem as Notification } from "../types/notification.types";
import { NotificationItem } from "./NotificationItem";

export function NotificationList({ items, onSelect }: { items: Notification[]; onSelect: (item: Notification) => void }) { return <div className="notification-list">{items.map((item) => <NotificationItem key={item.id} item={item} onSelect={onSelect} />)}</div>; }
