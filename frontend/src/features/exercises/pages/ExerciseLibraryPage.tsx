import { keepPreviousData, useQuery } from "@tanstack/react-query";
import { useEffect, useState } from "react";
import { exerciseErrorMessage, getExercises } from "../api/exerciseApi";
import { ExerciseDetailDialog } from "../components/ExerciseDetailDialog";
import { ExerciseFilters } from "../components/ExerciseFilters";
import { ExerciseTable } from "../components/ExerciseTable";
import type { Exercise, ExerciseFilters as Filters } from "../types/exercise.types";

const initial: Filters = { page: 0, size: 10, search: "", muscleGroup: "", equipment: "", difficulty: "" };
export function ExerciseLibraryPage() {
    const [filters, setFilters] = useState(initial); const [debouncedSearch, setDebouncedSearch] = useState(""); const [selected, setSelected] = useState<Exercise>();
    useEffect(() => { const timer = window.setTimeout(() => setDebouncedSearch(filters.search.trim()), 300); return () => window.clearTimeout(timer); }, [filters.search]);
    const queryFilters = { ...filters, search: debouncedSearch };
    const query = useQuery({ queryKey: ["exercises", queryFilters], queryFn: () => getExercises(queryFilters), placeholderData: keepPreviousData, retry: false });
    return <main className="exercise-library-page" id="main-content"><header className="exercise-page-heading"><div><p className="page-eyebrow">Thư viện luyện tập</p><h1>Thư viện bài tập</h1><p>Tìm bài tập theo nhóm cơ, thiết bị và mức độ phù hợp</p></div><div className="result-count"><strong>{query.data?.totalElements ?? 0}</strong><span>Bài tập đang hoạt động</span></div></header>
        <ExerciseFilters filters={filters} onChange={setFilters} />
        {query.isLoading && <div className="exercise-state" role="status"><h2>Đang tải thư viện bài tập</h2><p>Dữ liệu đang được đồng bộ từ hệ thống</p></div>}
        {query.isError && <div className="exercise-error" role="alert"><div><strong>Không tải được thư viện bài tập</strong><p>{exerciseErrorMessage(query.error)}</p></div><button type="button" onClick={() => void query.refetch()}>Thử lại</button></div>}
        {query.isSuccess && query.data.content.length === 0 && <div className="exercise-state"><h2>Không tìm thấy bài tập phù hợp</h2><p>Hãy thay đổi từ khóa hoặc bộ lọc đang chọn</p></div>}
        {query.isSuccess && query.data.content.length > 0 && <ExerciseTable items={query.data.content} onView={setSelected} />}
        {query.isSuccess && <footer className="exercise-pagination"><p>Trang <strong>{query.data.currentPage + 1}</strong> / <strong>{Math.max(query.data.totalPages, 1)}</strong></p><div><button type="button" disabled={filters.page === 0 || query.isFetching} onClick={() => setFilters((value) => ({ ...value, page: value.page - 1 }))}>Trước</button><button type="button" disabled={filters.page + 1 >= query.data.totalPages || query.isFetching} onClick={() => setFilters((value) => ({ ...value, page: value.page + 1 }))}>Sau</button></div></footer>}
        {selected && <ExerciseDetailDialog item={selected} onClose={() => setSelected(undefined)} />}
    </main>;
}
