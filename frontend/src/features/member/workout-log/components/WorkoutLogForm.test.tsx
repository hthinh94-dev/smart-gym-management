import { render, screen } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { describe, expect, it, vi } from "vitest";
import { WorkoutLogForm } from "./WorkoutLogForm";

const exercises = [{ exerciseId: 12, workoutPlanDetailId: 1055, exerciseName: "Dumbbell Bench Press", exerciseOrder: 1, plannedSets: 4, plannedReps: 10, plannedRpe: 8, restSeconds: 90, dayName: "Buổi sức mạnh", dayNumber: 1 }];

describe("WorkoutLogForm", () => {
    it("chặn dữ liệu vượt BR-09B", async () => {
        const onSubmit = vi.fn();
        const user = userEvent.setup();
        render(<WorkoutLogForm exercises={exercises} isSaving={false} onSubmit={onSubmit} />);
        await user.selectOptions(screen.getByLabelText("Bài tập *"), "1055");
        await user.type(screen.getByLabelText("Set thực tế *"), "11");
        await user.type(screen.getByLabelText("Reps thực tế *"), "101");
        await user.type(screen.getByLabelText("Khối lượng tạ (kg) *"), "0");
        await user.type(screen.getByLabelText("RPE thực tế *"), "11");
        await user.click(screen.getByRole("button", { name: "Lưu nhật ký" }));
        expect(await screen.findByText("Số set tối đa là 10")).toBeInTheDocument();
        expect(screen.getByText("Số reps tối đa là 100")).toBeInTheDocument();
        expect(screen.getByText("RPE tối đa là 10")).toBeInTheDocument();
        expect(onSubmit).not.toHaveBeenCalled();
    });

    it("gửi payload theo exercise detail, không nhận memberId từ form", async () => {
        const onSubmit = vi.fn();
        const user = userEvent.setup();
        render(<WorkoutLogForm exercises={exercises} isSaving={false} onSubmit={onSubmit} />);
        await user.selectOptions(screen.getByLabelText("Bài tập *"), "1055");
        await user.type(screen.getByLabelText("Set thực tế *"), "4");
        await user.type(screen.getByLabelText("Reps thực tế *"), "10");
        await user.type(screen.getByLabelText("Khối lượng tạ (kg) *"), "22.5");
        await user.type(screen.getByLabelText("RPE thực tế *"), "8");
        await user.click(screen.getByRole("button", { name: "Lưu nhật ký" }));
        expect(onSubmit).toHaveBeenCalledWith(expect.objectContaining({ exerciseId: 12, workoutPlanDetailId: 1055, actualSets: 4, actualReps: 10, weightUsedKg: 22.5, actualRpe: 8 }));
        expect(onSubmit.mock.calls[0][0]).not.toHaveProperty("memberId");
    });

    it("khóa submit khi đang lưu", () => {
        render(<WorkoutLogForm exercises={exercises} isSaving error={new Error("Đang xử lý")} onSubmit={() => undefined} />);
        expect(screen.getByRole("button", { name: "Đang lưu nhật ký" })).toBeDisabled();
    });
});
