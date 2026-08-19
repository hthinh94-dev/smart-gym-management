import { useEffect, useState } from "react";

export function RecommendationLoadingState({ mode = "GENERATE", timeoutSeconds = 30 }: { mode?: "LATEST" | "GENERATE"; timeoutSeconds?: number }) {
    const isGenerate = mode === "GENERATE";
    const [remainingSeconds, setRemainingSeconds] = useState(timeoutSeconds);

    useEffect(() => {
        if (!isGenerate) return;
        const timer = window.setInterval(() => {
            setRemainingSeconds((current) => Math.max(0, current - 1));
        }, 1000);
        return () => window.clearInterval(timer);
    }, [isGenerate, timeoutSeconds]);

    return <section className="recommendation-loading" role="status" aria-label={isGenerate ? "Đang tạo đề xuất" : "Đang tải đề xuất mới nhất"}>
        <div>
            <p className="page-eyebrow">{isGenerate ? "Quy trình tạo đề xuất" : "Dữ liệu đã lưu"}</p>
            <h2>{isGenerate ? "Đang tạo lộ trình phù hợp với bạn" : "Đang tải đề xuất mới nhất"}</h2>
            <p>{isGenerate
                ? `Hệ thống đang kiểm tra hồ sơ, gói tập, bài tập phù hợp và cấu trúc dinh dưỡng, còn khoảng ${remainingSeconds} giây`
                : "Smart Gym đang khôi phục lộ trình gần nhất từ hệ thống"}</p>
        </div>
        <div className="recommendation-loading-lines" aria-hidden="true">
            <span />
            <span />
            <span />
        </div>
    </section>;
}
