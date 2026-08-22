import { render, screen } from "@testing-library/react";
import { describe, expect, it } from "vitest";
import { ExerciseWeightPanel } from "./ExerciseWeightPanel";

describe("ExerciseWeightPanel", () => {
    it("hiển thị lịch sử mức tạ theo ngày", () => {
        render(<ExerciseWeightPanel data={{ exerciseId: 12, exerciseName: "Dumbbell Bench Press", points: [{ logDate: "2026-08-20", maxWeightUsedKg: 22.5 }] }} isLoading={false} />);
        expect(screen.getByRole("heading", { name: "Mức tạ tối đa" })).toBeInTheDocument();
        expect(screen.getByText("Dumbbell Bench Press")).toBeInTheDocument();
        expect(screen.getByText("22.5 kg")).toBeInTheDocument();
    });

    it("hiển thị empty state khi chưa có dữ liệu", () => {
        render(<ExerciseWeightPanel data={{ exerciseId: 12, exerciseName: "Bài tập cũ", points: [] }} isLoading={false} />);
        expect(screen.getByText("Bài tập này chưa có dữ liệu mức tạ")).toBeInTheDocument();
    });
});
