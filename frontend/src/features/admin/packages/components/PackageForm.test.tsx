import { render, screen } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { describe, expect, it, vi } from "vitest";
import { PackageForm } from "./PackageForm";

describe("PackageForm", () => {
    it("matches backend name and price validation", async () => {
        const user = userEvent.setup();
        const onSubmit = vi.fn();
        render(<PackageForm isPending={false} onCancel={vi.fn()} onSubmit={onSubmit} />);

        await user.type(screen.getByLabelText("Tên gói *"), "ab");
        await user.clear(screen.getByLabelText("Giá (VND) *"));
        await user.type(screen.getByLabelText("Giá (VND) *"), "1.001");
        await user.click(screen.getByRole("button", { name: "Tạo gói tập" }));

        expect(await screen.findByText("Tên gói phải có ít nhất 3 ký tự")).toBeInTheDocument();
        expect(await screen.findByText("Giá tối đa 2 chữ số thập phân")).toBeInTheDocument();
        expect(onSubmit).not.toHaveBeenCalled();
    });

    it("prevents submit while a request is pending", () => {
        render(<PackageForm isPending onCancel={vi.fn()} onSubmit={vi.fn()} />);

        expect(screen.getByRole("button", { name: "Đang lưu" })).toBeDisabled();
        expect(screen.getByRole("button", { name: "Đóng" })).toBeDisabled();
    });
});
