import { QueryClient, QueryClientProvider } from "@tanstack/react-query";
import { render, screen } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { afterEach, describe, expect, it, vi } from "vitest";
import { httpClient } from "../../../lib/httpClient";
import { exercise, page } from "../api/exerciseApi.test";
import { ExerciseLibraryPage } from "./ExerciseLibraryPage";

function renderPage() { const client = new QueryClient({ defaultOptions: { queries: { retry: false } } }); return render(<QueryClientProvider client={client}><ExerciseLibraryPage /></QueryClientProvider>); }
afterEach(() => vi.restoreAllMocks());
describe("ExerciseLibraryPage", () => {
    it("hiển thị loading, content và detail", async () => { let resolve: ((value: unknown) => void) | undefined; vi.spyOn(httpClient, "get").mockReturnValue(new Promise((done) => { resolve = done; }) as never); const user = userEvent.setup(); renderPage(); expect(screen.getByRole("status")).toHaveTextContent("Đang tải thư viện bài tập"); resolve?.({ status: 200, data: { success: true, message: "ok", data: page() } }); expect(await screen.findByText("Dumbbell Bench Press")).toBeInTheDocument(); await user.click(screen.getByRole("button", { name: "Xem" })); expect(screen.getByRole("dialog")).toHaveTextContent("Giữ lưng ổn định"); });
    it("hiển thị empty và error độc lập", async () => { vi.spyOn(httpClient, "get").mockResolvedValue({ status: 200, data: { success: true, message: "ok", data: page([]) } }); const first = renderPage(); expect(await screen.findByRole("heading", { name: "Không tìm thấy bài tập phù hợp" })).toBeInTheDocument(); first.unmount(); vi.restoreAllMocks(); vi.spyOn(httpClient, "get").mockRejectedValue(new Error("offline")); renderPage(); expect(await screen.findByRole("alert")).toHaveTextContent("Không thể kết nối"); });
    it("search và filter cập nhật request mà không lệch trang", async () => { const get = vi.spyOn(httpClient, "get").mockResolvedValue({ status: 200, data: { success: true, message: "ok", data: page() } }); const user = userEvent.setup(); renderPage(); await screen.findByText(exercise.name); await user.type(screen.getByLabelText("Tìm kiếm"), "bench"); await user.selectOptions(screen.getByLabelText("Độ khó"), "BEGINNER"); await vi.waitFor(() => expect(get).toHaveBeenLastCalledWith("/exercises", { params: expect.objectContaining({ page: 0, search: "bench", difficulty: "BEGINNER" }) })); });
});
