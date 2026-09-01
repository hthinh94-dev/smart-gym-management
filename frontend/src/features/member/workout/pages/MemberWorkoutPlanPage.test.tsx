import { QueryClient, QueryClientProvider } from "@tanstack/react-query";
import { render, screen } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { MemoryRouter } from "react-router-dom";
import { afterEach, describe, expect, it, vi } from "vitest";
import { httpClient } from "../../../../lib/httpClient";
import { fallbackWorkoutPlan } from "../fixtures/fallbackWorkoutPlan";
import { currentWorkoutPlan, draftWorkoutPlan } from "../test/workoutPlanTestData";
import { MemberWorkoutPlanPage } from "./MemberWorkoutPlanPage";

function renderPage(state?: unknown) {
    const client = new QueryClient({ defaultOptions: { queries: { retry: false } } });
    return render(<MemoryRouter initialEntries={[{ pathname: "/member/workout", state }]}><QueryClientProvider client={client}><MemberWorkoutPlanPage /></QueryClientProvider></MemoryRouter>);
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
        expect(dayHeadings).toEqual(["Buổi 1: Toàn thân", "Buổi 2: Thân trên", "Thực đơn chi tiết"]);
        expect(screen.getByRole("link", { name: "Xem thư viện bài tập" })).toHaveAttribute("href", "/member/exercises");
        expect(screen.getByRole("heading", { name: "Thực đơn chi tiết" })).toBeInTheDocument();
        expect(screen.getByText("Oatmeal - 80 g")).toBeInTheDocument();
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

    it("không gọi API ghi khi chỉ xem giáo án ACTIVE", async () => {
        const get = vi.spyOn(httpClient, "get").mockResolvedValue({ status: 200, data: { success: true, message: "ok", data: currentWorkoutPlan } });
        const post = vi.spyOn(httpClient, "post");
        const patch = vi.spyOn(httpClient, "patch");
        renderPage();
        await screen.findByText("Dumbbell Bench Press");
        expect(get).toHaveBeenCalledTimes(1);
        expect(post).not.toHaveBeenCalled();
        expect(patch).not.toHaveBeenCalled();
    });

    it("xác nhận trước khi hủy giáo án ACTIVE và disable khi xử lý", async () => {
        vi.spyOn(httpClient, "get").mockResolvedValue({ status: 200, data: { success: true, message: "ok", data: currentWorkoutPlan } });
        let resolvePatch: ((value: unknown) => void) | undefined;
        const patch = vi.spyOn(httpClient, "patch").mockReturnValue(new Promise((done) => { resolvePatch = done; }) as never);
        const user = userEvent.setup();
        renderPage();
        await user.click(await screen.findByRole("button", { name: "Hủy giáo án" }));
        expect(screen.getByRole("dialog")).toHaveTextContent("Nhật ký tập luyện cũ vẫn được giữ nguyên");
        const confirm = screen.getByRole("button", { name: "Xác nhận hủy" });
        await user.click(confirm);
        expect(patch).toHaveBeenCalledWith(`/member/workout-plans/${currentWorkoutPlan.workoutPlanId}/archive`);
        expect(screen.getByRole("button", { name: "Đang hủy" })).toBeDisabled();
        resolvePatch?.({ status: 200, data: { success: true, message: "Đã hủy", data: { workoutPlanId: currentWorkoutPlan.workoutPlanId, previousStatus: "ACTIVE", status: "ARCHIVED", archivedAt: "2026-08-31T10:00:00Z" } } });
        expect(await screen.findByRole("status")).toHaveTextContent("Đã hủy giáo án thành công");
    });

    it("chỉ hiển thị nút kích hoạt cho preview DRAFT và cho phép hủy dialog", async () => {
        vi.spyOn(httpClient, "get").mockResolvedValue({ status: 200, data: { success: true, message: "ok", data: currentWorkoutPlan } });
        const user = userEvent.setup();
        renderPage({ workoutPlanPreview: draftWorkoutPlan });
        expect(await screen.findByRole("button", { name: "Kích hoạt giáo án" })).toBeEnabled();
        await user.click(screen.getByRole("button", { name: "Kích hoạt giáo án" }));
        expect(screen.getByRole("dialog")).toHaveTextContent(draftWorkoutPlan.planName);
        await user.click(screen.getByRole("button", { name: "Quay lại" }));
        expect(screen.queryByRole("dialog")).not.toBeInTheDocument();
        expect(screen.queryAllByRole("button", { name: "Kích hoạt giáo án" })).toHaveLength(1);
    });

    it("render preview fallback từ router state với thiết bị và activation có sẵn", async () => {
        vi.spyOn(httpClient, "get").mockResolvedValue({ status: 200, data: { success: true, message: "ok", data: currentWorkoutPlan } });
        renderPage({ workoutPlanPreview: fallbackWorkoutPlan });
        expect(await screen.findByRole("heading", { name: "Giáo án fallback theo quy tắc" })).toBeInTheDocument();
        expect(screen.getByText(/Tạ đơn, Ghế tập/)).toBeInTheDocument();
        expect(screen.getByRole("button", { name: "Kích hoạt giáo án" })).toBeEnabled();
    });

    it("kích hoạt một lần, tải lại giáo án hiện hành và hiển thị kết quả", async () => {
        const activatedPlan = { ...currentWorkoutPlan, workoutPlanId: draftWorkoutPlan.workoutPlanId, planName: draftWorkoutPlan.planName };
        const get = vi.spyOn(httpClient, "get")
            .mockResolvedValueOnce({ status: 200, data: { success: true, message: "ok", data: currentWorkoutPlan } })
            .mockResolvedValueOnce({ status: 200, data: { success: true, message: "ok", data: activatedPlan } });
        let resolvePatch: ((value: unknown) => void) | undefined;
        const patch = vi.spyOn(httpClient, "patch").mockReturnValue(new Promise((done) => { resolvePatch = done; }) as never);
        const user = userEvent.setup();
        renderPage({ workoutPlanPreview: draftWorkoutPlan });
        await user.click(await screen.findByRole("button", { name: "Kích hoạt giáo án" }));
        const confirm = screen.getByRole("button", { name: "Xác nhận kích hoạt" });
        await user.click(confirm);
        expect(screen.getByRole("button", { name: "Đang kích hoạt" })).toBeDisabled();
        await user.click(screen.getByRole("button", { name: "Đang kích hoạt" }));
        expect(patch).toHaveBeenCalledTimes(1);
        expect(patch).toHaveBeenCalledWith(`/member/workout-plans/${draftWorkoutPlan.workoutPlanId}/activate`);
        resolvePatch?.({ status: 200, data: { success: true, message: "ok", data: { workoutPlanId: draftWorkoutPlan.workoutPlanId, previousStatus: "DRAFT", status: "ACTIVE", archivedWorkoutPlanId: currentWorkoutPlan.workoutPlanId, activatedAt: "2026-08-16T08:00:00Z" } } });
        expect(await screen.findByRole("status")).toHaveTextContent("Kích hoạt giáo án thành công");
        await vi.waitFor(() => expect(get).toHaveBeenCalledTimes(2));
        expect(screen.getByRole("heading", { name: draftWorkoutPlan.planName })).toBeInTheDocument();
        expect(screen.queryByRole("heading", { name: currentWorkoutPlan.planName })).not.toBeInTheDocument();
        expect(screen.queryByRole("dialog")).not.toBeInTheDocument();
    });

    it.each([
        ["SUB-001", "Bạn cần có gói tập ACTIVE còn hiệu lực để kích hoạt giáo án"],
        ["CON-001", "Giáo án vừa được cập nhật ở nơi khác, vui lòng tải lại dữ liệu"],
        ["VAL-001", "Chỉ giáo án DRAFT hợp lệ mới được kích hoạt"],
    ])("hiển thị lỗi activation %s", async (errorCode, message) => {
        vi.spyOn(httpClient, "get").mockResolvedValue({ status: 200, data: { success: true, message: "ok", data: currentWorkoutPlan } });
        vi.spyOn(httpClient, "patch").mockRejectedValue({ isAxiosError: true, response: { status: 400, data: { success: false, errorCode, message: "Lỗi activation" } } });
        const user = userEvent.setup();
        renderPage({ workoutPlanPreview: draftWorkoutPlan });
        await user.click(await screen.findByRole("button", { name: "Kích hoạt giáo án" }));
        await user.click(screen.getByRole("button", { name: "Xác nhận kích hoạt" }));
        expect(await screen.findByRole("alert")).toHaveTextContent(message);
    });

    it("xóa lỗi activation cũ khi đóng rồi mở lại dialog", async () => {
        vi.spyOn(httpClient, "get").mockResolvedValue({ status: 200, data: { success: true, message: "ok", data: currentWorkoutPlan } });
        vi.spyOn(httpClient, "patch").mockRejectedValue({ isAxiosError: true, response: { status: 403, data: { success: false, errorCode: "SUB-001", message: "Gói hết hạn" } } });
        const user = userEvent.setup();
        renderPage({ workoutPlanPreview: draftWorkoutPlan });

        await user.click(await screen.findByRole("button", { name: "Kích hoạt giáo án" }));
        await user.click(screen.getByRole("button", { name: "Xác nhận kích hoạt" }));
        expect(await screen.findByRole("alert")).toBeInTheDocument();
        await user.click(screen.getByRole("button", { name: "Quay lại" }));
        await user.click(screen.getByRole("button", { name: "Kích hoạt giáo án" }));

        expect(screen.queryByRole("alert")).not.toBeInTheDocument();
    });
});
