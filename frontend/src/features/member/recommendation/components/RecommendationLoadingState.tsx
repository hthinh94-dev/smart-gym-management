export function RecommendationLoadingState({ mode = "GENERATE" }: { mode?: "LATEST" | "GENERATE" }) {
    const isGenerate = mode === "GENERATE";
    return <section className="recommendation-loading" role="status" aria-label={isGenerate ? "Đang tạo đề xuất" : "Đang tải đề xuất mới nhất"}>
        <div>
            <p className="page-eyebrow">{isGenerate ? "Quy trình tạo đề xuất" : "Dữ liệu đã lưu"}</p>
            <h2>{isGenerate ? "Đang tạo lộ trình phù hợp với bạn" : "Đang tải đề xuất mới nhất"}</h2>
            <p>{isGenerate
                ? "Backend đang kiểm tra hồ sơ, gói tập, bài tập phù hợp và cấu trúc dinh dưỡng trong thời gian tối đa 30 giây"
                : "Smart Gym đang khôi phục lộ trình gần nhất từ hệ thống"}</p>
        </div>
        <div className="recommendation-loading-lines" aria-hidden="true">
            <span />
            <span />
            <span />
        </div>
    </section>;
}
