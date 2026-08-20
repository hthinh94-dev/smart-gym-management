import { render, screen } from "@testing-library/react";
import { describe, expect, it } from "vitest";
import { RecommendationWarning } from "./RecommendationWarning";

describe("RecommendationWarning", () => {
    it("hiển thị đúng cảnh báo timeout và nguồn fallback", () => {
        render(<RecommendationWarning warningCode="AI_TIMEOUT" />);

        expect(screen.getByRole("status", { name: "Đang dùng lộ trình dự phòng an toàn" })).toHaveTextContent("AI_TIMEOUT");
        expect(screen.getByRole("status")).toHaveTextContent("FALLBACK_TEMPLATE");
        expect(screen.getByRole("status")).toHaveTextContent("Dịch vụ AI chưa phản hồi");
    });

    it("hiển thị đúng cảnh báo response không hợp lệ", () => {
        render(<RecommendationWarning warningCode="AI_RESPONSE_INVALID" />);

        expect(screen.getByRole("status", { name: "Phản hồi AI chưa đạt yêu cầu an toàn" })).toHaveTextContent("AI_RESPONSE_INVALID");
        expect(screen.getByRole("status")).toHaveTextContent("phản hồi không hợp lệ");
    });
});
