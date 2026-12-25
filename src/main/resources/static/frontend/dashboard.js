
function getLocalDateKey(date) {
    const year = date.getFullYear();
    const month = String(date.getMonth() + 1).padStart(2, "0");
    const day = String(date.getDate()).padStart(2, "0");
    return `${year}-${month}-${day}`;
}

function getDashboardTaskStatus(item, type) {
    if (type === "reminder" ? item.completed === true :
        item.status === "COMPLETED") return "Completed";

    const value = type === "reminder" ?
        item.reminderTime : item.targetDate;

    if (!value) return "Pending";

    const date = new Date(value);
    if (Number.isNaN(date.getTime())) return "Pending";

    const today = getLocalDateKey(new Date());
    const scheduled = getLocalDateKey(date);

    if (scheduled > today) return "Upcoming";
    if (scheduled < today) return "Overdue";
    return "Pending";
}

function createTaskCard(item, status) {
    const card = document.createElement("article");
    card.className = `home-task-card ${status.toLowerCase()}`;

    const title = document.createElement("h3");
    title.textContent = item.title || "Untitled";

    const details = document.createElement("p");
    const dateValue = item.itemType === "reminder" ?
        item.reminderTime : item.targetDate;

    details.textContent =
        `${item.itemType === "goal" ? "Goal" : "Reminder"} · ` +
        (dateValue ? new Date(dateValue).toLocaleString() : "No date");

    const alert = document.createElement("span");
    alert.className = "task-alert";
    alert.textContent = status === "Overdue" ?
        "⚠ Overdue" : "⚠ Pending";

    card.append(title, details, alert);
    return card;
}

function renderTaskCounts(counts) {
    const container = document.getElementById("homeTaskStatusList");
    if (!container) return;

    container.replaceChildren();

    ["Upcoming", "Pending", "Completed", "Overdue"].forEach(status => {
        const card = document.createElement("div");
        card.className = `task-count-card ${status.toLowerCase()}`;

        const label = document.createElement("span");
        label.textContent = status;

        const count = document.createElement("strong");
        count.textContent = counts[status];

        card.append(label, count);
        container.appendChild(card);
    });
}

function renderActiveTasks(items) {
    const container = document.getElementById("activeTaskList");
    if (!container) return;

    container.replaceChildren();

    const active = items.filter(item =>
        ["Upcoming", "Pending", "Overdue"].includes(item.status)
    );

    if (!active.length) {
        container.textContent = "No pending or overdue tasks. Great work!";
        return;
    }

    active.forEach(item => {
        container.appendChild(createTaskCard(item, item.status));
    });
}

function renderRecentlyCompleted(items) {
    const container = document.getElementById("recentActivityList");
    if (!container) return;

    container.replaceChildren();

    const completed = items
        .filter(item => item.status === "Completed")
        .sort((a, b) => new Date(b.sortDate || 0) -
                        new Date(a.sortDate || 0))
        .slice(0, 5);

    if (!completed.length) {
        container.textContent =
            "Nothing completed yet. Finish a goal or reminder to see it here.";
        return;
    }

    completed.forEach(item => {
        const details = document.createElement("details");
        details.className = "recent-task-details";

        const summary = document.createElement("summary");
        summary.className = "recent-task-bar";
        summary.textContent = item.title || "Completed task";

        const content = document.createElement("div");
        content.className = "recent-task-expanded";

        const type = document.createElement("p");
        type.textContent = item.itemType === "goal" ? "Goal" : "Reminder";

        const date = document.createElement("p");
        date.textContent = item.sortDate ?
            new Date(item.sortDate).toLocaleString() :
            "Completion date unavailable";

        content.append(type, date);
        details.append(summary, content);
        container.appendChild(details);
    });
}

async function loadHomeTaskStatus() {
    const statusContainer = document.getElementById("homeTaskStatusList");
    const activeContainer = document.getElementById("activeTaskList");
    const recentContainer = document.getElementById("recentActivityList");

    try {
        const [goals, reminders] = await Promise.all([
            apiRequest("/api/goals?size=100"),
            apiRequest("/api/reminders?size=100")
        ]);

        const items = [
            ...(Array.isArray(goals?.content) ? goals.content : []).map(item => ({
                ...item,
                itemType: "goal",
                sortDate: item.targetDate || item.createdAt
            })),
            ...(Array.isArray(reminders?.content) ? reminders.content : []).map(item => ({
                ...item,
                itemType: "reminder",
                sortDate: item.reminderTime || item.createdAt
            }))
        ];

        const counts = {
            Upcoming: 0,
            Pending: 0,
            Completed: 0,
            Overdue: 0
        };

        items.forEach(item => {
            item.status = getDashboardTaskStatus(item, item.itemType);
            counts[item.status]++;
        });

        renderTaskCounts(counts);
        renderActiveTasks(items);
        renderRecentlyCompleted(items);

    } catch (error) {
        console.error("Home task status error:", error);

        if (statusContainer)
            statusContainer.textContent = "Unable to load task status.";
        if (activeContainer)
            activeContainer.textContent = "Unable to load active tasks.";
        if (recentContainer)
            recentContainer.textContent = "Unable to load completed tasks.";
    }
}

async function loadDashboard() {
    const percentageElement =
        document.getElementById("goalCompletionPercentage");
    const progressFill =
        document.getElementById("goalProgressFill");
    const messageElement =
        document.getElementById("goalProgressMessage");
    const nameElement =
        document.getElementById("userName");
    const pointsElement =
        document.getElementById("userPoints");
    const streakElement =
        document.getElementById("socialStreak");

    try {
        const profile = await apiRequest("/api/profile");

        if (nameElement)
            nameElement.textContent = profile.name || "User";

        if (pointsElement)
            pointsElement.textContent = profile.points ?? 0;

        if (streakElement)
            streakElement.textContent = profile.streaks ?? 0;

    } catch (error) {
        console.error("Profile loading error:", error);
    }

    try {
        const analytics = await apiRequest("/api/analytics");
        const percentage = Number(analytics.goalCompletionPercentage || 0);
        const safePercentage = Math.min(100, Math.max(0, percentage));

        if (percentageElement)
            percentageElement.textContent = safePercentage + "%";

        if (progressFill)
            progressFill.style.width = safePercentage + "%";

        if (messageElement) {
            messageElement.textContent =
                analytics.completedGoals + " of " +
                analytics.totalGoals + " goals completed.";
        }

        const fields = {
            totalGoals: analytics.totalGoals,
            completedGoals: analytics.completedGoals,
            inProgressGoals: analytics.inProgressGoals,
            notStartedGoals: analytics.notStartedGoals
        };

        Object.entries(fields).forEach(([id, value]) => {
            const element = document.getElementById(id);
            if (element) element.textContent = value ?? 0;
        });

    } catch (error) {
        console.error("Analytics loading error:", error);
        if (percentageElement) percentageElement.textContent = "0%";
        if (messageElement)
            messageElement.textContent = "Unable to load your progress.";
    }

    await loadHomeTaskStatus();
}

document.addEventListener("DOMContentLoaded", function () {
    loadDashboard();
    window.addEventListener("focus", loadDashboard);
    window.addEventListener("pageshow", loadDashboard);
    setInterval(loadDashboard, 60000);
});
