import { NavLink, Outlet, useNavigate } from "react-router-dom";
import { useAuth } from "../features/auth/hooks/useAuth";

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
            <div className="pt-brand">
                <strong>SMART GYM</strong>
                <span>Khu vực huấn luyện viên</span>
            </div>
            <nav className="pt-nav" aria-label="Điều hướng khu vực huấn luyện viên">
                <NavLink to="/pt/subscriptions/expiring" className={({ isActive }) => isActive ? "active" : ""}>Gói tập sắp hết hạn</NavLink>
            </nav>
            <div className="pt-session">
                <div><strong>{user?.fullName}</strong><span>{user?.email}</span></div>
                <button type="button" onClick={handleLogout}>Đăng xuất</button>
            </div>
        </header>
        <Outlet />
    </div>;
}
