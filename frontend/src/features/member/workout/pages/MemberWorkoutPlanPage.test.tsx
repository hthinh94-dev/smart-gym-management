import { QueryClient, QueryClientProvider } from "@tanstack/react-query";
import { render, screen } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { MemoryRouter } from "react-router-dom";
import { afterEach, describe, expect, it, vi } from "vitest";
import { httpClient } from "../../../../lib/httpClient";
import { currentWorkoutPlan } from "../test/workoutPlanTestData";
import { MemberWorkoutPlanPage } from "./MemberWorkoutPlanPage";

function renderPage() {
    const client = new QueryClient({ defaultOptions: { queries: { retry: false } } });
    return render(<MemoryRouter><QueryClientProvider client={client}><MemberWorkoutPlanPage /></QueryClientProvider></MemoryRouter>);
}

afterEach(() => vi.restoreAllMocks());

describe("MemberWorkoutPlanPage", () => {
    it("hiển thị loading rồi giáo án nhiều buổi theo thứ tự response", async () => {
        let resolve: ((value: unknown) => void) | undefined;
        vi.spyOn(httpClient, "get").mockReturnValue(new Promise((done) => { resolve = done; }) as never);
        renderPage();
        expect(screen.getByRole("status")).toHaveTextContent("Đang tải giáo án hiện hành");
        resolve?.({ status: 200, data: { success: true, message: "ok", data: currentWorkoutPlan } });
        expect(await screen.findByRole("heading", { name: currentWorkoutPlan.planName })).toBeInTheDocument();
        const dayHeadings = screen.getAllByRole("heading", { level: 2 }).map((node) => node.textContent);
        expect(dayHeadings).toEqual(["Buổi 1: Toàn thân", "Buổi 2: Thân trên"]);
        expect(screen.getByRole("link", { name: "Xem thư viện bài tập" })).toHaveAttribute("href", "/exercises");
        expect(screen.queryByRole("button", { name: /kích hoạt/i })).not.toBeInTheDocument();
    });

    it("hiển thị WRK-001 như trạng thái chưa có giáo án", async () => {
        vi.spyOn(httpClient, "get").mockRejectedValue({ isAxiosError: true, response: { status: 404, data: { success: false, errorCode: "WRK-001", message: "Không tìm thấy giáo án" } } });
        renderPage();
        expect(await screen.findByRole("heading", { name: "Chưa có giáo án hiện hành" })).toBeInTheDocument();
        expect(screen.queryByRole("alert")).not.toBeInTheDocument();
    });

    it("hiển thị lỗi hệ thống và cho phép thử lại", async () => {
        const get = vi.spyOn(httpClient, "get").mockRejectedValue(new Error("offline"));
        const user = userEvent.setup();
        renderPage();
        expect(await screen.findByRole("alert")).toHaveTextContent("Không thể kết nối đến hệ thống");
        await user.click(screen.getByRole("button", { name: "Thử lại" }));
        expect(get).toHaveBeenCalledTimes(2);
    });

    it("không gọi API ghi subscription hoặc workout plan", async () => {
        const get = vi.spyOn(httpClient, "get").mockResolvedValue({ status: 200, data: { success: true, message: "ok", data: currentWorkoutPlan } });
        const post = vi.spyOn(httpClient, "post");
        const patch = vi.spyOn(httpClient, "patch");
        renderPage();
        await screen.findByText("Dumbbell Bench Press");
        expect(get).toHaveBeenCalledTimes(1);
        expect(post).not.toHaveBeenCalled();
        expect(patch).not.toHaveBeenCalled();
    });
});
