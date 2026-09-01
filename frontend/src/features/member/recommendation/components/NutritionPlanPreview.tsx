import { cleanRecommendationText, type NutritionMealSuggestion } from "../types/recommendation.types";

export function NutritionPlanPreview({ meals }: { meals: NutritionMealSuggestion[] }) {
    return <section className="recommendation-nutrition" aria-labelledby="nutritionPreviewTitle">
        <header>
            <div>
                <p className="page-eyebrow">Dinh dưỡng trong ngày</p>
                <h2 id="nutritionPreviewTitle">Thực đơn chi tiết</h2>
            </div>
            <span>{meals.length} bữa</span>
        </header>
        <div className="recommendation-meal-list">
            {meals.map((meal, index) => <article key={`${meal.mealName}-${meal.timeSuggest}-${index}`}>
                <div className="recommendation-meal-heading">
                    <div>
                        <span>{meal.timeSuggest}</span>
                        <h3>{meal.mealName}</h3>
                    </div>
                    <strong>Bữa {index + 1}</strong>
                </div>
                <p className="nutrition-target-label">Dinh dưỡng nạp vào</p>
                <p>{cleanRecommendationText(meal.description.replace(/^Dinh dưỡng nạp vào:\s*/i, ""))}</p>
                <ul>{meal.foods.map((food) => <li key={food}>{cleanRecommendationText(food)}</li>)}</ul>
            </article>)}
        </div>
    </section>;
}
