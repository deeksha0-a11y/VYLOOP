
let currentTaskType = "reminder";
let editingTask = null;
let taskRefreshInterval = null;
let scheduledGoals = [];
let scheduledReminders = [];
let nextGoalsPage = 0;
let nextRemindersPage = 0;
let reminderAudioContext = null;
const activeReminderAlarms = new Set();
const ALARM_SECONDS = {
    FIFTEEN_SECONDS: 15,
    THIRTY_SECONDS: 30,
    SIXTY_SECONDS: 60
};

document.addEventListener("DOMContentLoaded", function () {
    updateTaskDateMinimum();

    const dateInput = document.getElementById("taskDate");

    if (dateInput) {
        dateInput.value = getLocalDateKey(new Date());
    }

    renderCalendar();
    loadScheduledItems();

    document.getElementById("taskForm")
        ?.addEventListener("submit", saveTask);

    document.getElementById("previewAlarmSound")
        ?.addEventListener("click", previewAlarmSound);

    document.getElementById("loadMoreScheduledButton")
        ?.addEventListener("click", () => loadScheduledItems(true));

    window.addEventListener("focus", function () {
        updateTaskDateMinimum();
        renderCalendar();
        loadScheduledItems();
    });

    window.addEventListener("pageshow", function () {
        updateTaskDateMinimum();
        renderCalendar();
        loadScheduledItems();
    });

    taskRefreshInterval = setInterval(loadScheduledItems, 60000);
});

function getLocalDateKey(date) {
    const year = date.getFullYear();
    const month = String(date.getMonth() + 1).padStart(2, "0");
    const day = String(date.getDate()).padStart(2, "0");

    return `${year}-${month}-${day}`;
}

// Set today's date as the earliest selectable date.
function updateTaskDateMinimum() {
    const dateInput = document.getElementById("taskDate");

    if (dateInput) {
        dateInput.min = getLocalDateKey(new Date());
    }
}

function getTaskStatus(item) {
    if (item.itemType === "reminder") {
        if (item.completed === true) return "Completed";

        const scheduled = new Date(item.reminderTime);

        if (Number.isNaN(scheduled.getTime())) return "Pending";

        if (scheduled.getTime() < Date.now()) return "MISSED";

        return "Upcoming";
    }

    if (item.status === "COMPLETED") return "Completed";

    if (!item.targetDate) return "Pending";

    const today = getLocalDateKey(new Date());

    if (item.targetDate < today) return "Overdue";
    if (item.targetDate === today) return "Pending";

    return "Upcoming";
}

function switchTaskType(type) {
    currentTaskType = type;

    document.getElementById("reminderTab")
        ?.classList.toggle("active", type === "reminder");

    document.getElementById("goalTab")
        ?.classList.toggle("active", type === "goal");

    const reminderTimeField =
        document.getElementById("reminderTimeField");

    const goalDescriptionField =
        document.getElementById("goalDescriptionField");

    const recurrenceField =
        document.getElementById("recurrenceField");

    const taskTime = document.getElementById("taskTime");

    const taskDescription =
        document.getElementById("taskDescription");

    if (reminderTimeField) {
        reminderTimeField.style.display =
            type === "reminder" ? "block" : "none";
    }

    if (goalDescriptionField) {
        goalDescriptionField.style.display =
            type === "goal" ? "block" : "none";
    }

    if (recurrenceField) {
        recurrenceField.style.display =
            type === "reminder" ? "block" : "none";
    }

    if (taskTime) {
        taskTime.required = type === "reminder";
    }

    const message = document.getElementById("taskMessage");

    if (message) message.textContent = "";

    if (type === "reminder" && taskDescription) {
        taskDescription.value = "";
    } else if (type === "goal" && taskTime) {
        taskTime.value = "";
    }
}

