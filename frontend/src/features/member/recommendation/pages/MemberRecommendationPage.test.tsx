import { QueryClient, QueryClientProvider } from "@tanstack/react-query";
import { render, screen } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { useLocation } from "react-router-dom";
import { MemoryRouter, Route, Routes } from "react-router-dom";
import { afterEach, describe, expect, it, vi } from "vitest";
import {
    generateMemberRecommendation,
    getLatestMemberRecommendation,
    MemberRecommendationApiError,
} from "../api/memberRecommendationApi";
import { activateWorkoutPlan } from "../../workout/api/memberWorkoutPlanApi";
import type { MemberRecommendation } from "../types/recommendation.types";
import { MemberRecommendationPage } from "./MemberRecommendationPage";

vi.mock("../api/memberRecommendationApi", async (importOriginal) => {
    const original = await importOriginal<typeof import("../api/memberRecommendationApi")>();
    return {
        ...original,
        generateMemberRecommendation: vi.fn(),
        getLatestMemberRecommendation: vi.fn(),
    };
});

vi.mock("../../workout/api/memberWorkoutPlanApi", async (importOriginal) => {
    const original = await importOriginal<typeof import("../../workout/api/memberWorkoutPlanApi")>();
    return {
        ...original,
        activateWorkoutPlan: vi.fn(),
    };
});

const recommendation: MemberRecommendation = {
    recommendationId: 201,
    workoutPlanId: 301,
    workoutPlanStatus: "DRAFT",
    recommendationSource: "AI_GENERATED",
    generatedAt: "2026-08-17T08:00:00Z",
    calculatedTargets: {
        bmi: 23.67,
        bmr: 1683.75,
        tdee: 2609.81,
        dailyCaloriesKcal: 2909.81,
        proteinGrams: 159.5,
        fatGrams: 80.83,
        carbGrams: 386.09,
    },
    aiSuggestion: {
        splitModel: "Push Pull Legs",
        explanation: "Lộ trình phù hợp với bốn buổi tập mỗi tuần",
        workoutSchedule: [{
            dayNumber: 1,
            dayName: "Buổi 1: Đẩy",
            recoveryDaysBeforeNext: 2,
            exercises: [{
                exerciseId: 12,
                exerciseName: "Dumbbell Bench Press",
                plannedSets: 4,
                plannedReps: 10,
                plannedRpe: 8,
                restSeconds: 90,
                notes: "Kiểm soát tốc độ hạ tạ",
            }],
        }],
        nutritionPlan: {
            mealStructure: [{
                mealName: "Bữa sáng",
                timeSuggest: "07:00",
                foods: ["Trứng gà", "Yến mạch"],
                description: "Bữa sáng cân bằng năng lượng",
            }],
        },
    },
};

function WorkoutTarget() {
    const location = useLocation();
    const state = location.state as { workoutPlanPreview?: { workoutPlanId?: number; status?: string } } | null;
    return <div>
        <h1>Trang giáo án</h1>
        <span>{state?.workoutPlanPreview?.workoutPlanId}</span>
        <span>{state?.workoutPlanPreview?.status}</span>
    </div>;
}

function renderPage() {
    const client = new QueryClient({
        defaultOptions: {
            queries: { retry: false },
            mutations: { retry: false },
        },
    });
    return render(<QueryClientProvider client={client}>
        <MemoryRouter initialEntries={["/member/recommendations"]}>
            <Routes>
                <Route path="/member/recommendations" element={<MemberRecommendationPage />} />
                <Route path="/member/workout" element={<WorkoutTarget />} />
            </Routes>
        </MemoryRouter>
    </QueryClientProvider>);
}

afterEach(() => {
    vi.clearAllMocks();
});

