import { render, screen } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { describe, expect, it, vi } from "vitest";
import { draftWorkoutPlan } from "../test/workoutPlanTestData";
import { ActivateWorkoutPlanDialog } from "./ActivateWorkoutPlanDialog";

describe("ActivateWorkoutPlanDialog", () => {
    it("hiển thị tên giáo án và cho phép đóng bằng Quay lại hoặc Escape", async () => {
        const user = userEvent.setup();
        const onCancel = vi.fn();
        const first = render(<ActivateWorkoutPlanDialog plan={draftWorkoutPlan} isPending={false} onCancel={onCancel} onConfirm={vi.fn()} />);
        expect(screen.getByRole("dialog")).toHaveTextContent("Upper Lower 4 buổi");
        await user.click(screen.getByRole("button", { name: "Quay lại" }));
        expect(onCancel).toHaveBeenCalledTimes(1);
        first.unmount();
        render(<ActivateWorkoutPlanDialog plan={draftWorkoutPlan} isPending={false} onCancel={onCancel} onConfirm={vi.fn()} />);
        await user.keyboard("{Escape}");
        expect(onCancel).toHaveBeenCalledTimes(2);
    });

    it("khóa confirm và đóng dialog khi request đang chạy", async () => {
        const user = userEvent.setup();
        const onCancel = vi.fn();
        render(<ActivateWorkoutPlanDialog plan={draftWorkoutPlan} isPending onCancel={onCancel} onConfirm={vi.fn()} />);
        expect(screen.getByRole("button", { name: "Đang kích hoạt" })).toBeDisabled();
        await user.keyboard("{Escape}");
        expect(onCancel).not.toHaveBeenCalled();
    });
});
