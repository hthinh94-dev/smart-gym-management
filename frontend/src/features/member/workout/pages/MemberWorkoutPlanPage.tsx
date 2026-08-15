import { useQuery } from "@tanstack/react-query";
import { Link } from "react-router-dom";
import { getCurrentWorkoutPlan, MemberWorkoutPlanApiError, workoutPlanErrorMessage } from "../api/memberWorkoutPlanApi";
import { WorkoutDaySection } from "../components/WorkoutDaySection";
import { WorkoutPlanHeader } from "../components/WorkoutPlanHeader";

const CURRENT_WORKOUT_PLAN_KEY = ["member-current-workout-plan"] as const;

function isMissingWorkoutPlan(error: unknown) {
    return error instanceof MemberWorkoutPlanApiError && error.errorCode === "WRK-001";
}

export function MemberWorkoutPlanPage() {
    const query = useQuery({
        queryKey: CURRENT_WORKOUT_PLAN_KEY,
        queryFn: getCurrentWorkoutPlan,
        retry: false,
    });

    return <main className="member-page workout-page" id="main-content">
        <header className="member-page-heading">
            <div>
                <p className="page-eyebrow">Luyện tập</p>
                <h1>Giáo án của tôi</h1>
                <p>Theo dõi lịch tập hiện hành và hướng dẫn cho từng buổi tập</p>
            </div>
        </header>

        {query.isLoading && <div className="workout-state" role="status">Đang tải giáo án hiện hành</div>}
        {query.isError && isMissingWorkoutPlan(query.error) && <section className="workout-state workout-empty-state" aria-labelledby="workout-empty-title">
            <h2 id="workout-empty-title">Chưa có giáo án hiện hành</h2>
            <p>Giáo án ACTIVE của bạn sẽ hiển thị tại đây khi được thiết lập</p>
            <Link className="workout-library-link" to="/exercises">Xem thư viện bài tập</Link>
        </section>}
        {query.isError && !isMissingWorkoutPlan(query.error) && <div className="workout-state workout-error-state" role="alert">
            <p>{workoutPlanErrorMessage(query.error)}</p>
            <button type="button" onClick={() => void query.refetch()}>Thử lại</button>
        </div>}
        {query.data && <div className="workout-plan-content">
            <WorkoutPlanHeader plan={query.data} />
            {query.data.workoutSchedule.length > 0
                ? <div className="workout-schedule">{query.data.workoutSchedule.map((day) => <WorkoutDaySection key={day.dayNumber} day={day} />)}</div>
                : <section className="workout-state workout-empty-state"><h2>Giáo án chưa có buổi tập</h2><p>Thông tin buổi tập sẽ được cập nhật sau</p></section>}
        </div>}
    </main>;
}

export { CURRENT_WORKOUT_PLAN_KEY };