describe("MemberRecommendationPage", () => {
    it("tải latest và hiển thị targets, workout cùng nutrition từ API", async () => {
        vi.mocked(getLatestMemberRecommendation).mockResolvedValue(recommendation);
        renderPage();

        expect(screen.getByRole("status", { name: "Đang tải đề xuất mới nhất" })).toBeInTheDocument();
        expect(await screen.findByRole("heading", { name: "Push Pull Legs" })).toBeInTheDocument();
        expect(screen.getByText("2909.81")).toBeInTheDocument();
        expect(screen.getByText("Dumbbell Bench Press")).toBeInTheDocument();
        expect(screen.getByRole("heading", { name: "Bữa sáng" })).toBeInTheDocument();
        expect(generateMemberRecommendation).not.toHaveBeenCalled();
    });

    it("cho phép tạo khi chưa có latest và chống submit lặp", async () => {
        vi.mocked(getLatestMemberRecommendation).mockRejectedValue(
            new MemberRecommendationApiError("REC-001", "Chưa có đề xuất", {}, 404),
        );
        vi.mocked(generateMemberRecommendation).mockImplementation(() => new Promise<MemberRecommendation>(() => undefined));
        const user = userEvent.setup();
        renderPage();

        const generateButton = await screen.findByRole("button", { name: "Tạo đề xuất cá nhân hóa" });
        await user.click(generateButton);

        expect(screen.getByRole("status", { name: "Đang tạo đề xuất" })).toBeInTheDocument();
        expect(generateMemberRecommendation).toHaveBeenCalledTimes(1);
        expect(screen.queryByRole("button", { name: "Tạo đề xuất cá nhân hóa" })).not.toBeInTheDocument();
    });

    it("giữ loading có ngân sách tối đa 30 giây khi generate", async () => {
        vi.mocked(getLatestMemberRecommendation).mockRejectedValue(
            new MemberRecommendationApiError("WRK-001", "Chưa có đề xuất", {}, 404),
        );
        vi.mocked(generateMemberRecommendation).mockImplementation(() => new Promise<MemberRecommendation>(() => undefined));
        const user = userEvent.setup();
        renderPage();

        await user.click(await screen.findByRole("button", { name: "Tạo đề xuất cá nhân hóa" }));
        expect(screen.getByRole("status", { name: "Đang tạo đề xuất" })).toHaveTextContent("còn khoảng 30 giây");
    });

    it("hiển thị preview sau khi generate thành công", async () => {
        vi.mocked(getLatestMemberRecommendation).mockRejectedValue(
            new MemberRecommendationApiError("WRK-001", "Chưa có đề xuất", {}, 404),
        );
        vi.mocked(generateMemberRecommendation).mockResolvedValue(recommendation);
        const user = userEvent.setup();
        renderPage();

        await user.click(await screen.findByRole("button", { name: "Tạo đề xuất cá nhân hóa" }));
        expect(await screen.findByRole("heading", { name: "Push Pull Legs" })).toBeInTheDocument();
        expect(screen.getByRole("button", { name: "Xem và kích hoạt giáo án" })).toBeEnabled();
    });

    it("hiển thị fallback warning đúng mã", async () => {
        vi.mocked(getLatestMemberRecommendation).mockResolvedValue({
            ...recommendation,
            recommendationSource: "FALLBACK_TEMPLATE",
            warningCode: "AI_RESPONSE_INVALID",
        });
        renderPage();

        expect(await screen.findByRole("status", { name: "Phản hồi AI chưa đạt yêu cầu an toàn" })).toHaveTextContent("AI_RESPONSE_INVALID");
        expect(screen.getAllByText(/FALLBACK_TEMPLATE/).length).toBeGreaterThan(0);
    });

    it("hiển thị lỗi hồ sơ và giữ lối sang trang cập nhật hồ sơ", async () => {
        vi.mocked(getLatestMemberRecommendation).mockRejectedValue(
            new MemberRecommendationApiError("REC-001", "Chưa có đề xuất", {}, 404),
        );
        vi.mocked(generateMemberRecommendation).mockRejectedValue(
            new MemberRecommendationApiError("VAL-001", "Hồ sơ chưa đủ", {
                missingFields: ["activityLevel", "mealsPerDay"],
            }, 400),
        );
        const user = userEvent.setup();
        renderPage();

        await user.click(await screen.findByRole("button", { name: "Tạo đề xuất cá nhân hóa" }));
        expect(await screen.findByRole("alert")).toHaveTextContent("mức độ vận động, số bữa mỗi ngày");
        expect(screen.getByRole("link", { name: "Hoàn thiện hồ sơ" })).toHaveAttribute("href", "/member/profile");
    });

    it("hiển thị AI-001 rõ ràng và không mở luồng kích hoạt", async () => {
        vi.mocked(getLatestMemberRecommendation).mockRejectedValue(
            new MemberRecommendationApiError("REC-001", "Chưa có đề xuất", {}, 404),
        );
        vi.mocked(generateMemberRecommendation).mockRejectedValue(
            new MemberRecommendationApiError("AI-001", "Không thể tạo lộ trình", {
                recommendationPersisted: false,
                retryable: true,
            }, 502),
        );
        const user = userEvent.setup();
        renderPage();

        await user.click(await screen.findByRole("button", { name: "Tạo đề xuất cá nhân hóa" }));

        expect(await screen.findByRole("alert")).toHaveTextContent(
            "Không thể tạo lộ trình an toàn tại thời điểm hiện tại",
        );
        expect(screen.queryByRole("button", { name: "Xem và kích hoạt giáo án" })).not.toBeInTheDocument();
    });

    it("ẩn preview cũ và khóa Activate khi lần generate mới thất bại", async () => {
        vi.mocked(getLatestMemberRecommendation).mockResolvedValue(recommendation);
        vi.mocked(generateMemberRecommendation).mockRejectedValue(
            new MemberRecommendationApiError("AI-001", "Không thể tạo lộ trình", {}, 502),
        );
        const user = userEvent.setup();
        renderPage();

        await user.click(await screen.findByRole("button", { name: "Tạo đề xuất mới" }));
        expect(await screen.findByRole("alert")).toBeInTheDocument();
        expect(screen.queryByRole("button", { name: "Xem và kích hoạt giáo án" })).not.toBeInTheDocument();
        expect(screen.queryByRole("heading", { name: "Push Pull Legs" })).not.toBeInTheDocument();
    });

    it("chuyển DRAFT sang trang Workout để Member tự kích hoạt", async () => {
        vi.mocked(getLatestMemberRecommendation).mockResolvedValue(recommendation);
        const user = userEvent.setup();
        renderPage();

        await user.click(await screen.findByRole("button", { name: "Xem và kích hoạt giáo án" }));
        expect(screen.getByRole("heading", { name: "Trang giáo án" })).toBeInTheDocument();
        expect(screen.getByText("301")).toBeInTheDocument();
        expect(screen.getByText("DRAFT")).toBeInTheDocument();
    });

    it("chấp nhận DRAFT qua API hiện có rồi chuyển đến Giáo án của tôi", async () => {
        vi.mocked(getLatestMemberRecommendation).mockResolvedValue(recommendation);
        vi.mocked(activateWorkoutPlan).mockResolvedValue({
            workoutPlanId: recommendation.workoutPlanId,
            previousStatus: "DRAFT",
            status: "ACTIVE",
            archivedWorkoutPlanId: null,
            activatedAt: "2026-08-19T08:00:00Z",
        });
        const user = userEvent.setup();
        renderPage();

        await user.click(await screen.findByRole("button", { name: "Chấp nhận giáo án" }));
        expect(activateWorkoutPlan).toHaveBeenCalledWith(recommendation.workoutPlanId);
        expect(await screen.findByRole("heading", { name: "Trang giáo án" })).toBeInTheDocument();
    });

    it("giữ nguyên Recommendation khi activation thất bại", async () => {
        vi.mocked(getLatestMemberRecommendation).mockResolvedValue(recommendation);
        vi.mocked(activateWorkoutPlan).mockRejectedValue(new Error("SUB-001"));
        const user = userEvent.setup();
        renderPage();

        await user.click(await screen.findByRole("button", { name: "Chấp nhận giáo án" }));
        expect(await screen.findByRole("alert")).toHaveTextContent("Không thể kích hoạt giáo án lúc này");
        expect(screen.getByRole("heading", { name: "Push Pull Legs" })).toBeInTheDocument();
    });

    it("luôn hiển thị medical disclaimer", async () => {
        vi.mocked(getLatestMemberRecommendation).mockResolvedValue(recommendation);
        renderPage();

        expect(await screen.findByRole("complementary", { name: "Đề xuất không thay thế tư vấn chuyên môn" })).toBeInTheDocument();
        expect(screen.getByText("Để nhận được sự tư vấn chuyên nghiệp và chính xác nhất, bạn nên liên hệ PT.")).toBeInTheDocument();
    });
});
