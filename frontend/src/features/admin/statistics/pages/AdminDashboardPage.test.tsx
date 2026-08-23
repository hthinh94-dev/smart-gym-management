import { QueryClient, QueryClientProvider } from "@tanstack/react-query";
import { render, screen } from "@testing-library/react";
import { describe, expect, it, vi } from "vitest";
import { AdminDashboardPage } from "./AdminDashboardPage";
import * as api from "../api/adminStatisticsApi";
const data = { totalMembers: 25, activeSubscriptions: 12, totalExercises: 40, totalConfirmedSubscriptionValue: 12500000, generatedAt: "2026-08-23T01:00:00Z" };
function renderPage() { const client = new QueryClient({ defaultOptions: { queries: { retry: false } } }); return render(<QueryClientProvider client={client}><AdminDashboardPage /></QueryClientProvider>); }
describe("AdminDashboardPage", () => { it("hiển thị dashboard khi API thành công", async () => { vi.spyOn(api, "getAdminStatistics").mockResolvedValue(data); renderPage(); expect(await screen.findByRole("heading", { name: "Dashboard quản trị" })).toBeInTheDocument(); expect(await screen.findByText("25")).toBeInTheDocument(); }); it("hiển thị lỗi và retry", async () => { vi.spyOn(api, "getAdminStatistics").mockRejectedValue(new Error("offline")); renderPage(); expect(await screen.findByRole("alert")).toHaveTextContent("Không thể tải thống kê quản trị"); expect(screen.getByRole("button", { name: "Thử lại" })).toBeInTheDocument(); }); });
