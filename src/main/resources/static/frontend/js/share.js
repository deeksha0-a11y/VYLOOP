
document.addEventListener("DOMContentLoaded", () => {
    const photoInput = document.getElementById("photoInput");
    const photoPreview = document.getElementById("photoPreview");
    const takePhotoButton = document.getElementById("takePhotoButton");
    const uploadPhotoButton = document.getElementById("uploadPhotoButton");
    const capturePhotoButton = document.getElementById("capturePhotoButton");
    const closeCameraButton = document.getElementById("closeCameraButton");
    const retakePhotoButton = document.getElementById("retakePhotoButton");
    const cameraContainer = document.getElementById("cameraContainer");
    const cameraPreview = document.getElementById("cameraPreview");
    const photoCanvas = document.getElementById("photoCanvas");
    const shareButton = document.getElementById("shareButton");
    const shareMessage = document.getElementById("shareMessage");
    const caption = document.getElementById("shareCaption");

    const friendPicker = document.getElementById("friendPicker");
    const shareFriendList = document.getElementById("shareFriendList");
    const selectedFriendsCount =
        document.getElementById("selectedFriendsCount");

    const audienceRadios = document.querySelectorAll(
        'input[name="shareAudience"]'
    );

    let cameraStream = null;
    let selectedPhoto = null;
    let selectedPhotoUrl = null;
    let isPublishing = false;
    let friendsLoaded = false;

    // -------------------------------
    // BASIC HELPERS
    // -------------------------------

    function showMessage(message, isError = false) {
        if (!shareMessage) return;

        shareMessage.textContent = message;
        shareMessage.style.color = isError ? "#c62828" : "#1F5C46";
    }

    function getErrorMessage(error) {
        return error?.message || "Something went wrong. Please try again.";
    }

    function getAudience() {
        const selected = document.querySelector(
            'input[name="shareAudience"]:checked'
        );

        return selected?.value === "choose"
            ? "SELECTED_FRIENDS"
            : "ALL_FRIENDS";
    }

    function getFriendUserId(friend) {
        return (
            friend.otherUserId ??
            friend.userId ??
            friend.friendId ??
            friend.id ??
            friend.otherUser?.id
        );
    }

    function getFriendName(friend) {
        return (
            friend.otherUserName ||
            friend.name ||
            friend.otherUser?.name ||
            "Friend"
        );
    }

    // -------------------------------
    // CAMERA
    // -------------------------------

    function stopCamera() {
        if (cameraStream) {
            cameraStream.getTracks().forEach(track => track.stop());
            cameraStream = null;
        }

        if (cameraPreview) {
            cameraPreview.srcObject = null;
        }

        if (cameraContainer) {
            cameraContainer.hidden = true;
        }
    }

    if (takePhotoButton) {
        takePhotoButton.addEventListener("click", async () => {
            if (!navigator.mediaDevices?.getUserMedia) {
                showMessage(
                    "Camera access is unavailable. Use localhost or HTTPS, or upload a photo.",
                    true
                );
                return;
            }

            try {
                stopCamera();

                cameraStream = await navigator.mediaDevices.getUserMedia({
                    video: { facingMode: { ideal: "environment" } },
                    audio: false
                });

                cameraPreview.srcObject = cameraStream;
                cameraContainer.hidden = false;

                await cameraPreview.play();

                showMessage("Camera is ready. Capture your photo.");

            } catch (error) {
                console.error("Camera error:", error);
                stopCamera();

                showMessage(
                    "Could not open the camera. Check browser permission or upload a photo instead.",
                    true
                );
            }
        });
    }

    // -------------------------------
    // PHOTO PREVIEW
    // -------------------------------

    function showPhoto(file) {
        if (!file || !file.type.startsWith("image/")) {
            showMessage("Please choose a valid image.", true);
            return;
        }

        if (file.size > 10 * 1024 * 1024) {
            showMessage("Please choose an image smaller than 10 MB.", true);
            return;
        }

        stopCamera();

        if (selectedPhotoUrl) {
            URL.revokeObjectURL(selectedPhotoUrl);
        }

        selectedPhoto = file;
        selectedPhotoUrl = URL.createObjectURL(file);

        photoPreview.replaceChildren();

        const image = document.createElement("img");
        image.src = selectedPhotoUrl;
        image.alt = "Photo preview";
        image.style.maxWidth = "100%";
        image.style.height = "auto";
        image.style.borderRadius = "12px";

        photoPreview.appendChild(image);

        if (retakePhotoButton) {
            retakePhotoButton.hidden = false;
        }

        showMessage("Photo ready. Add a caption before sharing.");
    }

    if (capturePhotoButton) {
        capturePhotoButton.addEventListener("click", () => {
            if (!cameraStream || !cameraPreview.videoWidth) {
                showMessage("Camera is not ready yet.", true);
                return;
            }

            photoCanvas.width = cameraPreview.videoWidth;
            photoCanvas.height = cameraPreview.videoHeight;

            const context = photoCanvas.getContext("2d");

            context.drawImage(
                cameraPreview,
                0,
                0,
                photoCanvas.width,
                photoCanvas.height
            );

            photoCanvas.toBlob(blob => {
                if (!blob) {
                    showMessage("Could not capture the photo. Try again.", true);
                    return;
                }

                const photoFile = new File(
                    [blob],
                    `vyloop-photo-${Date.now()}.jpg`,
                    { type: "image/jpeg" }
                );

                showPhoto(photoFile);

            }, "image/jpeg", 0.9);
        });
    }

    if (closeCameraButton) {
        closeCameraButton.addEventListener("click", () => {
            stopCamera();
            showMessage("Camera closed.");
        });
    }

    if (uploadPhotoButton) {
        uploadPhotoButton.addEventListener("click", () => {
            stopCamera();
            photoInput.click();
        });
    }

    if (photoInput) {
        photoInput.addEventListener("change", () => {
            const file = photoInput.files?.[0];

            if (file) {
                showPhoto(file);
            }
        });
    }

    if (retakePhotoButton) {
        retakePhotoButton.addEventListener("click", () => {
            photoInput.value = "";
            selectedPhoto = null;

            if (selectedPhotoUrl) {
                URL.revokeObjectURL(selectedPhotoUrl);
                selectedPhotoUrl = null;
            }

            photoPreview.replaceChildren();

            const placeholder = document.createElement("p");
            placeholder.textContent = "Your photo preview will appear here";
            photoPreview.appendChild(placeholder);

            retakePhotoButton.hidden = true;

            showMessage("Choose or capture another photo.");
        });
    }

    // -------------------------------
    // FRIEND SELECTION
    // -------------------------------

    function updateSelectedCount() {
        if (!selectedFriendsCount || !shareFriendList) return;

        const count = shareFriendList.querySelectorAll(
            'input[name="recipientIds"]:checked'
        ).length;

        selectedFriendsCount.textContent =
            `${count} ${count === 1 ? "friend" : "friends"} selected`;
    }

    function setFriendPickerVisible(visible) {
        if (!friendPicker) return;

        friendPicker.hidden = !visible;
        friendPicker.style.display = visible ? "block" : "none";
    }

    async function loadFriendsForSharing() {
        if (!shareFriendList) {
            showMessage("Friend selection area is missing.", true);
            return;
        }

        shareFriendList.replaceChildren();

        const loading = document.createElement("p");
        loading.textContent = "Loading friends...";
        shareFriendList.appendChild(loading);

        try {
            let response = await apiRequest("/api/friends");

            // Support both array and wrapped API responses.
            const friends = Array.isArray(response)
                ? response
                : response?.friends ||
                  response?.data ||
                  response?.content ||
                  [];

            shareFriendList.replaceChildren();

            if (!Array.isArray(friends) || friends.length === 0) {
                const empty = document.createElement("p");
                empty.textContent =
                    "You have no accepted friends yet. Add friends from the Feed page.";

                shareFriendList.appendChild(empty);
                friendsLoaded = true;
                updateSelectedCount();
                return;
            }

            let addedCount = 0;

            friends.forEach(friend => {
                const userId = getFriendUserId(friend);

                if (userId == null) return;

                const label = document.createElement("label");
                label.className = "share-friend-option";

                const checkbox = document.createElement("input");
                checkbox.type = "checkbox";
                checkbox.name = "recipientIds";
                checkbox.value = String(userId);

                const name = document.createElement("span");
                name.textContent = getFriendName(friend);

                label.append(checkbox, name);
                shareFriendList.appendChild(label);

                checkbox.addEventListener("change", updateSelectedCount);

                addedCount++;
            });

            if (addedCount === 0) {
                const empty = document.createElement("p");
                empty.textContent =
                    "No selectable friends were returned by the server.";
                shareFriendList.appendChild(empty);
            }

            friendsLoaded = true;
            updateSelectedCount();

        } catch (error) {
            console.error("Could not load friends:", error);

            shareFriendList.replaceChildren();

            const message = document.createElement("p");
            message.textContent = getErrorMessage(error);
            shareFriendList.appendChild(message);

            showMessage("Could not load your friends. Please try again.", true);
        }
    }

    // Set initial audience visibility.
    setFriendPickerVisible(getAudience() === "SELECTED_FRIENDS");

    // Listen for both audience options.
    audienceRadios.forEach(radio => {
        radio.addEventListener("change", async () => {
            const selectedAudience = getAudience();
            const choosingFriends =
                selectedAudience === "SELECTED_FRIENDS";

            setFriendPickerVisible(choosingFriends);

            if (choosingFriends && !friendsLoaded) {
                await loadFriendsForSharing();
            }

            showMessage("");
        });
    });

    // -------------------------------
    // PUBLISH POST
    // -------------------------------

    async function publishPost() {
        if (isPublishing) return;

        if (!selectedPhoto) {
            showMessage("Please capture or upload a photo first.", true);
            return;
        }

        const token = localStorage.getItem("accessToken");

        if (!token) {
            showMessage("Please log in again to share a post.", true);
            return;
        }

        const audience = getAudience();
        const formData = new FormData();

        formData.append("image", selectedPhoto);
        formData.append("caption", caption.value.trim());
        formData.append("audience", audience);

        if (audience === "SELECTED_FRIENDS") {
            const selectedIds = [
                ...shareFriendList.querySelectorAll(
                    'input[name="recipientIds"]:checked'
                )
            ].map(checkbox => checkbox.value);

            if (selectedIds.length === 0) {
                showMessage("Please select at least one friend.", true);
                return;
            }

            selectedIds.forEach(id => {
                formData.append("recipientIds", id);
            });
        }

        isPublishing = true;
        shareButton.disabled = true;
        shareButton.textContent = "Publishing...";

        try {
            const response = await fetch("/api/posts", {
                method: "POST",
                headers: {
                    Authorization: `Bearer ${token}`
                },
                body: formData
            });

            const result = await response.json().catch(() => null);

            if (!response.ok) {
                throw new Error(
                    result?.message ||
                    result?.error ||
                    `Publishing failed (${response.status})`
                );
            }

            showMessage("Your post was published successfully!");

            selectedPhoto = null;
            photoInput.value = "";
            caption.value = "";

            if (selectedPhotoUrl) {
                URL.revokeObjectURL(selectedPhotoUrl);
                selectedPhotoUrl = null;
            }

            photoPreview.replaceChildren();

            const placeholder = document.createElement("p");
            placeholder.textContent = "Your photo preview will appear here";
            photoPreview.appendChild(placeholder);

            retakePhotoButton.hidden = true;

            if (shareFriendList) {
                shareFriendList.querySelectorAll(
                    'input[name="recipientIds"]'
                ).forEach(checkbox => {
                    checkbox.checked = false;
                });
            }

            updateSelectedCount();

            setTimeout(() => {
                window.location.href = "feed.html";
            }, 1000);

        } catch (error) {
            console.error("Post publishing error:", error);
            showMessage(getErrorMessage(error), true);

        } finally {
            isPublishing = false;
            shareButton.disabled = false;
            shareButton.textContent = "Share";
        }
    }

    if (shareButton) {
        shareButton.addEventListener("click", publishPost);
    }

    // -------------------------------
    // CAPTION HEIGHT
    // -------------------------------

    if (caption) {
        caption.addEventListener("input", function () {
            this.style.height = "54px";
            this.style.height = `${this.scrollHeight}px`;
        });
    }

    // Stop camera when leaving the page.
    window.addEventListener("beforeunload", stopCamera);
});
