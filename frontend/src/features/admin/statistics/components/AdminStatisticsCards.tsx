import type { AdminStatistics } from "../types/adminStatistics.types";

const money = new Intl.NumberFormat("vi-VN", { style: "currency", currency: "VND", maximumFractionDigits: 0 });
const date = new Intl.DateTimeFormat("vi-VN", { dateStyle: "medium", timeStyle: "short" });
export function AdminStatisticsCards({ data }: { data: AdminStatistics }) { return <><div className="admin-statistics-grid"><article><span>Tổng hội viên</span><strong>{data.totalMembers.toLocaleString("vi-VN")}</strong></article><article><span>Subscription ACTIVE</span><strong>{data.activeSubscriptions.toLocaleString("vi-VN")}</strong></article><article><span>Tổng bài tập</span><strong>{data.totalExercises.toLocaleString("vi-VN")}</strong></article><article><span>Giá trị subscription đã xác nhận</span><strong>{money.format(data.totalConfirmedSubscriptionValue)}</strong></article></div><p className="admin-statistics-generated">Cập nhật lúc {date.format(new Date(data.generatedAt))}</p></>; }
