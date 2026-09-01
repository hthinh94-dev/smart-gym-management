import { render, screen } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { describe, expect, it, vi } from "vitest";
import { WorkoutPlanExerciseEditDialog } from "./WorkoutPlanExerciseEditDialog";

const exercise = { exerciseId: 12, workoutPlanDetailId: 300, exerciseName: "Bench Press", exerciseOrder: 1, plannedSets: 3, plannedReps: 10, plannedRpe: 7, restSeconds: 90 };

describe("WorkoutPlanExerciseEditDialog", () => {
    it("submits edited values and disables controls while pending", async () => {
        const onConfirm = vi.fn();
        const user = userEvent.setup();
        render(<WorkoutPlanExerciseEditDialog exercise={exercise} isPending={false} onCancel={vi.fn()} onConfirm={onConfirm} />);
        await user.clear(screen.getByLabelText("Hiệp"));
        await user.type(screen.getByLabelText("Hiệp"), "4");
        await user.click(screen.getByRole("button", { name: "Lưu thay đổi" }));
        expect(onConfirm).toHaveBeenCalledWith(expect.objectContaining({ exerciseId: 12, plannedSets: 4, plannedReps: 10, restSeconds: 90 }));
        expect(screen.getByRole("heading", { name: "Bench Press" })).toBeInTheDocument();
    });

    it("shows API error and disables confirmation while pending", () => {
        render(<WorkoutPlanExerciseEditDialog exercise={exercise} isPending error="Bài tập đã có lịch sử" onCancel={vi.fn()} onConfirm={vi.fn()} />);
        expect(screen.getByRole("alert")).toHaveTextContent("Bài tập đã có lịch sử");
        expect(screen.getByRole("button", { name: "Đang lưu" })).toBeDisabled();
    });
});
