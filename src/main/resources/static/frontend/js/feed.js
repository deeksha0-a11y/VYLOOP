
async function loadIncomingRequests(forceRefresh = false) {
    if (!incomingNotifications) return;

    if (incomingRequestsLoading && !forceRefresh) return;

    if (incomingRequestsLoading && forceRefresh) {
        // Wait briefly for the current request to finish.
        await new Promise(resolve => {
            const check = setInterval(() => {
                if (!incomingRequestsLoading) {
                    clearInterval(check);
                    resolve();
                }
            }, 50);
        });
    }

    incomingRequestsLoading = true;

    try {
        const requests = await apiRequest(
            "/api/friends/requests/incoming"
        );

        incomingNotifications.innerHTML = "";

        (requests || []).forEach(request => {
            const row = document.createElement("div");
            row.className = "feed-notification";

            const text = document.createElement("span");
            text.className = "feed-notification-text";
            text.textContent =
                `${getUserName(request)} sent you a friend request.`;

            const actions = document.createElement("div");
            actions.className = "feed-notification-actions";

            const accept = document.createElement("button");
            accept.className = "feed-accept-button";
            accept.textContent = "Accept";
            accept.type = "button";

            accept.addEventListener("click", async () => {
                accept.disabled = true;

                try {
                    await apiRequest(
                        `/api/friends/requests/${getConnectionId(request)}/accept`,
                        "PATCH"
                    );

                    // Remove the accepted request immediately.
                    row.remove();

                    await Promise.all([
                        loadFriends(),
                        loadOutgoingRequests()
                    ]);

                    await loadIncomingRequests(true);

                } catch (error) {
                    accept.disabled = false;
                    showMessage(
                        error.message || "Could not accept request.",
                        true
                    );
                }
            });

            const reject = document.createElement("button");
            reject.className = "feed-reject-button";
            reject.textContent = "Reject";
            reject.type = "button";

            reject.addEventListener("click", async () => {
                reject.disabled = true;

                try {
                    await apiRequest(
                        `/api/friends/requests/${getConnectionId(request)}/reject`,
                        "PATCH"
                    );

                    row.remove();
                    await loadIncomingRequests(true);

                } catch (error) {
                    reject.disabled = false;
                    showMessage(
                        error.message || "Could not reject request.",
                        true
                    );
                }
            });

            actions.append(accept, reject);
            row.append(text, actions);
            incomingNotifications.appendChild(row);
        });

        if (!requests?.length) {
            incomingNotifications.textContent =
                "No new friend requests.";
        }

        updateNotificationDot(requests?.length || 0);

    } catch (error) {
        console.error("Could not load incoming requests:", error);
    } finally {
        incomingRequestsLoading = false;
    }
}
