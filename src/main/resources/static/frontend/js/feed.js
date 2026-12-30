document.addEventListener("DOMContentLoaded", () => {
    const friendsList = document.getElementById("friendsList");
    const ownAvatar = document.getElementById("ownAvatar");
    const friendMessage = document.getElementById("friendMessage");

    const friendSearchPanel = document.getElementById("friendSearchPanel");
    const friendSearchInput = document.getElementById("friendSearchInput");
    const friendSearchButton = document.getElementById("friendSearchButton");
    const friendSearchResults = document.getElementById("friendSearchResults");

    const notificationsToggle = document.getElementById("notificationsToggle");
    const notificationsContent = document.getElementById("notificationsContent");
    const notificationDot = document.getElementById("notificationDot");
    const incomingNotifications = document.getElementById("incomingNotifications");
    const outgoingNotifications = document.getElementById("outgoingNotifications");

    const activityFeed = document.getElementById("activityFeed");
    const loadMorePostsButton =
        document.getElementById("loadMorePostsButton");

    loadMorePostsButton?.addEventListener("click", async () => {
        loadMorePostsButton.disabled = true;
        await loadPosts(nextPostsPage, true);
        loadMorePostsButton.disabled = false;
    });

    let currentProfile = null;
    let posts = [];
    let nextPostsPage = 0;

    let friendSearchTimer = null;
    let friendSearchRequestId = 0;

    let incomingRequestsLoading = false;

    function showMessage(message, isError = false) {
        if (!friendMessage) return;
        friendMessage.textContent = message;
        friendMessage.style.color = isError ? "#d9534f" : "";
    }

    function getUserName(user) {
        return user?.otherUserName ||
            user?.name ||
            user?.userName ||
            "User";
    }

    function getUsername(user) {
        const username =
            user?.username ??
            user?.userName ??
            user?.user_name ??
            user?.handle ??
            "";

        return String(username).trim().replace(/^@/, "");
    }

    function getUserId(user) {
        return user?.otherUserId ?? user?.userId ?? user?.id;
    }

    function getConnectionId(item) {
        return item?.connectionId ?? item?.requestId ?? item?.id;
    }

    function createAvatar(name, imageUrl) {
        const avatar = document.createElement("div");
        avatar.className = "feed-profile-circle";

        if (imageUrl) {
            const image = document.createElement("img");
            image.src = imageUrl;
            image.alt = name;
            image.className = "feed-avatar-image";
            avatar.appendChild(image);
        } else {
            avatar.textContent = (name || "U").charAt(0).toUpperCase();
        }

        return avatar;
    }

    async function loadProfile() {
        try {
            currentProfile = await apiRequest("/api/profile");

            const streakElement = document.getElementById("feedStreakCount");

            if (streakElement) {
                streakElement.textContent = currentProfile.streaks ?? 0;
            }

            if (ownAvatar) {
                ownAvatar.textContent = "";

                if (currentProfile.profilePictureUrl) {
                    const image = document.createElement("img");
                    image.src = currentProfile.profilePictureUrl;
                    image.alt = "Your profile";
                    image.className = "feed-avatar-image";
                    ownAvatar.appendChild(image);
                } else {
                    ownAvatar.textContent =
                        (currentProfile.name || "Y").charAt(0).toUpperCase();
                }
            }
        } catch (error) {
            console.error("Could not load profile:", error);
        }
    }

    async function loadFriends() {
        if (!friendsList) return;

        try {
            const friends = await apiRequest("/api/friends");
            friendsList.innerHTML = "";

            // Your profile and Add Friend button
            const ownItem = document.createElement("div");
            ownItem.className = "feed-profile-item";

            const ownCircle = document.createElement("button");
            ownCircle.type = "button";
            ownCircle.id = "addFriendButton";
            ownCircle.className = "feed-profile-circle feed-add-profile";
            ownCircle.setAttribute("aria-label", "Find friends");

            const avatar = document.createElement("span");
            avatar.className = "feed-own-avatar";
            avatar.id = "ownAvatar";

            if (currentProfile?.profilePictureUrl) {
                const image = document.createElement("img");
                image.src = currentProfile.profilePictureUrl;
                image.alt = "Your profile";
                image.className = "feed-avatar-image";
                avatar.appendChild(image);
            } else {
                avatar.textContent =
                    (currentProfile?.name || "Y").charAt(0).toUpperCase();
            }

            const plus = document.createElement("span");
            plus.className = "feed-add-badge";
            plus.textContent = "+";

            ownCircle.append(avatar, plus);

            const ownLabel = document.createElement("span");
            ownLabel.className = "feed-profile-label";
            ownLabel.textContent = "Your profile";

            ownItem.append(ownCircle, ownLabel);
            friendsList.appendChild(ownItem);

            // Friends' profile circles
            (friends || []).forEach(friend => {
                const name = getUserName(friend);

                const item = document.createElement("div");
                item.className = "feed-profile-item";

                const circle = createAvatar(
                    name,
                    friend.profilePictureUrl
                        ? new URL(friend.profilePictureUrl, window.location.origin).href
                        : null
                );

                const label = document.createElement("span");
                label.className = "feed-profile-label";
                label.textContent = name;

                item.append(circle, label);
                friendsList.appendChild(item);
            });

        } catch (error) {
            console.error("Could not load friends:", error);
            showMessage("Could not load friends. Please refresh.", true);
        }
    }

    // Automatically search users after at least two characters.
    async function searchFriends() {
        const query = friendSearchInput?.value.trim() || "";

        if (!friendSearchResults) return;

        if (query.length < 2) {
            friendSearchResults.innerHTML = "";

            if (query.length === 1) {
                friendSearchResults.textContent =
                    "Type at least 2 letters to search.";
            }

            return;
        }

        const requestId = ++friendSearchRequestId;
        friendSearchResults.textContent = "Searching...";

        try {
            const results = await apiRequest(
                `/api/friends/search?q=${encodeURIComponent(query)}`
            );

            // Ignore old responses if a newer search has started.
            if (requestId !== friendSearchRequestId) return;

            friendSearchResults.innerHTML = "";

            if (!results?.length) {
                friendSearchResults.textContent = "No users found.";
                return;
            }

            results.forEach(user => {
                const row = document.createElement("div");
                row.className = "feed-search-result";

                const details = document.createElement("div");
                details.className = "feed-search-user-details";

                const name = document.createElement("span");
                name.className = "feed-search-user-name";
                name.textContent = getUserName(user);

                const usernameValue = getUsername(user);

                const username = document.createElement("span");
                username.className = "feed-search-username";
                username.textContent = usernameValue
                    ? `@${usernameValue}`
                    : "";

                details.append(name, username);

                const button = document.createElement("button");
                button.type = "button";
                button.textContent = "Send request";

                button.addEventListener("click", async () => {
                    button.disabled = true;

                    try {
                        await apiRequest(
                            `/api/friends/requests/${getUserId(user)}`,
                            "POST"
                        );

                        button.textContent = "Request sent";
                        await loadOutgoingRequests();

                    } catch (error) {
                        button.disabled = false;

                        showMessage(
                            error.message || "Could not send request.",
                            true
                        );
                    }
                });

                row.append(details, button);
                friendSearchResults.appendChild(row);
            });

        } catch (error) {
            if (requestId !== friendSearchRequestId) return;

            console.error("Friend search failed:", error);
            friendSearchResults.textContent =
                "Search failed. Please try again.";
        }
    }

    // Load incoming friend requests.
    async function loadIncomingRequests() {
        if (!incomingNotifications || incomingRequestsLoading) return;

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

                        await refreshFeed();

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

                        await loadIncomingRequests();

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

    async function loadOutgoingRequests() {
        if (!outgoingNotifications) return;

        try {
            const requests = await apiRequest(
                "/api/friends/requests/outgoing"
            );

            outgoingNotifications.innerHTML = "";

            (requests || []).forEach(request => {
                const row = document.createElement("div");
                row.className = "feed-notification";

                const text = document.createElement("span");
                text.className = "feed-notification-text";
                text.textContent =
                    `You sent a friend request to ${getUserName(request)}.`;

                row.appendChild(text);
                outgoingNotifications.appendChild(row);
            });

        } catch (error) {
            console.error("Could not load outgoing requests:", error);
        }
    }

    function updateNotificationDot(count) {
        if (notificationDot) {
            notificationDot.style.display =
                count > 0 ? "inline-block" : "none";
        }
    }

    async function loadProtectedPostImage(imageElement, imageUrl) {
        try {
            const token = localStorage.getItem("accessToken");

            const response = await fetch(
                `${window.location.origin}${imageUrl}`,
                {
                    headers: token
                        ? { Authorization: `Bearer ${token}` }
                        : {}
                }
            );

            if (!response.ok) {
                throw new Error("Image could not be loaded.");
            }

            const blob = await response.blob();
            const objectUrl = URL.createObjectURL(blob);

            imageElement.src = objectUrl;
            imageElement.onload = () => URL.revokeObjectURL(objectUrl);

        } catch (error) {
            console.error("Post image loading failed:", error);
            imageElement.alt = "Image unavailable";
        }
    }

    function relativeTime(dateValue) {
        const date = new Date(dateValue);

        const seconds = Math.max(
            0,
            Math.floor((Date.now() - date.getTime()) / 1000)
        );

        if (!Number.isFinite(seconds)) return "";

        if (seconds < 60) return "Just now";
        if (seconds < 3600) {
            return `${Math.floor(seconds / 60)} minutes ago`;
        }
        if (seconds < 86400) {
            return `${Math.floor(seconds / 3600)} hours ago`;
        }

        return "Expired";
    }

    function makePostButton(text, className) {
        const button = document.createElement("button");
        button.type = "button";
        button.className = className;
        button.textContent = text;
        return button;
    }

    async function loadComments(post, commentsContainer, countLabel) {
        commentsContainer.innerHTML = "";

        try {
            const comments = await apiRequest(
                `/api/posts/${post.id}/comments`
            );

            (comments || []).forEach(comment => {
                const item = document.createElement("div");
                item.className = "feed-comment";

                const author = document.createElement("strong");
                author.textContent = comment.userName || "User";

                const content = document.createElement("span");
                content.textContent = ` ${comment.content}`;

                item.append(author, content);
                commentsContainer.appendChild(item);
            });

            post.commentCount = comments?.length || 0;
            countLabel.textContent = `Comments (${post.commentCount})`;

        } catch (error) {
            console.error("Could not load comments:", error);
            commentsContainer.textContent = "Could not load comments.";
        }
    }

    function createPostCard(post) {
        const card = document.createElement("article");
        card.className = "feed-post-card";
        card.dataset.postId = post.id;

        const header = document.createElement("div");
        header.className = "feed-post-header";

        const time = document.createElement("span");
        time.className = "feed-post-date";
        time.textContent = relativeTime(post.createdAt);

        header.appendChild(time);

        // Only the owner sees the delete control.
        if (
            currentProfile &&
            Number(post.userId) === Number(currentProfile.id)
        ) {
            const deleteButton = makePostButton(
                "Delete",
                "feed-delete-button"
            );

            deleteButton.addEventListener("click", async () => {
                if (!confirm("Delete this post for everyone who can see it?")) {
                    return;
                }

                try {
                    await apiRequest(`/api/posts/${post.id}`, "DELETE");

                    card.remove();
                    posts = posts.filter(item => item.id !== post.id);

                    if (!card.parentElement?.querySelector(".feed-post-card")) {
                        card.parentElement?.closest(".feed-photo-group")?.remove();
                    }

                } catch (error) {
                    alert(error.message || "Could not delete this post.");
                }
            });

            header.appendChild(deleteButton);
        }

        // Image and navigation controls.
        const imageWrapper = document.createElement("div");
        imageWrapper.className = "feed-post-image-wrapper";

        const image = document.createElement("img");
        image.className = "feed-post-image";
        image.alt = "Shared post";
        image.loading = "lazy";

        const previousButton = document.createElement("button");
        previousButton.type = "button";
        previousButton.className = "feed-photo-nav feed-photo-prev";
        previousButton.setAttribute("aria-label", "Previous photo");

        const nextButton = document.createElement("button");
        nextButton.type = "button";
        nextButton.className = "feed-photo-nav feed-photo-next";
        nextButton.setAttribute("aria-label", "Next photo");

        function navigatePhoto(direction) {
            const row = card.parentElement;

            if (!row?.classList.contains("feed-photo-row")) return;

            const cards = Array.from(
                row.querySelectorAll(":scope > .feed-post-card")
            );

            const currentIndex = cards.indexOf(card);
            const targetCard = cards[currentIndex + direction];

            if (!targetCard) return;

            targetCard.scrollIntoView({
                behavior: "smooth",
                block: "nearest",
                inline: "start"
            });
        }

        previousButton.addEventListener(
            "click",
            () => navigatePhoto(-1)
        );

        nextButton.addEventListener(
            "click",
            () => navigatePhoto(1)
        );

        imageWrapper.append(image, previousButton, nextButton);

        const caption = document.createElement("p");
        caption.className = "feed-post-caption";
        caption.textContent = post.caption || "";

        const actions = document.createElement("div");
        actions.className = "feed-post-actions";

        const likeButton = makePostButton(
            `${post.likedByMe ? "♥ Liked" : "♡ Like"} (${post.likeCount || 0})`,
            "feed-like-button"
        );

        likeButton.addEventListener("click", async () => {
            likeButton.disabled = true;

            try {
                if (post.likedByMe) {
                    await apiRequest(
                        `/api/posts/${post.id}/like`,
                        "DELETE"
                    );

                    post.likedByMe = false;
                    post.likeCount = Math.max(
                        0,
                        (post.likeCount || 0) - 1
                    );

                } else {
                    await apiRequest(
                        `/api/posts/${post.id}/like`,
                        "POST"
                    );

                    post.likedByMe = true;
                    post.likeCount = (post.likeCount || 0) + 1;
                }

                likeButton.textContent =
                    `${post.likedByMe ? "♥ Liked" : "♡ Like"} (${post.likeCount})`;

            } catch (error) {
                alert(error.message || "Could not update like.");

            } finally {
                likeButton.disabled = false;
            }
        });

        const commentsContainer = document.createElement("div");
        commentsContainer.className = "feed-comments-container";
        commentsContainer.hidden = true;

        const commentsToggle = makePostButton(
            `Comments (${post.commentCount || 0})`,
            "feed-comments-toggle"
        );

        const commentsList = document.createElement("div");
        commentsList.className = "feed-comments-list";

        commentsToggle.addEventListener("click", async () => {
            commentsContainer.hidden = !commentsContainer.hidden;

            if (!commentsContainer.hidden) {
                await loadComments(
                    post,
                    commentsList,
                    commentsToggle
                );
            }
        });

        const commentForm = document.createElement("form");
        commentForm.className = "feed-comment-form";

        const commentInput = document.createElement("input");
        commentInput.type = "text";
        commentInput.maxLength = 500;
        commentInput.placeholder = "Write a comment...";
        commentInput.required = true;

        const commentSubmit = document.createElement("button");
        commentSubmit.type = "submit";
        commentSubmit.textContent = "Send";

        commentForm.append(commentInput, commentSubmit);

        commentForm.addEventListener("submit", async event => {
            event.preventDefault();

            const content = commentInput.value.trim();
            if (!content) return;

            commentSubmit.disabled = true;

            try {
                await apiRequest(
                    `/api/posts/${post.id}/comments`,
                    "POST",
                    { content }
                );

                commentInput.value = "";

                await loadComments(
                    post,
                    commentsList,
                    commentsToggle
                );

            } catch (error) {
                alert(error.message || "Could not add comment.");

            } finally {
                commentSubmit.disabled = false;
            }
        });

        actions.append(likeButton, commentsToggle);
        commentsContainer.append(commentsList, commentForm);

        card.append(
            header,
            imageWrapper,
            caption,
            actions,
            commentsContainer
        );

        if (post.imageUrl) {
            loadProtectedPostImage(image, post.imageUrl);
        }

        return card;
    }

    async function loadPosts(page = 0, append = false) {
        if (!activityFeed) return;

        try {
            const result = await apiRequest(
                `/api/posts?page=${page}&size=20`
            );

            const pagePosts = result.content || [];
            posts = append ? posts.concat(pagePosts) : pagePosts;
            nextPostsPage = result.hasNext ? result.page + 1 : null;

            if (loadMorePostsButton) {
                loadMorePostsButton.hidden = !result.hasNext;
            }

            activityFeed.innerHTML = "";

            if (!posts?.length) {
                const empty = document.createElement("p");
                empty.className = "feed-empty-posts";
                empty.textContent = "No shared posts yet.";
                activityFeed.appendChild(empty);
                return;
            }

            // Group posts by owner, preserving their order.
            const groupedPosts = new Map();

            posts.forEach(post => {
                const userId = post.userId;

                if (!groupedPosts.has(userId)) {
                    groupedPosts.set(userId, []);
                }

                groupedPosts.get(userId).push(post);
            });

            groupedPosts.forEach(userPosts => {
                const group = document.createElement("section");
                group.className = "feed-photo-group";

                const heading = document.createElement("h3");
                heading.className = "feed-photo-group-heading";

                heading.textContent =
                    currentProfile &&
                    Number(userPosts[0].userId) === Number(currentProfile.id)
                        ? "You"
                        : (userPosts[0].userName || "User");

                const row = document.createElement("div");
                row.className = "feed-photo-row";

                userPosts.forEach(post => {
                    row.appendChild(createPostCard(post));
                });

                group.append(heading, row);
                activityFeed.appendChild(group);
            });

        } catch (error) {
            console.error("Could not load posts:", error);
            activityFeed.textContent =
                "Could not load posts. Please refresh.";

            if (loadMorePostsButton) {
                loadMorePostsButton.hidden = true;
            }
        }
    }

    async function refreshFeed() {
        await loadProfile();

        await Promise.all([
            loadFriends(),
            loadIncomingRequests(),
            loadOutgoingRequests(),
            loadPosts()
        ]);
    }

    // Keep the Add Friend button working after friendsList is rebuilt.
    if (friendsList && friendSearchPanel) {
        friendsList.addEventListener("click", event => {
            if (event.target.closest("#addFriendButton")) {
                friendSearchPanel.hidden = !friendSearchPanel.hidden;
            }
        });
    }

    if (friendSearchButton) {
        friendSearchButton.addEventListener("click", () => {
            if (friendSearchTimer) {
                clearTimeout(friendSearchTimer);
            }

            searchFriends();
        });
    }

    if (friendSearchInput) {
        friendSearchInput.addEventListener("input", () => {
            if (friendSearchTimer) {
                clearTimeout(friendSearchTimer);
            }

            const query = friendSearchInput.value.trim();

            if (query.length < 2) {
                friendSearchRequestId++;

                if (friendSearchResults) {
                    friendSearchResults.innerHTML = "";

                    if (query.length === 1) {
                        friendSearchResults.textContent =
                            "Type at least 2 letters to search.";
                    }
                }

                return;
            }

            friendSearchTimer = setTimeout(searchFriends, 300);
        });

        friendSearchInput.addEventListener("keydown", event => {
            if (event.key === "Enter") {
                event.preventDefault();

                if (friendSearchTimer) {
                    clearTimeout(friendSearchTimer);
                }

                searchFriends();
            }
        });
    }

    if (notificationsToggle && notificationsContent) {
        notificationsToggle.addEventListener("click", () => {
            notificationsContent.hidden = !notificationsContent.hidden;

            if (!notificationsContent.hidden) {
                loadIncomingRequests();
            }
        });
    }

    // Initial page load.
    refreshFeed();

    // Check for new incoming friend requests every 10 seconds.
    setInterval(() => {
        loadIncomingRequests();
    }, 10000);
});