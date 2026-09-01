import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import { Link, useNavigate } from "react-router-dom";
import {
    generateMemberRecommendation,
    getLatestMemberRecommendation,
    isMissingRecommendation,
    MemberRecommendationApiError,
    recommendationErrorMessage,
    RECOMMENDATION_GENERATE_TIMEOUT_MS,
    RECOMMENDATION_QUERY_KEY,
} from "../api/memberRecommendationApi";
import {
    activateWorkoutPlan,
    workoutPlanActivationErrorMessage,
} from "../../workout/api/memberWorkoutPlanApi";
import { RecommendationDisclaimer } from "../components/RecommendationDisclaimer";
import { RecommendationLoadingState } from "../components/RecommendationLoadingState";
import { RecommendationPreview } from "../components/RecommendationPreview";
import { RecommendationWarning } from "../components/RecommendationWarning";
import { toWorkoutPlanPreview } from "../types/recommendation.types";

const MISSING_FIELD_LABELS: Record<string, string> = {
    activityLevel: "mức độ vận động",
    mealsPerDay: "số bữa mỗi ngày",
};

function RecommendationEmptyState({ onGenerate, isPending }: { onGenerate: () => void; isPending: boolean }) {
    return <section className="recommendation-empty" aria-labelledby="recommendationEmptyTitle">
        <p className="page-eyebrow">Chưa có lộ trình</p>
        <h2 id="recommendationEmptyTitle">Tạo đề xuất đầu tiên của bạn</h2>
        <p>Smart Gym sẽ dùng hồ sơ đã lưu và gói tập đang hoạt động để chuẩn bị giáo án bản nháp cùng cấu trúc bữa ăn phù hợp</p>
        <div className="recommendation-prerequisites">
            <dl>
                <div><dt>Hồ sơ thể trạng và dinh dưỡng</dt><dd>Hệ thống kiểm tra độ đầy đủ khi gửi yêu cầu</dd></div>
                <div><dt>Gói tập đang hoạt động</dt><dd>Được xác minh theo ngày nghiệp vụ hiện tại</dd></div>
                <div><dt>Bài tập phù hợp</dt><dd>Được lọc theo thiết bị và giới hạn vận động</dd></div>
            </dl>
            <div>
                <Link to="/member/profile">Kiểm tra hồ sơ</Link>
                <Link to="/member/subscription">Kiểm tra gói tập</Link>
            </div>
        </div>
        <button type="button" disabled={isPending} onClick={onGenerate}>
            {isPending ? "Đang tạo đề xuất" : "Tạo đề xuất cá nhân hóa"}
        </button>
    </section>;
}

function RecommendationErrorState({ error, onRetry }: { error: unknown; onRetry: () => void }) {
    const apiError = error instanceof MemberRecommendationApiError ? error : undefined;
    const missingFields = Array.isArray(apiError?.details.missingFields)
        ? apiError.details.missingFields.filter((field): field is string => typeof field === "string")
        : [];
    return <section className="recommendation-error" role="alert">
        <div>
            <p className="page-eyebrow">{apiError?.errorCode ?? "SYS-001"}</p>
            <h2>Chưa thể tạo đề xuất</h2>
            <p>{recommendationErrorMessage(error)}</p>
            {missingFields.length > 0 && <p>Thông tin cần bổ sung: {missingFields.map((field) => MISSING_FIELD_LABELS[field] ?? field).join(", ")}</p>}
        </div>
        <div className="recommendation-error-actions">
            {apiError?.errorCode === "VAL-001" && <Link to="/member/profile">Hoàn thiện hồ sơ</Link>}
            {apiError?.errorCode === "SUB-001" && <Link to="/member/subscription">Kiểm tra gói tập</Link>}
            {!(["ACC-004", "ACC-005", "ACC-006"].includes(apiError?.errorCode ?? ""))
                && <button type="button" onClick={onRetry}>Thử lại</button>}
        </div>
    </section>;
}

