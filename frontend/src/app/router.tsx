import { Navigate, Route, Routes } from "react-router-dom";
import { AdminUsersPage } from "../features/admin/pages/AdminUsersPage";
import { AdminPackagesPage } from "../features/admin/packages/pages/AdminPackagesPage";
import { AdminSubscriptionsPage } from "../features/admin/subscriptions/pages/AdminSubscriptionsPage";
import { ExpiringSubscriptionsPage } from "../features/admin/subscriptions/pages/ExpiringSubscriptionsPage";
import { AdminExercisesPage } from "../features/admin/exercises/pages/AdminExercisesPage";
import { ExerciseLibraryPage } from "../features/exercises/pages/ExerciseLibraryPage";
import { LandingPage } from "../pages/LandingPage";
import { LoginPage } from "../features/auth/pages/LoginPage";
import { RegisterPage } from "../features/auth/pages/RegisterPage";
import { useAuth } from "../features/auth/hooks/useAuth";
import { MemberHomePage } from "../features/member/pages/MemberHomePage";
import { MemberProfilePage } from "../features/member/profile/pages/MemberProfilePage";
import { MemberBodyProgressPage } from "../features/member/progress/pages/MemberBodyProgressPage";
import { MemberRecommendationPage } from "../features/member/recommendation/pages/MemberRecommendationPage";
import { MemberSubscriptionPage } from "../features/membership/subscription/pages/MemberSubscriptionPage";
import { MemberWorkoutPlanPage } from "../features/member/workout/pages/MemberWorkoutPlanPage";
import { MemberWorkoutLogPage } from "../features/member/workout-log/pages/MemberWorkoutLogPage";
import { PtExpiringSubscriptionsPage } from "../features/pt/subscriptions/pages/PtExpiringSubscriptionsPage";
import { AdminLayout } from "../layouts/AdminLayout";
import { MemberLayout } from "../layouts/MemberLayout";
import { PtLayout } from "../layouts/PtLayout";
import { AuthRouteLoading, ProtectedRoute } from "./routes/ProtectedRoute";
import { PublicOnlyRoute } from "./routes/PublicOnlyRoute";
import { RoleRoute } from "./routes/RoleRoute";
import { getAuthenticatedHomePath } from "../features/auth/utils/authNavigation";
import { NotificationsPage } from "../features/notifications/pages/NotificationsPage";
import { AdminDashboardPage } from "../features/admin/statistics/pages/AdminDashboardPage";
import { AdminPtAssignmentsPage } from "../features/admin/assignments/pages/AdminPtAssignmentsPage";

function RootRedirect() {
    const { user, isRestoringSession } = useAuth();
    if (isRestoringSession) {
        return <AuthRouteLoading />;
    }
    if (user) {
        return <Navigate to={getAuthenticatedHomePath(user.role)} replace />;
    }
    return <Navigate to="/login" replace />;
}

function NotificationRedirect() {
    const { user, isRestoringSession } = useAuth();
    if (isRestoringSession) return <AuthRouteLoading />;
    if (!user) return <Navigate to="/login" replace />;
    const path = user.role === "ROLE_ADMIN" ? "/admin/notifications"
        : user.role === "ROLE_PT" ? "/pt/notifications" : "/member/notifications";
    return <Navigate to={path} replace />;
}

export function AppRouter() {
    return (
        <Routes>
            <Route element={<PublicOnlyRoute />}>
                <Route path="/register" element={<RegisterPage />} />
                <Route path="/login" element={<LoginPage />} />
            </Route>
            <Route element={<ProtectedRoute />}>
                <Route path="/exercises" element={<ExerciseLibraryPage />} />
                <Route path="/notifications" element={<NotificationRedirect />} />
                <Route element={<RoleRoute allowedRoles={["ROLE_MEMBER"]} />}>
                    <Route path="/member" element={<MemberLayout />}>
                        <Route index element={<MemberHomePage />} />
                        <Route path="profile" element={<MemberProfilePage />} />
                        <Route path="progress" element={<MemberBodyProgressPage />} />
                        <Route path="recommendations" element={<MemberRecommendationPage />} />
                        <Route path="subscription" element={<MemberSubscriptionPage />} />
                        <Route path="workout" element={<MemberWorkoutPlanPage />} />
                        <Route path="workout-log" element={<MemberWorkoutLogPage />} />
                        <Route path="exercises" element={<ExerciseLibraryPage />} />
                        <Route path="notifications" element={<NotificationsPage />} />
                    </Route>
                </Route>
                <Route element={<RoleRoute allowedRoles={["ROLE_PT"]} />}>
                    <Route path="/pt" element={<PtLayout />}>
                        <Route index element={<Navigate to="subscriptions/expiring" replace />} />
                        <Route path="subscriptions/expiring" element={<PtExpiringSubscriptionsPage />} />
                        <Route path="exercises" element={<ExerciseLibraryPage />} />
                        <Route path="notifications" element={<NotificationsPage />} />
                    </Route>
                </Route>
                <Route element={<RoleRoute allowedRoles={["ROLE_ADMIN"]} />}>
                    <Route path="/admin" element={<AdminLayout />}>
                        <Route index element={<AdminDashboardPage />} />
                        <Route path="dashboard" element={<AdminDashboardPage />} />
                        <Route path="users" element={<AdminUsersPage />} />
                        <Route path="packages" element={<AdminPackagesPage />} />
                        <Route path="subscriptions" element={<AdminSubscriptionsPage />} />
                        <Route path="subscriptions/expiring" element={<ExpiringSubscriptionsPage />} />
                        <Route path="exercises" element={<AdminExercisesPage />} />
                        <Route path="pt-assignments" element={<AdminPtAssignmentsPage />} />
                        <Route path="notifications" element={<NotificationsPage />} />
                    </Route>
                </Route>
            </Route>
            <Route path="/" element={<LandingPage />} />
            <Route path="*" element={<RootRedirect />} />
        </Routes>
    );
}
