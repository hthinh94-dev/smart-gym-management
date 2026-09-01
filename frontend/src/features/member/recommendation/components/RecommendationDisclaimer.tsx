export function RecommendationDisclaimer() {
    return <aside className="recommendation-disclaimer" aria-labelledby="recommendationDisclaimerTitle">
        <p className="page-eyebrow">Lưu ý an toàn</p>
            <h2 id="recommendationDisclaimerTitle">Đề xuất không thay thế tư vấn chuyên môn</h2>
            <p>Giáo án và dinh dưỡng được cá nhân hóa từ thông tin bạn cung cấp nhưng chỉ mang tính hỗ trợ tham khảo</p>
            <div className="recommendation-disclaimer-list">
                <p className="recommendation-safety-callout">Để nhận được sự tư vấn chuyên nghiệp và chính xác nhất, bạn nên liên hệ PT.</p>
                <p className="recommendation-safety-callout">Dừng tập khi xuất hiện đau bất thường, chóng mặt hoặc khó thở</p>
            <p>Tham khảo bác sĩ hoặc chuyên gia dinh dưỡng khi có bệnh nền</p>
            <p>Cập nhật hồ sơ khi thể trạng, chấn thương hoặc mục tiêu thay đổi</p>
        </div>
    </aside>;
}