export function MemberRecommendationPage() {
    const navigate = useNavigate();
    const queryClient = useQueryClient();
    const latestQuery = useQuery({
        queryKey: RECOMMENDATION_QUERY_KEY,
        queryFn: getLatestMemberRecommendation,
        retry: false,
    });
    const generateMutation = useMutation({
        mutationFn: generateMemberRecommendation,
        retry: false,
        onSuccess: (recommendation) => {
            queryClient.setQueryData(RECOMMENDATION_QUERY_KEY, recommendation);
        },
    });
    const activationMutation = useMutation({
        mutationFn: (workoutPlanId: number) => activateWorkoutPlan(workoutPlanId),
        retry: false,
        onSuccess: async () => {
            await queryClient.invalidateQueries({ queryKey: ["member-current-workout-plan"] });
            await queryClient.invalidateQueries({ queryKey: RECOMMENDATION_QUERY_KEY });
            navigate("/member/workout", {
                state: { activationSuccessMessage: "Đã chấp nhận giáo án thành công" },
            });
        },
    });
    const recommendation = generateMutation.isError
        ? undefined
        : generateMutation.data ?? latestQuery.data;
    const latestIsEmpty = latestQuery.isError && isMissingRecommendation(latestQuery.error);

    function generate() {
        if (generateMutation.isPending) return;
        generateMutation.reset();
        generateMutation.mutate();
    }

    function openWorkout() {
        if (!recommendation) return;
        navigate("/member/workout", recommendation.workoutPlanStatus === "DRAFT"
            ? { state: { workoutPlanPreview: toWorkoutPlanPreview(recommendation) } }
            : undefined);
    }

    function acceptWorkoutPlan() {
        if (!recommendation || recommendation.workoutPlanStatus !== "DRAFT" || activationMutation.isPending) return;
        activationMutation.mutate(recommendation.workoutPlanId);
    }

    return <main className="member-page recommendation-page" id="main-content">
        <header className="member-page-heading recommendation-page-heading">
            <div>
                <p className="page-eyebrow">Đề xuất cá nhân hóa</p>
                <h1>Luyện tập và dinh dưỡng phù hợp với bạn</h1>
                <p>Hệ thống kiểm soát chỉ tiêu, bài tập phù hợp và điều kiện an toàn trước khi lưu lộ trình bản nháp</p>
            </div>
            <div className="recommendation-heading-actions">
                <span className="recommendation-stage">Giáo án cá nhân hóa</span>
                {recommendation && <button type="button" disabled={generateMutation.isPending} onClick={generate}>
                    {generateMutation.isPending ? "Đang tạo đề xuất" : "Tạo đề xuất mới"}
                </button>}
            </div>
        </header>

        {latestQuery.isLoading && <RecommendationLoadingState mode="LATEST" />}
        {generateMutation.isPending && <RecommendationLoadingState timeoutSeconds={RECOMMENDATION_GENERATE_TIMEOUT_MS / 1000} />}

        {!latestQuery.isLoading && !recommendation && !generateMutation.isPending && !generateMutation.isError
            && (latestIsEmpty
                ? <RecommendationEmptyState onGenerate={generate} isPending={generateMutation.isPending} />
                : latestQuery.isError && <RecommendationErrorState error={latestQuery.error} onRetry={() => void latestQuery.refetch()} />)}

        {generateMutation.isError && !generateMutation.isPending
            && <RecommendationErrorState error={generateMutation.error} onRetry={generate} />}

        {recommendation && !generateMutation.isPending && <>
            {recommendation.recommendationSource === "FALLBACK_TEMPLATE" && recommendation.warningCode
                && <RecommendationWarning warningCode={recommendation.warningCode} />}
            <RecommendationPreview
                recommendation={recommendation}
                onOpenWorkout={openWorkout}
                onAcceptWorkoutPlan={acceptWorkoutPlan}
                isAccepting={activationMutation.isPending}
                activationError={activationMutation.isError
                    ? workoutPlanActivationErrorMessage(activationMutation.error)
                    : undefined}
            />
        </>}

        <RecommendationDisclaimer />
    </main>;
}