async function saveTask(event) {
    event.preventDefault();

    prepareReminderAudio();
    updateTaskDateMinimum();

    const title = document.getElementById("taskTitle").value.trim();
    const date = document.getElementById("taskDate").value;
    const time = document.getElementById("taskTime").value;

    const description =
        document.getElementById("taskDescription").value.trim();

    const message = document.getElementById("taskMessage");
    const dateInput = document.getElementById("taskDate");

    if (!title || !date) {
        message.textContent = "Please enter a title and date.";
        return;
    }

    // Extra protection against manually entered past dates.
    const today = getLocalDateKey(new Date());

    if (date < today) {
        message.textContent = "Past dates are not allowed. Please select today or a future date.";
        dateInput.value = "";
        dateInput.min = today;
        return;
    }

    if (currentTaskType === "reminder" && !time) {
        message.textContent = "Please select a reminder time.";
        return;
    }

    try {
        if (currentTaskType === "reminder") {
            const recurrenceType =
                document.getElementById("recurrenceType")?.value || "NONE";

            const data = {
                title,
                description: "",
                reminderTime: `${date}T${time}:00`,
                recurrenceType,
                alarmSound: document.getElementById("alarmSound").value,
                alarmDuration: document.getElementById("alarmDuration").value
            };

            if (editingTask) {
                await apiRequest(
                    `/api/reminders/${editingTask.id}`,
                    "PUT",
                    data
                );
            } else {
                await apiRequest("/api/reminders", "POST", data);
            }
        } else {
            const data = {
                title,
                description,
                targetDate: date
            };

            if (editingTask) {
                await apiRequest(
                    `/api/goals/${editingTask.id}`,
                    "PUT",
                    data
                );
            } else {
                await apiRequest("/api/goals", "POST", data);
            }
        }

        message.textContent = editingTask
            ? "Task updated successfully!"
            : "Task saved successfully!";

        editingTask = null;

        document.getElementById("taskForm").reset();

        updateTaskDateMinimum();

        document.getElementById("taskDate").value =
            getLocalDateKey(new Date());

        const submitButton =
            document.querySelector("#taskForm button[type='submit']");

        if (submitButton) {
            submitButton.textContent = "Save";
        }

        await loadScheduledItems();

    } catch (error) {
        console.error("Task save error:", error);

        message.textContent =
            error.message || "Unable to save. Please try again.";
    }
}

async function loadScheduledItems(loadMore = false) {
    const list = document.getElementById("scheduledList");
    const loadMoreButton =
        document.getElementById("loadMoreScheduledButton");

    if (!list) return;

    if (!loadMore) {
        scheduledGoals = [];
        scheduledReminders = [];
        nextGoalsPage = 0;
        nextRemindersPage = 0;
        list.innerHTML = "<p>Loading your tasks...</p>";
    } else if (loadMoreButton) {
        loadMoreButton.disabled = true;
        loadMoreButton.textContent = "Loading...";
    }

    try {
        const [goalsPage, remindersPage] = await Promise.all([
            nextGoalsPage == null
                ? Promise.resolve(null)
                : apiRequest(`/api/goals?page=${nextGoalsPage}&size=20`),
            nextRemindersPage == null
                ? Promise.resolve(null)
                : apiRequest(`/api/reminders?page=${nextRemindersPage}&size=20`)
        ]);

        if (goalsPage) {
            scheduledGoals = scheduledGoals.concat(goalsPage.content || []);
            nextGoalsPage = goalsPage.hasNext
                ? goalsPage.page + 1
                : null;
        }

        if (remindersPage) {
            scheduledReminders = scheduledReminders.concat(
                remindersPage.content || []
            );
            nextRemindersPage = remindersPage.hasNext
                ? remindersPage.page + 1
                : null;
        }

        const goals = scheduledGoals;
        const reminders = scheduledReminders;
        checkDueReminders(reminders);
        const items = [
            ...goals.map(goal => ({
                ...goal,
                itemType: "goal",
                sortDate: goal.targetDate || goal.createdAt
            })),

            ...reminders.map(reminder => ({
                ...reminder,
                itemType: "reminder",
                sortDate: reminder.reminderTime
            }))
        ];

        items.sort((a, b) =>
            new Date(a.sortDate || 0) - new Date(b.sortDate || 0)
        );

        if (items.length === 0) {
            list.innerHTML =
                "<p class='task-empty'>Nothing scheduled yet. Add a goal or reminder above.</p>";
            if (loadMoreButton) loadMoreButton.hidden = true;
            return;
        }

        list.replaceChildren();

        items.forEach(item => {
            const card = document.createElement("details");
            card.className = "scheduled-item task-expandable";

            const status = getTaskStatus(item);

            const dateValue = item.itemType === "reminder"
                ? item.reminderTime
                : item.targetDate;

            const dateText = dateValue
                ? new Date(dateValue).toLocaleString()
                : "No target date";

            const summary = document.createElement("summary");
            summary.className = "task-summary";

            const title = document.createElement("strong");
            title.textContent = item.title || "Untitled";

            const statusElement = document.createElement("span");
            statusElement.className =
                `scheduled-status status-${status.toLowerCase()}`;

            statusElement.textContent = status;

            summary.append(title, statusElement);

            const details = document.createElement("div");
            details.className = "task-expanded-content";

            const type = document.createElement("p");

            type.textContent =
                item.itemType === "goal" ? "Goal" : "Reminder";

            const date = document.createElement("p");
            date.textContent = `Scheduled: ${dateText}`;

            details.append(type, date);

            if (item.description) {
                const description = document.createElement("p");
                description.textContent = item.description;
                details.appendChild(description);
            }

            if (
                item.itemType === "reminder" &&
                item.recurrenceType &&
                item.recurrenceType !== "NONE"
            ) {
                const repeat = document.createElement("p");

                repeat.textContent =
                    `Repeats: ${item.recurrenceType.toLowerCase()}`;

                details.appendChild(repeat);
            }

            if (item.itemType === "reminder") {
                const alarm = document.createElement("p");
                const duration =
                    ALARM_SECONDS[item.alarmDuration] || 30;
                alarm.textContent =
                    `Alarm: ${item.alarmSound === "CHIME" ? "Chime" : "Classic"} · ${duration} seconds`;
                details.appendChild(alarm);
            }

            const actions = document.createElement("div");
            actions.className = "scheduled-actions";

            const editButton = document.createElement("button");
            editButton.type = "button";
            editButton.textContent = "Edit";

            editButton.addEventListener("click", () =>
                editTask(item)
            );

            actions.appendChild(editButton);

            if (status !== "Completed" && status !== "MISSED") {
                const completeButton = document.createElement("button");

                completeButton.type = "button";
                completeButton.textContent = "Mark done";

                completeButton.addEventListener("click", () =>
                    markTaskCompleted(item)
                );

                actions.appendChild(completeButton);
            }

            const deleteButton = document.createElement("button");

            deleteButton.type = "button";
            deleteButton.textContent = "Delete";

            deleteButton.addEventListener("click", () =>
                deleteTask(item)
            );

            actions.appendChild(deleteButton);

            details.appendChild(actions);

            card.append(summary, details);
            list.appendChild(card);
        });

        if (loadMoreButton) {
            loadMoreButton.hidden =
                nextGoalsPage == null && nextRemindersPage == null;
        }

    } catch (error) {
        console.error("Scheduled items error:", error);

        if (!loadMore) {
            list.innerHTML =
                "<p class='task-error'>Unable to load your tasks. Check that you are logged in and the backend is running.</p>";
        }
    } finally {
        if (loadMoreButton) {
            loadMoreButton.disabled = false;
            loadMoreButton.textContent = "Load more";
        }
    }
}

