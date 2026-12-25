
document.addEventListener("DOMContentLoaded", function () {
    loadBackendGoals();
});

let nextGoalsPage = 0;

// Load goals from Spring Boot + MySQL
async function loadBackendGoals(page = 0, append = false) {
    const goalsList = document.getElementById("goalsList");

    if (!goalsList) return;

    let loadMoreButton =
        document.getElementById("loadMoreGoalsButton");

    if (!loadMoreButton) {
        loadMoreButton = document.createElement("button");
        loadMoreButton.id = "loadMoreGoalsButton";
        loadMoreButton.type = "button";
        loadMoreButton.textContent = "Load more goals";
        loadMoreButton.hidden = true;
        goalsList.insertAdjacentElement("afterend", loadMoreButton);
        loadMoreButton.addEventListener("click", () =>
            loadBackendGoals(nextGoalsPage, true)
        );
    }

    try {
        const result = await apiRequest(
            `/api/goals?page=${page}&size=20`
        );
        const goals = result.content || [];

        if (!append) goalsList.innerHTML = "";

        nextGoalsPage = result.page + 1;
        loadMoreButton.hidden = !result.hasNext;

        if (!goals.length && !append) {
            goalsList.innerHTML = `
                <div class="activity-card">
                    <span>🚀</span>
                    <h3>No goals added yet</h3>
                    <p>Start by creating your first goal!</p>
                </div>
            `;
            return;
        }

        goals.forEach(function (goal) {
            const card = document.createElement("div");
            card.className = "activity-card";

            const title = document.createElement("h3");
            title.textContent = "🎯 " + goal.title;

            const date = document.createElement("p");
            date.textContent = "Target Date: " +
                (goal.targetDate || "Not specified");

            const description = document.createElement("p");
            description.textContent = goal.description || "";

            const status = document.createElement("p");
            status.textContent = "Status: " + goal.status;

            
            card.appendChild(title);
            card.appendChild(date);
            card.appendChild(description);
            card.appendChild(status);

            // Mark as Complete button
            const completeButton = document.createElement("button");

            completeButton.textContent =
                goal.status === "COMPLETED"
                    ? "Completed ✓"
                    : "Mark as Complete";

            completeButton.disabled = goal.status === "COMPLETED";

            completeButton.style.marginTop = "15px";
            completeButton.style.background = "#279B70";

            completeButton.onclick = async function () {
                try {
                    await apiRequest(
                        "/api/goals/" + goal.id + "/status",
                        "PATCH",
                        { status: "COMPLETED" }
        );

        alert("Goal marked as completed!");

        await loadBackendGoals();

    } catch (error) {
        console.error("Goal status update failed:", error);
        alert("Unable to update goal: " + error.message);
    }
};
// Edit Goal button
const editButton = document.createElement("button");

editButton.textContent = "✏️ Edit Goal";
editButton.style.marginTop = "15px";

editButton.onclick = function () {
    editGoal(goal);
};

card.appendChild(editButton);

card.appendChild(completeButton);
// Delete Goal button
const deleteButton = document.createElement("button");

deleteButton.textContent = "🗑️ Delete Goal";
deleteButton.style.marginTop = "15px";
deleteButton.style.background = "#E05252";

deleteButton.onclick = async function () {

    const confirmed = confirm(
        "Are you sure you want to delete this goal?"
    );

    if (!confirmed) return;

    try {
        await apiRequest(
            "/api/goals/" + goal.id,
            "DELETE"
        );

        alert("Goal deleted successfully!");

        await loadBackendGoals();

    } catch (error) {
        console.error("Goal deletion failed:", error);
        alert("Unable to delete goal: " + error.message);
    }
};

card.appendChild(deleteButton);
goalsList.appendChild(card);

        });

        loadMoreButton.disabled = false;

    } catch (error) {
        console.error("Loading goals failed:", error);
        goalsList.textContent =
            "Unable to load goals. Please log in again.";
        loadMoreButton.hidden = true;
    }
}

// Show goal creation form
window.showGoalForm = function () {
    document.getElementById("goalForm").style.display = "block";
};

// Save goal to Spring Boot + MySQL
window.saveGoal = async function () {
    const title = document.getElementById("goalName").value.trim();
    const targetDate = document.getElementById("goalDate").value;
    const description =
        document.getElementById("goalDescription").value.trim();

    if (!title || !targetDate) {
        alert("Please enter your goal name and target date!");
        return;
    }

    try {
        await apiRequest("/api/goals", "POST", {
            title: title,
            description: description,
            targetDate: targetDate
        });

        alert("Goal created successfully!");

        document.getElementById("goalName").value = "";
        document.getElementById("goalDate").value = "";
        document.getElementById("goalDescription").value = "";
        document.getElementById("goalForm").style.display = "none";

        await loadBackendGoals();

    } catch (error) {
        console.error("Goal creation failed:", error);
        alert("Unable to create goal: " + error.message);
    }
};

window.editGoal = async function (goal) {

    const newTitle = prompt("Enter goal title:", goal.title);

    if (newTitle === null || newTitle.trim() === "") return;

    const newDate = prompt(
        "Enter target date (YYYY-MM-DD):",
        goal.targetDate || ""
    );

    if (newDate === null || newDate.trim() === "") return;

    const newDescription = prompt(
        "Enter goal description:",
        goal.description || ""
    );

    if (newDescription === null) return;

    try {
        await apiRequest(
            "/api/goals/" + goal.id,
            "PUT",
            {
                title: newTitle.trim(),
                targetDate: newDate.trim(),
                description: newDescription.trim()
            }
        );

        alert("Goal updated successfully!");

        await loadBackendGoals();

    } catch (error) {
        console.error("Goal update failed:", error);
        alert("Unable to update goal: " + error.message);
    }
};
