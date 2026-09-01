import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import { useState } from "react";
import { getAdminUsers } from "../../api/adminUsersApi";
import { createPtAssignment, deactivatePtAssignment, getPtAssignments, ptAssignmentErrorMessage } from "../api/ptAssignmentsApi";

const ASSIGNMENTS_KEY = ["admin-pt-assignments"] as const;

export function AdminPtAssignmentsPage() {
    const client = useQueryClient();
    const [ptUserId, setPtUserId] = useState("");
    const [memberUserId, setMemberUserId] = useState("");
    const [notice, setNotice] = useState("");
    const assignments = useQuery({ queryKey: ASSIGNMENTS_KEY, queryFn: getPtAssignments, retry: false });
    const ptUsers = useQuery({
        queryKey: ["admin-users", "assignment", "ROLE_PT"],
        queryFn: () => getAdminUsers({ page: 0, size: 100, role: "ROLE_PT", status: "ACTIVE", search: "" }),
        retry: false,
    });
    const members = useQuery({
        queryKey: ["admin-users", "assignment", "ROLE_MEMBER"],
        queryFn: () => getAdminUsers({ page: 0, size: 100, role: "ROLE_MEMBER", status: "ACTIVE", search: "" }),
        retry: false,
    });
    const createMutation = useMutation({
        mutationFn: () => createPtAssignment(Number(ptUserId), Number(memberUserId)),
        onSuccess: async () => {
            setNotice("Đã phân công PT thành công");
            setMemberUserId("");
            await client.invalidateQueries({ queryKey: ASSIGNMENTS_KEY });
        },
    });
    const deactivateMutation = useMutation({
        mutationFn: deactivatePtAssignment,
        onSuccess: async () => {
            setNotice("Đã ngừng phân công PT");
            await client.invalidateQueries({ queryKey: ASSIGNMENTS_KEY });
        },
    });
    const loading = assignments.isLoading || ptUsers.isLoading || members.isLoading;
    const error = assignments.error ?? ptUsers.error ?? members.error;
    const mutationError = createMutation.error ?? deactivateMutation.error;
    const canSubmit = ptUserId !== "" && memberUserId !== "" && !createMutation.isPending;

    return <main className="admin-page admin-assignments-page" id="main-content">
        <header className="admin-page-heading"><div><p className="page-eyebrow">Huấn luyện viên</p><h1>Phân công PT</h1><p>Quản lý quan hệ phụ trách giữa PT và hội viên</p></div><div className="result-count"><strong>{assignments.data?.filter((item) => item.active).length ?? 0}</strong><span>Đang hoạt động</span></div></header>
        {notice && <div className="admin-notification admin-notification-success" role="status"><p>{notice}</p><button type="button" aria-label="Đóng thông báo" onClick={() => setNotice("")}>×</button></div>}
        {(error || mutationError) && <div className="admin-notification admin-notification-error" role="alert"><p>{ptAssignmentErrorMessage(error ?? mutationError)}</p>{error && <button type="button" onClick={() => void assignments.refetch()}>Thử lại</button>}</div>}
        <section className="assignment-toolbar" aria-label="Tạo phân công PT">
            <label>Huấn luyện viên<select value={ptUserId} disabled={loading || createMutation.isPending} onChange={(event) => setPtUserId(event.target.value)}><option value="">Chọn PT</option>{ptUsers.data?.data.content.map((user) => <option key={user.id} value={user.id}>{user.fullName} · {user.email}</option>)}</select></label>
            <label>Hội viên<select value={memberUserId} disabled={loading || createMutation.isPending} onChange={(event) => setMemberUserId(event.target.value)}><option value="">Chọn hội viên</option>{members.data?.data.content.map((user) => <option key={user.id} value={user.id}>{user.fullName} · {user.email}</option>)}</select></label>
            <button type="button" disabled={!canSubmit} onClick={() => createMutation.mutate()}>{createMutation.isPending ? "Đang phân công" : "Phân công"}</button>
        </section>
        {loading && <div className="admin-table-state" role="status">Đang tải dữ liệu phân công</div>}
        {assignments.isSuccess && assignments.data.length === 0 && <div className="admin-table-state"><h2>Chưa có phân công</h2><p>Chọn PT và hội viên để tạo phân công đầu tiên</p></div>}
        {assignments.data && assignments.data.length > 0 && <div className="admin-table-shell"><table><thead><tr><th>PT</th><th>Hội viên</th><th>Ngày phân công</th><th>Trạng thái</th><th>Thao tác</th></tr></thead><tbody>{assignments.data.map((item) => <tr key={item.id}><td><strong>{item.ptFullName}</strong><span>{item.ptEmail}</span></td><td><strong>{item.memberFullName}</strong><span>{item.memberEmail}</span></td><td>{new Intl.DateTimeFormat("vi-VN").format(new Date(item.assignedAt))}</td><td><span className={`assignment-status ${item.active ? "active" : "inactive"}`}>{item.active ? "ACTIVE" : "INACTIVE"}</span></td><td>{item.active ? <button type="button" disabled={deactivateMutation.isPending} onClick={() => deactivateMutation.mutate(item.id)}>{deactivateMutation.isPending && deactivateMutation.variables === item.id ? "Đang xử lý" : "Ngừng phân công"}</button> : <span className="action-unavailable">Đã kết thúc</span>}</td></tr>)}</tbody></table></div>}
    </main>;
}

export { ASSIGNMENTS_KEY };
