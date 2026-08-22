import { render, screen } from "@testing-library/react";
import { describe, expect, it } from "vitest";
import { WorkoutFrequencyPanel } from "./WorkoutFrequencyPanel";

describe("WorkoutFrequencyPanel", () => {
    it("hiển thị số buổi theo tuần", () => {
        render(<WorkoutFrequencyPanel data={[{ isoWeekYear: 2026, isoWeek: 34, weekStartDate: "2026-08-17", weekEndDate: "2026-08-23", trainingDays: 3 }]} isLoading={false} />);
        expect(screen.getByRole("heading", { name: "Tần suất theo tuần" })).toBeInTheDocument();
        expect(screen.getByText("3")).toBeInTheDocument();
        expect(screen.getByText("Tuần 17/08")).toBeInTheDocument();
    });

    it("hiển thị empty và error state", () => {
        const { rerender } = render(<WorkoutFrequencyPanel data={[]} isLoading={false} />);
        expect(screen.getByText("Chưa có dữ liệu tần suất tập luyện")).toBeInTheDocument();
        rerender(<WorkoutFrequencyPanel isLoading={false} error="Không thể kết nối" />);
        expect(screen.getByRole("alert")).toHaveTextContent("Không thể kết nối");
    });
});