function editTask(item) {
    editingTask = item;

    switchTaskType(item.itemType);

    document.getElementById("taskTitle").value = item.title || "";

    updateTaskDateMinimum();

    document.getElementById("taskDate").value =
        item.itemType === "reminder"
            ? getLocalDateKey(new Date(item.reminderTime))
            : item.targetDate || "";

    document.getElementById("taskDescription").value =
        item.description || "";

    if (item.itemType === "reminder") {
        const date = new Date(item.reminderTime);

        const hours = String(date.getHours()).padStart(2, "0");
        const minutes = String(date.getMinutes()).padStart(2, "0");

        document.getElementById("taskTime").value =
            `${hours}:${minutes}`;

        const recurrence = document.getElementById("recurrenceType");

        if (recurrence) {
            recurrence.value = item.recurrenceType || "NONE";
        }

        document.getElementById("alarmSound").value =
            item.alarmSound || "CLASSIC";
        document.getElementById("alarmDuration").value =
            item.alarmDuration || "THIRTY_SECONDS";
    }

    const submitButton =
        document.querySelector("#taskForm button[type='submit']");

    if (submitButton) {
        submitButton.textContent = "Update task";
    }

    document.getElementById("taskForm").scrollIntoView({
        behavior: "smooth",
        block: "center"
    });
}

function prepareReminderAudio() {
    const AudioContextClass =
        window.AudioContext || window.webkitAudioContext;
    if (!AudioContextClass) return;

    try {
        if (!reminderAudioContext) {
            reminderAudioContext = new AudioContextClass();
        }
        if (reminderAudioContext.state === "suspended") {
            reminderAudioContext.resume().catch(error =>
                console.error("Could not enable reminder audio:", error)
            );
        }
    } catch (error) {
        console.error("Could not initialize reminder audio:", error);
    }
}

function playAlarmPattern(sound) {
    prepareReminderAudio();
    if (!reminderAudioContext) return;

    const notes = sound === "CHIME"
        ? [523.25, 659.25, 783.99]
        : [880, 660, 880];
    const startAt = reminderAudioContext.currentTime;

    notes.forEach((frequency, index) => {
        const oscillator = reminderAudioContext.createOscillator();
        const gain = reminderAudioContext.createGain();
        const noteStart = startAt + index * 0.18;

        oscillator.type = sound === "CHIME" ? "sine" : "triangle";
        oscillator.frequency.setValueAtTime(frequency, noteStart);
        gain.gain.setValueAtTime(0.0001, noteStart);
        gain.gain.exponentialRampToValueAtTime(0.18, noteStart + 0.02);
        gain.gain.exponentialRampToValueAtTime(0.0001, noteStart + 0.16);
        oscillator.connect(gain);
        gain.connect(reminderAudioContext.destination);
        oscillator.start(noteStart);
        oscillator.stop(noteStart + 0.17);
    });
}

