
document.addEventListener("DOMContentLoaded", () => {

    const bell = document.getElementById("notificationBell");
    const badge = document.getElementById("notificationBadge");
    const panel = document.getElementById("notificationPanel");
    const closeButton = document.getElementById("closeNotifications");
    const list = document.getElementById("notificationList");
    const loadMoreButton =
        document.getElementById("loadMoreNotificationsButton");

    if (!bell || !badge || !panel || !closeButton || !list) return;

    let notifications = [];
    let knownNotificationIds = new Set();
    let firstNotificationLoad = true;
    let nextNotificationsPage = null;
    let unreadCount = 0;

    function isRead(item) {
        return item.read === true || item.isRead === true;
    }

    function updateBadge() {
        badge.textContent = unreadCount > 99 ? "99+" : unreadCount;
        badge.hidden = unreadCount === 0;
    }

    function getIcon(item) {
        const text = `${item.title || ""} ${item.message || ""}`.toLowerCase();

        if (text.includes("reminder")) return "⏰";
        if (text.includes("friend")) return "👥";
        if (text.includes("goal")) return "🎯";
        if (text.includes("achievement")) return "🏆";

        return "🔔";
    }

    function getDateGroup(value) {
        if (!value) return "Earlier";

        const date = new Date(value);

        if (isNaN(date.getTime())) return "Earlier";

        const now = new Date();
        const today = new Date(
            now.getFullYear(),
            now.getMonth(),
            now.getDate()
        );

        const yesterday = new Date(today);
        yesterday.setDate(today.getDate() - 1);

        const notificationDay = new Date(
            date.getFullYear(),
            date.getMonth(),
            date.getDate()
        );

        if (notificationDay.getTime() === today.getTime()) return "Today";
        if (notificationDay.getTime() === yesterday.getTime()) return "Yesterday";

        return "Earlier";
    }

    function getTimeLabel(value) {
        if (!value) return "";

        const date = new Date(value);

        if (isNaN(date.getTime())) return "";

        const difference = Date.now() - date.getTime();

        if (difference < 60 * 1000) return "Just now";

        if (difference < 60 * 60 * 1000) {
            return `${Math.floor(difference / 60000)} min ago`;
        }

        if (getDateGroup(value) === "Today") {
            return date.toLocaleTimeString("en-IN", {
                hour: "numeric",
                minute: "2-digit"
            });
        }

        if (getDateGroup(value) === "Yesterday") return "Yesterday";

        return date.toLocaleDateString("en-IN", {
            day: "numeric",
            month: "short",
            year: "numeric"
        });
    }

    // Show notification using Firebase service worker
    async function showDeviceNotification(item) {

        if (!("Notification" in window)) return;

        if (Notification.permission !== "granted") return;

        try {
            const registration =
                await navigator.serviceWorker.getRegistration(
                    window.location.origin + "/frontend/"
                );

            const title = item.title || "VYLOOP";

            const options = {
                body: item.message || "You have a new notification.",
                tag: `vyloop-${item.id}`
            };

            if (registration?.active) {
                await registration.showNotification(title, options);
            }

        } catch (error) {
            console.error("Device notification failed:", error);
        }
    }

    function createNotificationCard(item) {

        const card = document.createElement("article");
        card.className = "notification-item";

        if (!isRead(item)) {
            card.classList.add("unread");
        }

        const icon = document.createElement("div");
        icon.className = "notification-icon";
        icon.textContent = getIcon(item);

        const content = document.createElement("div");
        content.className = "notification-content";

        const heading = document.createElement("h3");
        heading.textContent = item.title || "VYLOOP notification";

        const message = document.createElement("p");
        message.textContent = item.message || "";

        const time = document.createElement("small");
        time.className = "notification-time";
        time.textContent = getTimeLabel(item.createdAt);

        content.append(heading, message, time);
        card.append(icon, content);

        if (!isRead(item)) {

            const dot = document.createElement("span");
            dot.className = "notification-unread-dot";
            dot.setAttribute("aria-label", "Unread");

            card.appendChild(dot);

            const button = document.createElement("button");
            button.type = "button";
            button.className = "mark-read-button";
            button.textContent = "Mark as read";

            button.addEventListener("click", () => {
                markAsRead(item.id, button);
            });

            content.appendChild(button);

        } else {

            const status = document.createElement("small");
            status.className = "notification-read-label";
            status.textContent = "Read";

            content.appendChild(status);
        }

        return card;
    }

    function renderNotifications() {

        list.replaceChildren();

        if (!notifications.length) {
            const empty = document.createElement("p");
            empty.className = "notification-empty";
            empty.textContent = "You're all caught up!";

            list.appendChild(empty);
            return;
        }

        const groups = {
            Today: [],
            Yesterday: [],
            Earlier: []
        };

        notifications.forEach(item => {
            groups[getDateGroup(item.createdAt)].push(item);
        });

        ["Today", "Yesterday", "Earlier"].forEach(groupName => {

            if (!groups[groupName].length) return;

            const heading = document.createElement("h4");
            heading.className = "notification-group-heading";
            heading.textContent = groupName;

            list.appendChild(heading);

            groups[groupName].forEach(item => {
                list.appendChild(createNotificationCard(item));
            });
        });
    }

    async function loadNotifications(page = 0, append = false) {

        try {
            const [result, unreadResult] = await Promise.all([
                apiRequest(`/api/notifications?page=${page}&size=20`),
                apiRequest("/api/notifications/unread-count")
            ]);

            const loaded = result.content || [];
            const existing = new Map(
                notifications.map(item => [String(item.id), item])
            );
            loaded.forEach(item => {
                existing.set(String(item.id), item);
            });
            notifications = Array.from(existing.values())
                .sort((a, b) =>
                    new Date(b.createdAt || 0) -
                    new Date(a.createdAt || 0)
                );
            unreadCount = Number(unreadResult) || 0;
            nextNotificationsPage = result.hasNext
                ? result.page + 1
                : null;
            if (loadMoreButton) {
                loadMoreButton.hidden = nextNotificationsPage == null;
            }

            if (firstNotificationLoad || append) {

                loaded.forEach(item => {
                    if (item.id != null) {
                        knownNotificationIds.add(String(item.id));
                    }
                });

                if (!append) firstNotificationLoad = false;

            } else {

                for (const item of loaded) {

                    if (item.id == null) continue;

                    const id = String(item.id);

                    if (!knownNotificationIds.has(id)) {

                        knownNotificationIds.add(id);

                        if (!isRead(item)) {
                            await showDeviceNotification(item);
                        }
                    }
                }
            }

            renderNotifications();
            updateBadge();

        } catch (error) {

            console.error("Notification loading failed:", error);

            list.textContent =
                "Couldn't load notifications. Please try again.";
            if (loadMoreButton) loadMoreButton.hidden = true;
        }
    }

    async function markAsRead(id, button) {

        if (!id) return;

        button.disabled = true;
        button.textContent = "Updating...";

        try {

            await apiRequest(`/api/notifications/${id}/read`, "PATCH");

            const item = notifications.find(n => n.id === id);

            if (item) {
                item.read = true;
                item.isRead = true;
                unreadCount = Math.max(0, unreadCount - 1);
            }

            renderNotifications();
            updateBadge();

        } catch (error) {

            console.error("Mark as read failed:", error);

            button.disabled = false;
            button.textContent = "Try again";

            alert("Unable to mark this notification as read.");
        }
    }

    // Open notification panel
    bell.addEventListener("click", () => {

        panel.hidden = !panel.hidden;

        if (!panel.hidden) {
            loadNotifications();
        }
    });

    closeButton.addEventListener("click", () => {
        panel.hidden = true;
    });

    loadMoreButton?.addEventListener("click", () => {
        if (nextNotificationsPage != null) {
            loadNotifications(nextNotificationsPage, true);
        }
    });

    loadNotifications(0, false);

    // Refresh notifications every 15 seconds
    setInterval(() => loadNotifications(0, false), 15000);

});
