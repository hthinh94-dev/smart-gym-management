import { render, screen } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { describe, expect, it, vi } from "vitest";
import { ExerciseForm } from "./ExerciseForm";

describe("ExerciseForm", () => {
    it("validate trường bắt buộc", async () => { const user = userEvent.setup(); const submit = vi.fn(); render(<ExerciseForm isPending={false} onCancel={vi.fn()} onSubmit={submit} />); await user.click(screen.getByRole("button", { name: "Tạo bài tập" })); expect(await screen.findByText("Tên bài tập phải có ít nhất 2 ký tự")).toBeInTheDocument(); expect(screen.getByText("Chọn ít nhất một vùng cơ thể")).toBeInTheDocument(); expect(submit).not.toHaveBeenCalled(); });
    it("cho phép equipment rỗng và không gửi isActive", async () => { const user = userEvent.setup(); const submit = vi.fn(); render(<ExerciseForm isPending={false} onCancel={vi.fn()} onSubmit={submit} />); await user.type(screen.getByLabelText("Tên bài tập *"), "Push Up"); await user.click(screen.getByLabelText("Thân trên")); await user.type(screen.getByLabelText("Hướng dẫn thực hiện *"), "Giữ thân người thẳng và hạ ngực có kiểm soát"); await user.click(screen.getByRole("button", { name: "Tạo bài tập" })); expect(submit).toHaveBeenCalledWith(expect.objectContaining({ equipmentRequired: [] })); expect(submit.mock.calls[0][0]).not.toHaveProperty("isActive"); });
    it("khóa submit và đóng khi đang xử lý", () => { render(<ExerciseForm isPending onCancel={vi.fn()} onSubmit={vi.fn()} />); expect(screen.getByRole("button", { name: "Đang lưu" })).toBeDisabled(); expect(screen.getByRole("button", { name: "Quay lại" })).toBeDisabled(); });
});
