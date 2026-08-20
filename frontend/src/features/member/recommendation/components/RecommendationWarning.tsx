import type { RecommendationWarningCode } from "../types/recommendation.types";

const WARNING_COPY: Record<RecommendationWarningCode, { title: string; description: string }> = {
    AI_TIMEOUT: {
        title: "Đang dùng lộ trình dự phòng an toàn",
        description: "Dịch vụ AI chưa phản hồi trong thời gian cho phép nên Smart Gym đã dùng mẫu được backend lọc theo hồ sơ của bạn",
    },
    AI_RESPONSE_INVALID: {
        title: "Phản hồi AI chưa đạt yêu cầu an toàn",
        description: "Hệ thống đã loại bỏ phản hồi không hợp lệ và thay bằng lộ trình dự phòng đã được kiểm tra",
    },
};

export function RecommendationWarning({ warningCode }: { warningCode: RecommendationWarningCode }) {
    const copy = WARNING_COPY[warningCode];
    return <section className="recommendation-warning" role="status" aria-labelledby="recommendationWarningTitle">
        <div>
            <p className="page-eyebrow">{warningCode}</p>
            <h2 id="recommendationWarningTitle">{copy.title}</h2>
            <p>{copy.description}</p>
        </div>
        <span>FALLBACK_TEMPLATE · Mẫu dự phòng</span>
    </section>;
}
