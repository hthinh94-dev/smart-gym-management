import { useEffect } from "react";
import type { AdminMembershipPackage } from "../types/adminPackage.types";

export function DeactivatePackageDialog({
    item,
    isPending,
    error,
    onCancel,
    onConfirm,
}: {
    item: AdminMembershipPackage;
    isPending: boolean;
    error?: string;
    onCancel: () => void;
    onConfirm: () => void;
}) {
    useEffect(() => {
        function handleKeyDown(event: KeyboardEvent) {
            if (event.key === "Escape" && !isPending) onCancel();
        }
        document.addEventListener("keydown", handleKeyDown);
        return () => document.removeEventListener("keydown", handleKeyDown);
    }, [isPending, onCancel]);

    return <div
        className="admin-dialog-backdrop"
        role="presentation"
        onMouseDown={(event) => {
            if (event.target === event.currentTarget && !isPending) onCancel();
        }}
    >
        <section
            className="admin-dialog admin-dialog-danger package-deactivate-dialog"
            role="dialog"
            aria-modal="true"
            aria-labelledby="deactivatePackageTitle"
            aria-describedby="deactivatePackageDescription"
        >
            <p className="page-eyebrow">Xác nhận thao tác</p>
            <h2 id="deactivatePackageTitle">Ngừng bán gói tập</h2>
            <p id="deactivatePackageDescription">
                Bạn có chắc muốn ngừng bán gói “{item.name}”? Các đăng ký hiện có vẫn được giữ nguyên.
            </p>
            {error && <div className="admin-dialog-error" role="alert">{error}</div>}
            <div className="admin-dialog-actions">
                <button type="button" onClick={onCancel} disabled={isPending}>Quay lại</button>
                <button type="button" className="admin-danger-action" onClick={onConfirm} disabled={isPending}>
                    {isPending ? "Đang xử lý" : "Xác nhận ngừng bán"}
                </button>
            </div>
        </section>
    </div>;
}
