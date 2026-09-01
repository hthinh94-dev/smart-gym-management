import { useQuery } from "@tanstack/react-query";
import { useEffect, useRef, useState } from "react";
import { useLocation } from "react-router-dom";
import { getUnreadNotificationCount, notificationErrorMessage } from "../api/notificationApi";
import { NotificationDropdown, NOTIFICATION_UNREAD_COUNT_KEY } from "./NotificationDropdown";

export function NotificationBell() {
    const [open, setOpen] = useState(false); const rootRef = useRef<HTMLDivElement>(null);
    const location = useLocation();
    const query = useQuery({ queryKey: NOTIFICATION_UNREAD_COUNT_KEY, queryFn: getUnreadNotificationCount, refetchInterval: 45_000, refetchIntervalInBackground: false, retry: false });
    function toggle() { setOpen((value) => { if (!value) void query.refetch(); return !value; }); }
    useEffect(() => { function escape(event: KeyboardEvent) { if (event.key === "Escape") setOpen(false); } function outside(event: MouseEvent) { if (rootRef.current && !rootRef.current.contains(event.target as Node)) setOpen(false); } document.addEventListener("keydown", escape); document.addEventListener("mousedown", outside); return () => { document.removeEventListener("keydown", escape); document.removeEventListener("mousedown", outside); }; }, []);
    useEffect(() => { setOpen(false); }, [location.pathname]);
    const count = query.data?.unreadCount ?? 0; const label = query.isError ? notificationErrorMessage(query.error) : `Thông báo${count ? `, ${count} chưa đọc` : ""}`;
    return <div className="notification-bell-wrap" ref={rootRef}><button className="notification-bell-button" type="button" aria-label={label} title="Thông báo" onClick={toggle}><svg aria-hidden="true" viewBox="0 0 24 24"><path d="M18 8a6 6 0 0 0-12 0c0 7-3 7-3 9h18c0-2-3-2-3-9M10 21h4" /></svg>{count > 0 && <span className="notification-badge">{count > 99 ? "99+" : count}</span>}</button>{query.isError && <button className="notification-retry" type="button" onClick={() => void query.refetch()}>Thử lại</button>}{open && <NotificationDropdown onClose={() => setOpen(false)} />}</div>;
}
