import { render, screen } from "@testing-library/react";
import { describe, expect, it } from "vitest";
import { AdminStatisticsCards } from "./AdminStatisticsCards";
describe("AdminStatisticsCards", () => { it("hiển thị bốn chỉ số và tiền Việt Nam", () => { render(<AdminStatisticsCards data={{ totalMembers: 25, activeSubscriptions: 12, totalExercises: 40, totalConfirmedSubscriptionValue: 12500000, generatedAt: "2026-08-23T01:00:00Z" }} />); expect(screen.getByText("25")).toBeInTheDocument(); expect(screen.getByText((value) => value.includes("12.500.000") && value.includes("₫"))).toBeInTheDocument(); expect(screen.getByText(/Cập nhật lúc/)).toBeInTheDocument(); }); });