function previewAlarmSound() {
    const sound = document.getElementById("alarmSound").value;
    playAlarmPattern(sound);
}

function checkDueReminders(reminders) {
    const now = Date.now();
    const latestAllowedAlarm = now - 5 * 60 * 1000;

    reminders.forEach(reminder => {
        if (reminder.completed || !reminder.reminderTime) return;

        const scheduledAt = new Date(reminder.reminderTime).getTime();
        if (
            !Number.isFinite(scheduledAt) ||
            scheduledAt > now ||
            scheduledAt < latestAllowedAlarm
        ) {
            return;
        }

        const alarmKey =
            `vyloopAlarm:${reminder.id}:${reminder.reminderTime}`;
        if (localStorage.getItem(alarmKey)) return;

        localStorage.setItem(alarmKey, "true");
        startReminderAlarm(
            reminder.alarmSound || "CLASSIC",
            ALARM_SECONDS[reminder.alarmDuration] || 30
        );
        showReminderAlarmMessage(reminder.title);
    });
}

function startReminderAlarm(sound, durationSeconds) {
    playAlarmPattern(sound);
    const intervalId = window.setInterval(
        () => playAlarmPattern(sound),
        1000
    );
    activeReminderAlarms.add(intervalId);

    window.setTimeout(() => {
        window.clearInterval(intervalId);
        activeReminderAlarms.delete(intervalId);
    }, durationSeconds * 1000);
}

function showReminderAlarmMessage(title) {
    const message = document.getElementById("taskMessage");
    if (message) {
        message.textContent = `Reminder due: ${title || "Your reminder"}`;
    }
}

async function markTaskCompleted(item) {
    try {
        if (item.itemType === "reminder") {
            await apiRequest(
                `/api/reminders/${item.id}/complete`,
                "PATCH"
            );
        } else {
            await apiRequest(
                `/api/goals/${item.id}/status`,
                "PATCH",
                {
                    status: "COMPLETED"
                }
            );
        }

        await loadScheduledItems();

    } catch (error) {
        console.error("Complete task error:", error);

        alert(error.message || "Unable to update task.");
    }
}

async function deleteTask(item) {
    if (!confirm("Are you sure you want to delete this item?")) return;

    try {
        const endpoint = item.itemType === "reminder"
            ? `/api/reminders/${item.id}`
            : `/api/goals/${item.id}`;

        await apiRequest(endpoint, "DELETE");

        await loadScheduledItems();

    } catch (error) {
        console.error("Delete task error:", error);

        alert(error.message || "Unable to delete item.");
    }
}

function renderCalendar() {
    const today = new Date();

    today.setHours(0, 0, 0, 0);

    const todayKey = getLocalDateKey(today);

    const monthElement = document.getElementById("calendarMonth");
    const daysElement = document.getElementById("calendarDays");

    if (!monthElement || !daysElement) return;

    monthElement.textContent = today.toLocaleDateString("en-US", {
        month: "long",
        year: "numeric"
    });

    daysElement.innerHTML = "";

    const start = new Date(today);
    start.setDate(today.getDate() - today.getDay());

    for (let i = 0; i < 7; i++) {
        const date = new Date(start);

        date.setDate(start.getDate() + i);

        const dateKey = getLocalDateKey(date);
        const isPastDate = dateKey < todayKey;
        const isToday = dateKey === todayKey;

        const day = document.createElement("div");

        day.className = "calendar-day";
        day.dataset.date = dateKey;

        if (isToday) {
            day.classList.add("selected");
        }

        if (isPastDate) {
            day.classList.add("disabled");
            day.setAttribute("aria-disabled", "true");
            day.title = "Past dates cannot be selected";

            day.style.opacity = "0.35";
            day.style.cursor = "not-allowed";
            day.style.pointerEvents = "none";
        }

        const weekday = document.createElement("span");

        weekday.textContent = date.toLocaleDateString("en-US", {
            weekday: "short"
        });

        const dayNumber = document.createElement("strong");

        dayNumber.textContent = date.getDate();

        day.append(weekday, dayNumber);
        daysElement.appendChild(day);
    }
}

window.openTaskWorkspace = function (type) {
    const choiceScreen =
        document.getElementById("taskChoiceScreen");

    const workspace =
        document.getElementById("taskWorkspace");

    if (choiceScreen) {
        choiceScreen.style.display = "none";
    }

    if (workspace) {
        workspace.hidden = false;
    }

    switchTaskType(type);
};
