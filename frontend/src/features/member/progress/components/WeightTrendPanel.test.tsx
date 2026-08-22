import { render, screen } from "@testing-library/react";
import { describe, expect, it } from "vitest";
import { WeightTrendPanel } from "./WeightTrendPanel";

describe("WeightTrendPanel", () => {
    it("hiển thị chuỗi cân nặng theo ngày", () => {
        render(<WeightTrendPanel data={[{ recordDate: "2026-08-20", weightKg: 72.2 }]} isLoading={false} />);
        expect(screen.getByRole("heading", { name: "Biến động cân nặng" })).toBeInTheDocument();
        expect(screen.getByText("20/08")).toBeInTheDocument();
        expect(screen.getByText("72.20 kg")).toBeInTheDocument();
    });
});
