import { render, screen } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { MemoryRouter } from "react-router-dom";
import { describe, expect, it, vi } from "vitest";
import { fallbackWorkoutPlan } from "../fixtures/fallbackWorkoutPlan";
import { WorkoutPlanFallbackPreview } from "./WorkoutPlanFallbackPreview";

describe("WorkoutPlanFallbackPreview", () => {
    it("hiển thị rõ nguồn fallback, DRAFT, lịch tập và thiết bị", () => {
        render(<MemoryRouter><WorkoutPlanFallbackPreview plan={fallbackWorkoutPlan} isActivating={false} onActivate={vi.fn()} /></MemoryRouter>);
        expect(screen.getByRole("heading", { name: "Giáo án fallback theo quy tắc" })).toBeInTheDocument();
        expect(screen.getByText(/Fallback theo quy tắc/)).toBeInTheDocument();
        expect(screen.getByText("DRAFT")).toBeInTheDocument();
        expect(screen.getByText(/Tạ đơn, Ghế tập/)).toBeInTheDocument();
        expect(screen.getByText(/Máy tập/)).toBeInTheDocument();
        expect(screen.getAllByRole("heading", { level: 2 }).map((node) => node.textContent)).toEqual([
            "Giáo án fallback theo quy tắc", "Buổi 1: Toàn thân", "Buổi 2: Toàn thân", "Buổi 3: Toàn thân",
        ]);
    });

    it("tái sử dụng hành động kích hoạt và khóa nút khi đang xử lý", async () => {
        const user = userEvent.setup();
        const onActivate = vi.fn();
        const view = render(<MemoryRouter><WorkoutPlanFallbackPreview plan={fallbackWorkoutPlan} isActivating={false} onActivate={onActivate} /></MemoryRouter>);
        await user.click(screen.getByRole("button", { name: "Kích hoạt giáo án" }));
        expect(onActivate).toHaveBeenCalledTimes(1);
        view.rerender(<MemoryRouter><WorkoutPlanFallbackPreview plan={fallbackWorkoutPlan} isActivating onActivate={onActivate} /></MemoryRouter>);
        expect(screen.getByRole("button", { name: "Kích hoạt giáo án" })).toBeDisabled();
    });
});
