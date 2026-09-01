import { Link, NavLink, Outlet, useNavigate } from "react-router-dom";
import { useAuth } from "../features/auth/hooks/useAuth";
import { NotificationBell } from "../features/notifications/components/NotificationBell";

export function MemberLayout() {
    const navigate = useNavigate();
    const { user, logout } = useAuth();

    function handleLogout() {
        logout();
        navigate("/login", { replace: true });
    }

    return (
        <div className="member-shell">
            <a className="skip-link" href="#main-content">Chuyển đến nội dung chính</a>
            <header className="member-topbar">
                <Link className="member-brand" to="/" aria-label="Về trang chủ Smart Gym">
                    <div className="brand-badge member-brand-badge" aria-hidden="true">
                        <div className="brand-mark-bar"><span /></div>
                        <strong>SMART GYM</strong>
                        <small>FITNESS SYSTEM</small>
                    </div>
                    <div>
                        <strong>SMART GYM</strong>
                        <span>Khu vực hội viên</span>
                    </div>
                </Link>

                <nav className="member-nav" aria-label="Điều hướng khu vực hội viên">
                    <NavLink end to="/member" className={({ isActive }) => isActive ? "active" : ""}>
                        Tổng quan
                    </NavLink>
                    <NavLink to="/member/profile" className={({ isActive }) => isActive ? "active" : ""}>Hồ sơ</NavLink>
                    <NavLink to="/member/progress" className={({ isActive }) => isActive ? "active" : ""}>Tiến độ</NavLink>
                    <NavLink to="/member/recommendations" className={({ isActive }) => isActive ? "active" : ""}>Đề xuất AI</NavLink>
                    <NavLink to="/member/subscription" className={({ isActive }) => isActive ? "active" : ""}>Gói tập</NavLink>
                    <NavLink to="/member/workout" className={({ isActive }) => isActive ? "active" : ""}>Giáo án</NavLink>
                    <NavLink to="/member/workout-log" className={({ isActive }) => isActive ? "active" : ""}>Nhật ký tập</NavLink>
                    <NavLink to="/member/exercises" className={({ isActive }) => isActive ? "active" : ""}>Bài tập</NavLink>
                    <NavLink to="/member/notifications" className={({ isActive }) => isActive ? "active" : ""}>Thông báo</NavLink>
                </nav>

                <div className="member-session">
                    <NotificationBell />
                    <div>
                        <strong>{user?.fullName}</strong>
                        <span>Hội viên · {user?.email}</span>
                    </div>
                    <button type="button" onClick={handleLogout}>Đăng xuất</button>
                </div>
            </header>

            <Outlet />
        </div>
    );
}
