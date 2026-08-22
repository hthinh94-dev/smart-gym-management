import { QueryClient, QueryClientProvider } from "@tanstack/react-query";
import { render, screen } from "@testing-library/react";
import { describe, expect, it, vi } from "vitest";
import { MemberWorkoutLogPage } from "./MemberWorkoutLogPage";

vi.mock("../../workout/api/memberWorkoutPlanApi", () => ({
    getCurrentWorkoutPlan: vi.fn().mockResolvedValue({ workoutPlanId: 302, planName: "Giáo án ACTIVE", status: "ACTIVE", recommendationSource: "AI_GENERATED", activatedAt: "2026-08-20T01:00:00Z", workoutSchedule: [{ dayNumber: 1, dayName: "Buổi sức mạnh", exercises: [{ exerciseId: 12, workoutPlanDetailId: 1055, exerciseName: "Dumbbell Bench Press", exerciseOrder: 1, plannedSets: 4, plannedReps: 10, plannedRpe: 8, restSeconds: 90 }] }] }),
}));
vi.mock("../api/memberWorkoutLogApi", () => ({
    getWorkoutLogHistory: vi.fn().mockResolvedValue({ status: 200, message: "ok", data: { content: [], totalElements: 0, totalPages: 0, currentPage: 0, pageSize: 10 } }),
    upsertWorkoutLog: vi.fn(),
    workoutLogErrorMessage: vi.fn(() => "Không thể xử lý nhật ký tập luyện"),
    MemberWorkoutLogApiError: class extends Error {},
}));

describe("MemberWorkoutLogPage", () => {
    it("hiển thị form và trạng thái lịch sử rỗng của Member", async () => {
        const client = new QueryClient({ defaultOptions: { queries: { retry: false } } });
        render(<QueryClientProvider client={client}><MemberWorkoutLogPage /></QueryClientProvider>);
        expect(await screen.findByRole("heading", { name: "Nhật ký buổi tập" })).toBeInTheDocument();
        expect(await screen.findByText("Chưa có nhật ký trong khoảng thời gian đã chọn")).toBeInTheDocument();
        expect(screen.getByRole("option", { name: "Buổi sức mạnh · Dumbbell Bench Press" })).toBeInTheDocument();
    });
});
