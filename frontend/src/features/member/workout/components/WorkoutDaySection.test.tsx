import { render, screen } from "@testing-library/react";
import { describe, expect, it } from "vitest";
import { currentWorkoutPlan } from "../test/workoutPlanTestData";
import { WorkoutDaySection } from "./WorkoutDaySection";

describe("WorkoutDaySection", () => {
    it("hiển thị đúng thứ tự bài tập, thông số và ghi chú", () => {
        render(<WorkoutDaySection day={currentWorkoutPlan.workoutSchedule[0]} />);
        const names = screen.getAllByRole("strong").map((node) => node.textContent);
        expect(names).toEqual(["Dumbbell Bench Press", "Goblet Squat"]);
        expect(screen.getByText("Sức mạnh nền tảng")).toBeInTheDocument();
        expect(screen.getByText("Kiểm soát tốc độ hạ tạ")).toBeInTheDocument();
        expect(screen.getAllByText("4")[0]).toBeInTheDocument();
        expect(screen.getByText("90 giây")).toBeInTheDocument();
    });

    it("hiển thị trạng thái buổi chưa có bài tập", () => {
        render(<WorkoutDaySection day={{ dayNumber: 3, dayName: "Buổi phục hồi", exercises: [] }} />);
        expect(screen.getByText("Buổi này chưa có bài tập")).toBeInTheDocument();
    });
});
