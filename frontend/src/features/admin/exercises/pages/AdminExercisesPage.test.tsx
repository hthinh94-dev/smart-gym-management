import { QueryClient, QueryClientProvider } from "@tanstack/react-query";
import { render, screen, within } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { afterEach, describe, expect, it, vi } from "vitest";
import { httpClient } from "../../../../lib/httpClient";
import { exercise, page } from "../../../exercises/api/exerciseApi.test";
import { AdminExercisesPage } from "./AdminExercisesPage";

function renderPage() { const client = new QueryClient({ defaultOptions: { queries: { retry: false } } }); return render(<QueryClientProvider client={client}><AdminExercisesPage /></QueryClientProvider>); }
afterEach(() => vi.restoreAllMocks());
describe("AdminExercisesPage", () => {
    it("hiển thị danh sách admin và mở form cập nhật", async () => { const get = vi.spyOn(httpClient, "get").mockResolvedValue({ status: 200, data: { success: true, message: "ok", data: page() } }); const user = userEvent.setup(); renderPage(); await user.click(await screen.findByRole("button", { name: "Cập nhật" })); expect(get).toHaveBeenCalledWith("/admin/exercises", { params: { page: 0, size: 10 } }); expect(screen.getByRole("heading", { name: exercise.name })).toBeInTheDocument(); expect(screen.getByLabelText("Tên bài tập *")).toHaveValue(exercise.name); });
    it("confirm trước soft delete và chống submit lặp", async () => { vi.spyOn(httpClient, "get").mockResolvedValue({ status: 200, data: { success: true, message: "ok", data: page() } }); let resolveDelete: ((value: unknown) => void) | undefined; const remove = vi.spyOn(httpClient, "delete").mockReturnValue(new Promise((done) => { resolveDelete = done; }) as never); const user = userEvent.setup(); renderPage(); await user.click(await screen.findByRole("button", { name: "Vô hiệu hóa" })); const dialog = screen.getByRole("dialog"); expect(dialog).toHaveTextContent(exercise.name); await user.click(within(dialog).getByRole("button", { name: "Xác nhận vô hiệu hóa" })); expect(remove).toHaveBeenCalledWith("/admin/exercises/1"); expect(within(dialog).getByRole("button", { name: "Đang xử lý" })).toBeDisabled(); resolveDelete?.({ status: 200, data: { success: true, message: "Đã vô hiệu hóa", data: { ...exercise, isActive: false } } }); expect(await screen.findByRole("status")).toHaveTextContent("Đã vô hiệu hóa"); expect(screen.queryByRole("dialog")).not.toBeInTheDocument(); });
    it("hiển thị trạng thái inactive và không cho vô hiệu hóa lần hai", async () => { vi.spyOn(httpClient, "get").mockResolvedValue({ status: 200, data: { success: true, message: "ok", data: page([{ ...exercise, isActive: false }]) } }); renderPage(); expect(await screen.findByText("INACTIVE")).toBeInTheDocument(); expect(screen.getByText("Đã vô hiệu hóa")).toBeInTheDocument(); expect(screen.queryByRole("button", { name: "Vô hiệu hóa" })).not.toBeInTheDocument(); });
});
