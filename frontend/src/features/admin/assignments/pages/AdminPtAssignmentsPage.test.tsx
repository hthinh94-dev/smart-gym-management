import { QueryClient, QueryClientProvider } from "@tanstack/react-query";
import { render, screen } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { afterEach, describe, expect, it, vi } from "vitest";
import { httpClient } from "../../../../lib/httpClient";
import { AdminPtAssignmentsPage } from "./AdminPtAssignmentsPage";

const pt = { id: 20, fullName: "PT Local", email: "pt@test.local", role: "ROLE_PT", accountStatus: "ACTIVE", createdAt: "2026-08-20T08:00:00Z", hasActiveSubscription: false };
const member = { id: 101, fullName: "Member Local", email: "member@test.local", role: "ROLE_MEMBER", accountStatus: "ACTIVE", createdAt: "2026-08-20T08:00:00Z", hasActiveSubscription: true };
const assignment = { id: 8, ptUserId: 20, ptFullName: pt.fullName, ptEmail: pt.email, memberUserId: 101, memberFullName: member.fullName, memberEmail: member.email, active: true, assignedAt: "2026-08-29T08:00:00Z" };

function users(items: unknown[]) { return { status: 200, data: { success: true, message: "ok", data: { content: items, totalElements: items.length, totalPages: 1, currentPage: 0, pageSize: 100 } } }; }
function renderPage() { const client = new QueryClient({ defaultOptions: { queries: { retry: false }, mutations: { retry: false } } }); return render(<QueryClientProvider client={client}><AdminPtAssignmentsPage /></QueryClientProvider>); }
afterEach(() => vi.restoreAllMocks());

describe("AdminPtAssignmentsPage", () => {
    it("tải PT/Member ACTIVE và tạo assignment bằng API thật", async () => {
        vi.spyOn(httpClient, "get").mockImplementation((url, config) => {
            if (url === "/admin/pt-assignments") return Promise.resolve({ status: 200, data: { success: true, message: "ok", data: [] } });
            const role = (config?.params as { role?: string })?.role;
            return Promise.resolve(users(role === "ROLE_PT" ? [pt] : [member]));
        });
        const post = vi.spyOn(httpClient, "post").mockResolvedValue({ status: 201, data: { success: true, message: "Đã phân công", data: assignment } });
        const user = userEvent.setup();
        renderPage();

        const submit = await screen.findByRole("button", { name: "Phân công" });
        expect(submit).toBeDisabled();
        await screen.findByRole("option", { name: /PT Local/ });
        await screen.findByRole("option", { name: /Member Local/ });
        await user.selectOptions(screen.getByLabelText("Huấn luyện viên"), "20");
        await user.selectOptions(screen.getByLabelText("Hội viên"), "101");
        await user.click(submit);

        expect(post).toHaveBeenCalledWith("/admin/pt-assignments", { ptUserId: 20, memberUserId: 101 });
        expect(await screen.findByRole("status")).toHaveTextContent("Đã phân công PT thành công");
    });

    it("ngừng assignment ACTIVE", async () => {
        vi.spyOn(httpClient, "get").mockImplementation((url, config) => {
            if (url === "/admin/pt-assignments") return Promise.resolve({ status: 200, data: { success: true, message: "ok", data: [assignment] } });
            const role = (config?.params as { role?: string })?.role;
            return Promise.resolve(users(role === "ROLE_PT" ? [pt] : [member]));
        });
        const remove = vi.spyOn(httpClient, "delete").mockResolvedValue({ status: 200, data: { success: true, message: "ok", data: { ...assignment, active: false } } });
        const user = userEvent.setup();
        renderPage();

        await user.click(await screen.findByRole("button", { name: "Ngừng phân công" }));
        expect(remove).toHaveBeenCalledWith("/admin/pt-assignments/8");
        expect(await screen.findByRole("status")).toHaveTextContent("Đã ngừng phân công PT");
    });
});
