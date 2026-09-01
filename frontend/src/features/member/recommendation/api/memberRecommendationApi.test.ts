import { afterEach, describe, expect, it, vi } from "vitest";
import { httpClient } from "../../../../lib/httpClient";
import {
    generateMemberRecommendation,
    getLatestMemberRecommendation,
    isMemberRecommendation,
    RECOMMENDATION_GENERATE_TIMEOUT_MS,
} from "./memberRecommendationApi";
import type { MemberRecommendation } from "../types/recommendation.types";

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

afterEach(() => vi.restoreAllMocks());

describe("memberRecommendationApi", () => {
    it("gọi generate không truyền memberId và dùng timeout tối đa 30 giây", async () => {
        const post = vi.spyOn(httpClient, "post").mockResolvedValue({
            status: 200,
            data: { success: true, message: "Đã tạo", data: recommendation },
        });

        await expect(generateMemberRecommendation()).resolves.toEqual(recommendation);
        expect(post).toHaveBeenCalledWith(
            "/member/recommendations",
            {},
            { timeout: RECOMMENDATION_GENERATE_TIMEOUT_MS },
        );
    });

    it("gọi latest và kiểm tra đầy đủ response contract", async () => {
        const get = vi.spyOn(httpClient, "get").mockResolvedValue({
            status: 200,
            data: { success: true, message: "Đã tải", data: recommendation },
        });

        await expect(getLatestMemberRecommendation()).resolves.toEqual(recommendation);
        expect(get).toHaveBeenCalledWith("/member/recommendations/latest");
        expect(isMemberRecommendation(recommendation)).toBe(true);
    });

    it("từ chối fallback thiếu warning code", async () => {
        vi.spyOn(httpClient, "get").mockResolvedValue({
            status: 200,
            data: {
                success: true,
                message: "Fallback",
                data: { ...recommendation, recommendationSource: "FALLBACK_TEMPLATE" },
            },
        });

        await expect(getLatestMemberRecommendation()).rejects.toMatchObject({ errorCode: "SYS-001" });
    });

    it("từ chối lịch tập có exercise trùng trong cùng một ngày", () => {
        const workoutDay = recommendation.aiSuggestion.workoutSchedule[0]!;
        const duplicateExercise = workoutDay.exercises[0]!;
        expect(isMemberRecommendation({
            ...recommendation,
            aiSuggestion: {
                ...recommendation.aiSuggestion,
                workoutSchedule: [{
                    ...workoutDay,
                    exercises: [duplicateExercise, duplicateExercise],
                }],
            },
        })).toBe(false);
    });

    it("giữ error code và details từ API", async () => {
        vi.spyOn(httpClient, "post").mockRejectedValue({
            isAxiosError: true,
            response: {
                status: 400,
                data: {
                    success: false,
                    errorCode: "VAL-001",
                    message: "Hồ sơ chưa đầy đủ",
                    details: { missingFields: ["activityLevel", "mealsPerDay"] },
                },
            },
        });

        await expect(generateMemberRecommendation()).rejects.toMatchObject({
            errorCode: "VAL-001",
            status: 400,
            details: { missingFields: ["activityLevel", "mealsPerDay"] },
        });
    });

    it("phân biệt lỗi mạng với lỗi response API", async () => {
        vi.spyOn(httpClient, "get").mockRejectedValue(new Error("offline"));

        await expect(getLatestMemberRecommendation()).rejects.toEqual(expect.objectContaining({
            name: "MemberRecommendationApiError",
            errorCode: "NETWORK-001",
        }));
    });
});
