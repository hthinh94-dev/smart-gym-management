import React from "react";
import { createRoot } from "react-dom/client";
import App from "./App";
import "./styles/index.css";
import "./features/member/workout/styles/workout-plan.css";
import "./features/member/recommendation/styles/recommendation.css";
import "./features/member/workout-log/styles/workout-log.css";
import "./features/notifications/styles/notifications.css";

createRoot(document.getElementById("root") as HTMLElement).render(
    <React.StrictMode>
        <App />
    </React.StrictMode>,
);
