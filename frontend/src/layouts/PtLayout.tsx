import { Link, NavLink, Outlet, useNavigate } from "react-router-dom";
import { useAuth } from "../features/auth/hooks/useAuth";
import { NotificationBell } from "../features/notifications/components/NotificationBell";

export function PtLayout() {
    const navigate = useNavigate();
    const { user, logout } = useAuth();

    function handleLogout() {
        logout();
        navigate("/login", { replace: true });
    }

    return <div className="pt-shell">
        <a className="skip-link" href="#main-content">Chuyển đến nội dung chính</a>
        <header className="pt-topbar">
            <Link className="pt-brand" to="/" aria-label="Về trang chủ Smart Gym">
                <div className="brand-badge pt-brand-badge" aria-hidden="true">
                    <div className="brand-mark-bar"><span /></div>
                    <strong>SMART GYM</strong>
                    <small>FITNESS SYSTEM</small>
                </div>
                <div><strong>SMART GYM</strong><span>Khu vực huấn luyện viên</span></div>
            </Link>
            <nav className="pt-nav" aria-label="Điều hướng khu vực huấn luyện viên">
                <NavLink to="/pt/subscriptions/expiring" className={({ isActive }) => isActive ? "active" : ""}>Gói tập sắp hết hạn</NavLink>
                <NavLink to="/pt/exercises" className={({ isActive }) => isActive ? "active" : ""}>Thư viện bài tập</NavLink>
                <NavLink to="/pt/notifications" className={({ isActive }) => isActive ? "active" : ""}>Thông báo</NavLink>
            </nav>
            <div className="pt-session">
                <NotificationBell />
                <div><strong>{user?.fullName}</strong><span>{user?.email}</span></div>
                <button type="button" onClick={handleLogout}>Đăng xuất</button>
            </div>
        </header>
        <Outlet />
    </div>;
}
