import { render, screen } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { MemoryRouter, Route, Routes } from "react-router-dom";
import { describe, expect, it, vi } from "vitest";
import { QueryClient, QueryClientProvider } from "@tanstack/react-query";
import { AuthContext, type AuthContextValue } from "../features/auth/context/AuthContext";
import { PtLayout } from "./PtLayout";

describe("PtLayout", () => {
    it("chỉ hiển thị navigation theo dõi và logout về Login", async () => {
        const logout = vi.fn();
        const value: AuthContextValue = {
            user: { id: 31, fullName: "Huấn luyện viên Minh", email: "pt@smartgym.com", role: "ROLE_PT", accountStatus: "ACTIVE", createdAt: "2026-08-01T08:00:00Z" },
            isAuthenticated: true,
            isRestoringSession: false,
            login: vi.fn(),
            logout,
        };
        const user = userEvent.setup();

        const client = new QueryClient({ defaultOptions: { queries: { retry: false } } });
        render(<QueryClientProvider client={client}><AuthContext.Provider value={value}><MemoryRouter initialEntries={["/pt/subscriptions/expiring"]}><Routes>
            <Route path="/pt" element={<PtLayout />}><Route path="subscriptions/expiring" element={<p id="main-content">Danh sách PT</p>} /></Route>
            <Route path="/login" element={<p>Trang đăng nhập</p>} />
            <Route path="/" element={<p>Landing Page</p>} />
        </Routes></MemoryRouter></AuthContext.Provider></QueryClientProvider>);

        expect(screen.getByRole("link", { name: "Gói tập sắp hết hạn" })).toHaveClass("active");
        expect(screen.queryByText("Duyệt yêu cầu gói tập")).not.toBeInTheDocument();
        await user.click(screen.getByRole("button", { name: "Đăng xuất" }));
        expect(logout).toHaveBeenCalledOnce();
        expect(screen.getByText("Trang đăng nhập")).toBeInTheDocument();
    });

    it("đưa PT về Landing Page khi nhấn brand", async () => {
        const value: AuthContextValue = {
            user: { id: 31, fullName: "Huấn luyện viên Minh", email: "pt@smartgym.com", role: "ROLE_PT", accountStatus: "ACTIVE", createdAt: "2026-08-01T08:00:00Z" },
            isAuthenticated: true,
            isRestoringSession: false,
            login: vi.fn(),
            logout: vi.fn(),
        };
        const user = userEvent.setup();
        const client = new QueryClient({ defaultOptions: { queries: { retry: false } } });
        render(<QueryClientProvider client={client}><AuthContext.Provider value={value}><MemoryRouter initialEntries={["/pt/subscriptions/expiring"]}><Routes>
            <Route path="/pt" element={<PtLayout />}><Route path="subscriptions/expiring" element={<p id="main-content">Danh sách PT</p>} /></Route>
            <Route path="/" element={<p>Landing Page</p>} />
        </Routes></MemoryRouter></AuthContext.Provider></QueryClientProvider>);

        await user.click(screen.getByRole("link", { name: "Về trang chủ Smart Gym" }));

        expect(screen.getByText("Landing Page")).toBeInTheDocument();
    });
});
