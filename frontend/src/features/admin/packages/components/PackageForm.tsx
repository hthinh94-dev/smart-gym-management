import { zodResolver } from "@hookform/resolvers/zod";
import { useEffect } from "react";
import { useForm } from "react-hook-form";
import { z } from "zod";
import type { AdminMembershipPackage, MembershipPackageInput } from "../types/adminPackage.types";

const schema = z.object({
    name: z.string().trim().min(3, "Tên gói phải có ít nhất 3 ký tự").max(100, "Tên gói tối đa 100 ký tự"),
    durationMonths: z.coerce.number().int().min(1, "Thời hạn tối thiểu là 1 tháng").max(36, "Thời hạn tối đa là 36 tháng"),
    price: z.coerce.number().finite().min(0, "Giá không được âm").max(9_999_999_999.99, "Giá vượt giới hạn").multipleOf(0.01, "Giá tối đa 2 chữ số thập phân"),
    description: z.string().trim().max(1000, "Mô tả tối đa 1000 ký tự"),
});
type Values = z.input<typeof schema>;

export function PackageForm({ current, isPending, apiError, onCancel, onSubmit }: { current?: AdminMembershipPackage; isPending: boolean; apiError?: string; onCancel: () => void; onSubmit: (input: MembershipPackageInput) => void }) {
    const form = useForm<Values>({ resolver: zodResolver(schema), defaultValues: { name: "", durationMonths: 1, price: 0, description: "" } });
    useEffect(() => { form.reset(current ? { name: current.name, durationMonths: current.durationMonths, price: current.price, description: current.description } : { name: "", durationMonths: 1, price: 0, description: "" }); }, [current, form]);
    return <form className="admin-package-form" onSubmit={form.handleSubmit((values) => onSubmit({ name: values.name.trim(), durationMonths: Number(values.durationMonths), price: Number(values.price), description: values.description.trim() }))} noValidate>
        <header><div><p>{current ? "Cập nhật gói tập" : "Tạo gói tập"}</p><h2>{current ? current.name : "Gói tập mới"}</h2></div><button className="icon-button" type="button" aria-label="Đóng biểu mẫu gói tập" onClick={onCancel}>X</button></header>
        <div className="admin-package-form-grid">
            <label>Tên gói *<input {...form.register("name")} />{form.formState.errors.name && <span>{form.formState.errors.name.message}</span>}</label>
            <label>Thời hạn (tháng) *<input type="number" min="1" max="36" {...form.register("durationMonths")} />{form.formState.errors.durationMonths && <span>{form.formState.errors.durationMonths.message}</span>}</label>
            <label>Giá (VND) *<input type="number" step="1000" {...form.register("price")} />{form.formState.errors.price && <span>{form.formState.errors.price.message}</span>}</label>
            <label className="package-description-field">Mô tả<textarea rows={4} {...form.register("description")} />{form.formState.errors.description && <span>{form.formState.errors.description.message}</span>}</label>
        </div>
        {apiError && <div className="admin-package-form-error" role="alert">{apiError}</div>}
        <footer><button className="secondary-action" type="button" onClick={onCancel} disabled={isPending}>Đóng</button><button className="primary-action" type="submit" disabled={isPending}>{isPending ? "Đang lưu" : current ? "Lưu thay đổi" : "Tạo gói tập"}</button></footer>
    </form>;
}
