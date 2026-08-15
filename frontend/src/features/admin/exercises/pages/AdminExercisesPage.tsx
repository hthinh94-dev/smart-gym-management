import { keepPreviousData, useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import { useEffect, useState } from "react";
import { exerciseErrorMessage } from "../../../exercises/api/exerciseApi";
import { ExerciseDetailDialog } from "../../../exercises/components/ExerciseDetailDialog";
import { ExerciseFilters } from "../../../exercises/components/ExerciseFilters";
import { ExerciseTable } from "../../../exercises/components/ExerciseTable";
import type { Exercise, ExerciseFilters as Filters, ExerciseInput } from "../../../exercises/types/exercise.types";
import { createExercise, deactivateExercise, getAdminExercises, updateExercise } from "../api/adminExercisesApi";
import { DeactivateExerciseDialog } from "../components/DeactivateExerciseDialog";
import { ExerciseForm } from "../components/ExerciseForm";

const initial: Filters = { page: 0, size: 10, search: "", muscleGroup: "", equipment: "", difficulty: "" };
export function AdminExercisesPage() {
    const client = useQueryClient(); const [filters, setFilters] = useState(initial); const [search, setSearch] = useState(""); const [selected, setSelected] = useState<Exercise>(); const [editing, setEditing] = useState<Exercise>(); const [showForm, setShowForm] = useState(false); const [deactivating, setDeactivating] = useState<Exercise>(); const [notice, setNotice] = useState("");
    useEffect(() => { const timer = window.setTimeout(() => setSearch(filters.search.trim()), 300); return () => window.clearTimeout(timer); }, [filters.search]);
    const queryFilters = { ...filters, search }; const query = useQuery({ queryKey: ["admin-exercises", queryFilters], queryFn: () => getAdminExercises(queryFilters), placeholderData: keepPreviousData, retry: false });
    const save = useMutation({ mutationFn: ({ item, input }: { item?: Exercise; input: ExerciseInput }) => item ? updateExercise(item.id, input) : createExercise(input), onSuccess: (response) => { setNotice(response.message); setShowForm(false); setEditing(undefined); void client.invalidateQueries({ queryKey: ["admin-exercises"] }); void client.invalidateQueries({ queryKey: ["exercises"] }); } });
    const deactivate = useMutation({ mutationFn: (item: Exercise) => deactivateExercise(item.id), onSuccess: (response) => { setNotice(response.message); setDeactivating(undefined); void client.invalidateQueries({ queryKey: ["admin-exercises"] }); void client.invalidateQueries({ queryKey: ["exercises"] }); } });
    const closeForm = () => { if (!save.isPending) { save.reset(); setEditing(undefined); setShowForm(false); } };
    return <main className="admin-page admin-exercises-page" id="main-content"><header className="admin-page-heading"><div><p className="page-eyebrow">Danh mục luyện tập</p><h1>Quản lý bài tập</h1><p>Tạo, cập nhật và vô hiệu hóa bài tập mà không xóa dữ liệu lịch sử</p></div><button className="primary-action" type="button" onClick={() => { setEditing(undefined); setShowForm(true); save.reset(); }}>Tạo bài tập</button></header>
        {notice && <div className="admin-notification admin-notification-success" role="status"><p>{notice}</p><button type="button" aria-label="Đóng thông báo" onClick={() => setNotice("")}>X</button></div>}
        <ExerciseFilters filters={filters} onChange={setFilters} />
        {query.isLoading && <div className="exercise-state" role="status"><h2>Đang tải danh sách bài tập</h2></div>}{query.isError && <div className="exercise-error" role="alert"><div><strong>Không tải được danh sách bài tập</strong><p>{exerciseErrorMessage(query.error)}</p></div><button type="button" onClick={() => void query.refetch()}>Thử lại</button></div>}
        {query.isSuccess && query.data.content.length === 0 && <div className="exercise-state"><h2>Chưa có bài tập phù hợp</h2><p>Hãy tạo bài tập mới hoặc thay đổi bộ lọc</p></div>}
        {query.isSuccess && query.data.content.length > 0 && <ExerciseTable items={query.data.content} showStatus onView={setSelected} onEdit={(item) => { setEditing(item); setShowForm(true); save.reset(); }} onDeactivate={(item) => { setDeactivating(item); deactivate.reset(); }} pendingId={deactivate.isPending ? deactivate.variables?.id : undefined} />}
        {query.isSuccess && <footer className="exercise-pagination"><p>Trang <strong>{query.data.currentPage + 1}</strong> / <strong>{Math.max(query.data.totalPages, 1)}</strong></p><div><button type="button" disabled={filters.page === 0 || query.isFetching} onClick={() => setFilters((value) => ({ ...value, page: value.page - 1 }))}>Trước</button><button type="button" disabled={filters.page + 1 >= query.data.totalPages || query.isFetching} onClick={() => setFilters((value) => ({ ...value, page: value.page + 1 }))}>Sau</button></div></footer>}
        {selected && <ExerciseDetailDialog item={selected} onClose={() => setSelected(undefined)} />}
        {showForm && <div className="exercise-form-backdrop" role="presentation"><ExerciseForm current={editing} isPending={save.isPending} apiError={save.isError ? exerciseErrorMessage(save.error) : undefined} onCancel={closeForm} onSubmit={(input) => save.mutate({ item: editing, input })} /></div>}
        {deactivating && <DeactivateExerciseDialog item={deactivating} isPending={deactivate.isPending} error={deactivate.isError ? exerciseErrorMessage(deactivate.error) : undefined} onCancel={() => { if (!deactivate.isPending) { deactivate.reset(); setDeactivating(undefined); } }} onConfirm={() => deactivate.mutate(deactivating)} />}
    </main>;
}
