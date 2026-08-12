import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import { useState } from "react";
import { createAdminPackage, deactivateAdminPackage, getAdminPackages, updateAdminPackage } from "../api/adminPackagesApi";
import { PackageForm } from "../components/PackageForm";
import { PackageTable } from "../components/PackageTable";
import { DeactivatePackageDialog } from "../components/DeactivatePackageDialog";
import type { AdminMembershipPackage, MembershipPackageInput } from "../types/adminPackage.types";
import { MembershipPackageApiError } from "../../../membership/api/membershipPackageApi";

const KEY = ["admin-packages"] as const;
function message(error: unknown) { return error instanceof MembershipPackageApiError ? `${error.errorCode} - ${error.message}` : "Không thể xử lý yêu cầu gói tập."; }
export function AdminPackagesPage() {
    const client = useQueryClient();
    const [editing, setEditing] = useState<AdminMembershipPackage>();
    const [showForm, setShowForm] = useState(false);
    const [notice, setNotice] = useState("");
    const [deactivating, setDeactivating] = useState<AdminMembershipPackage>();
    const query = useQuery({ queryKey: KEY, queryFn: getAdminPackages });
    const save = useMutation({ mutationFn: ({ item, values }: { item?: AdminMembershipPackage; values: MembershipPackageInput }) => item ? updateAdminPackage(item.id, values) : createAdminPackage(values), onSuccess: (response) => { setNotice(response.message); setShowForm(false); setEditing(undefined); void client.invalidateQueries({ queryKey: KEY }); } });
    const deactivate = useMutation({ mutationFn: deactivateAdminPackage, onSuccess: (response) => { setNotice(response.message); setDeactivating(undefined); void client.invalidateQueries({ queryKey: KEY }); } });
    const close = () => { if (!save.isPending) { save.reset(); setShowForm(false); setEditing(undefined); } };
    const closeDeactivateDialog = () => { if (!deactivate.isPending) { deactivate.reset(); setDeactivating(undefined); } };
    return <main className="admin-page admin-packages-page" id="main-content"><header className="admin-page-heading"><div><p className="page-eyebrow">Danh mục gói tập</p><h1>Quản lý gói tập</h1><p>Tạo, cập nhật và ngừng bán gói tập mà không xóa lịch sử đăng ký</p></div><button className="primary-action admin-create-package" type="button" onClick={() => { setNotice(""); save.reset(); setEditing(undefined); setShowForm(true); }}>Tạo gói tập</button></header>{notice && <div className="admin-notification admin-notification-success" role="status"><p>{notice}</p><button type="button" aria-label="Đóng thông báo" onClick={() => setNotice("")}>X</button></div>}{query.isError && <div className="admin-notification admin-notification-error" role="alert"><div><strong>Không tải được danh sách gói tập</strong><p>{message(query.error)}</p></div><button className="secondary-action" type="button" onClick={() => void query.refetch()}>Thử lại</button></div>}{!query.isError && <PackageTable items={query.data?.data ?? []} isLoading={query.isLoading} pendingId={deactivate.isPending ? deactivate.variables : undefined} onEdit={(item) => { setNotice(""); save.reset(); setEditing(item); setShowForm(true); }} onDeactivate={(item) => { deactivate.reset(); setDeactivating(item); }} />}{deactivate.isError && <div className="admin-notification admin-notification-error" role="alert"><p>{message(deactivate.error)}</p></div>}{showForm && <div className="admin-package-form-backdrop" role="presentation"><PackageForm current={editing} isPending={save.isPending} apiError={save.isError ? message(save.error) : undefined} onCancel={close} onSubmit={(values) => save.mutate({ item: editing, values })} /></div>}{deactivating && <DeactivatePackageDialog item={deactivating} isPending={deactivate.isPending} error={deactivate.isError ? message(deactivate.error) : undefined} onCancel={closeDeactivateDialog} onConfirm={() => deactivate.mutate(deactivating.id)} />}</main>;
}
