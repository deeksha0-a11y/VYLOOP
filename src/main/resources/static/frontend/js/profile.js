
document.addEventListener("DOMContentLoaded", function () {

    loadProfile();

    document.getElementById("editProfileButton")
        ?.addEventListener("click", openEditProfile);

    document.getElementById("accountSettingsButton")
        ?.addEventListener("click", openEditProfile);

    document.getElementById("settingsEditProfileButton")
        ?.addEventListener("click", openEditProfile);

    document.getElementById("closeEditProfileButton")
        ?.addEventListener("click", closeEditProfile);

    document.getElementById("editProfileForm")
        ?.addEventListener("submit", updateProfile);

    document.getElementById("chooseProfilePictureButton")
        ?.addEventListener("click", chooseProfilePicture);

    document.getElementById("profilePictureInput")
        ?.addEventListener("change", previewProfilePicture);

    document.getElementById("saveProfilePictureButton")
        ?.addEventListener("click", saveProfilePicture);

    document.getElementById("removeProfilePictureButton")
        ?.addEventListener("click", removeProfilePicture);

    document.getElementById("settingsButton")
        ?.addEventListener("click", openSettings);

    document.getElementById("openSettingsMenuButton")
        ?.addEventListener("click", openSettings);

    document.getElementById("closeSettingsButton")
        ?.addEventListener("click", closeSettings);

    setupNotificationSettings();

    document.getElementById("logoutButton")
        ?.addEventListener("click", logoutUser);

    document.getElementById("settingsLogoutButton")
        ?.addEventListener("click", logoutUser);
});

const PROFILE_API_ORIGIN =
    window.location.port === "8094"
        ? window.location.origin
        : "http://localhost:8094";

let currentProfile = null;
let selectedProfilePicture = null;
let temporaryPreviewUrl = null;


// LOAD PROFILE
async function loadProfile() {

    const token = localStorage.getItem("accessToken");

    if (!token) {
        alert("Please log in first.");
        window.location.href = "index.html";
        return;
    }

    try {

        const [profileResult, goalsResult] = await Promise.allSettled([
            apiRequest("/api/profile"),
            apiRequest("/api/goals")
        ]);

        if (profileResult.status !== "fulfilled") {
            throw profileResult.reason;
        }

        currentProfile = profileResult.value;

        document.getElementById("profileName").textContent =
            currentProfile.name || "User";

        document.getElementById("profileEmail").textContent =
            currentProfile.email || "";

        document.getElementById("profileBio").textContent =
            currentProfile.bio || "Add a little introduction about yourself.";

        document.getElementById("profilePoints").textContent =
            currentProfile.points ?? 0;

        document.getElementById("profileStreak").textContent =
            currentProfile.streaks ?? 0;

        displayProfilePicture(
            currentProfile.profilePictureUrl,
            currentProfile.name
        );

        document.getElementById("settingsUsername").textContent =
            currentProfile.name || "Not available";

        document.getElementById("settingsEmail").textContent =
            currentProfile.email || "Not available";

        if (goalsResult.status === "fulfilled") {

            document.getElementById("profileGoals").textContent =
                goalsResult.value?.totalElements ?? 0;

        } else {

            console.error("Goals loading error:", goalsResult.reason);

            document.getElementById("profileGoals").textContent = "--";
        }

        // LOAD SCRATCH CARDS AFTER PROFILE POINTS LOAD
        await loadProfileScratchCards();

    } catch (error) {

        console.error("Profile loading error:", error);

        alert("Unable to load profile: " + error.message);
    }
}


// SCRATCH CARDS IN PROFILE
async function loadProfileScratchCards() {

    const container = document.getElementById("profileScratchCards");

    if (!container) {
        console.error(
            "Missing profileScratchCards container in profile.html"
        );
        return;
    }

    container.innerHTML = "<p>Loading scratch cards...</p>";

    try {

        const result = await apiRequest("/api/scratch-cards");

        const cards = result?.cards || [];

        container.replaceChildren();

        if (cards.length === 0) {
            container.innerHTML =
                "<p>No scratch cards are available yet.</p>";
            return;
        }

        const points = Number(result.currentPoints || 0);

        const heading = document.createElement("p");
        heading.className = "scratch-points-summary";
        heading.textContent = `Your points: ${points}`;

        container.appendChild(heading);

        const grid = document.createElement("div");
        grid.className = "scratch-cards-grid";

        cards.forEach(function (card) {

            const cardElement = document.createElement("article");

            cardElement.className = "profile-scratch-card";

            if (card.scratched) {
                cardElement.classList.add("scratched");
            } else if (card.unlocked) {
                cardElement.classList.add("unlocked");
            } else {
                cardElement.classList.add("locked");
            }

            const title = document.createElement("h3");
            title.textContent = card.title || "Mystery Reward";

            const description = document.createElement("p");

            if (card.scratched) {
                description.textContent =
                    card.rewardDescription || "Coupon revealed.";
            } else if (card.unlocked) {
                description.textContent =
                    "You unlocked this reward! Scratch to reveal your coupon.";
            } else {
                description.textContent =
                    "Reach the required points to unlock this card.";
            }

            const status = document.createElement("p");
            status.className = "scratch-card-status";

            if (card.scratched) {
                status.textContent = "Already scratched";
            } else if (card.unlocked) {
                status.textContent = "Unlocked";
            } else {
                status.textContent = "Locked";
            }

            cardElement.append(title, description, status);

            if (card.scratched) {

                if (card.discountValue != null) {
                    const discount = document.createElement("p");

                    discount.textContent =
                        `${card.discountValue}${card.discountType === "PERCENTAGE" ? "%" : ""} discount`;

                    cardElement.appendChild(discount);
                }

                if (card.couponCode) {

                    const code = document.createElement("p");
                    code.textContent = `Coupon code: ${card.couponCode}`;

                    cardElement.appendChild(code);
                }

                if (card.expiryDate) {

                    const expiry = document.createElement("p");

                    expiry.textContent =
                        `Expires: ${new Date(card.expiryDate).toLocaleDateString()}`;

                    cardElement.appendChild(expiry);
                }

                if (card.termsConditions) {

                    const terms = document.createElement("p");
                    terms.textContent = card.termsConditions;

                    cardElement.appendChild(terms);
                }

                if (card.merchantUrl) {

                    const shopLink = document.createElement("a");

                    shopLink.href = card.merchantUrl;
                    shopLink.target = "_blank";
                    shopLink.rel = "noopener noreferrer";
                    shopLink.textContent = "Shop Now";

                    cardElement.appendChild(shopLink);
                }

            } else if (card.unlocked) {

                const scratchButton = document.createElement("button");

                scratchButton.type = "button";
                scratchButton.textContent = "Scratch Card";

                scratchButton.addEventListener("click", function () {
                    scratchProfileCard(card.id, scratchButton);
                });

                cardElement.appendChild(scratchButton);
            }

            grid.appendChild(cardElement);
        });

        container.appendChild(grid);

    } catch (error) {

        console.error("Scratch cards loading error:", error);

        container.innerHTML =
            "<p>Unable to load scratch cards. Please refresh the page.</p>";
    }
}


// SCRATCH A CARD
async function scratchProfileCard(cardId, button) {

    if (button.disabled) return;

    button.disabled = true;
    button.textContent = "Revealing...";

    try {

        await apiRequest(
            `/api/scratch-cards/${cardId}/scratch`,
            "POST"
        );

        await loadProfileScratchCards();

    } catch (error) {

        console.error("Scratch card error:", error);

        alert(error.message || "Unable to scratch this card.");

        button.disabled = false;
        button.textContent = "Scratch Card";
    }
}


// OPEN SETTINGS
function openSettings() {

    if (currentProfile) {

        document.getElementById("settingsUsername").textContent =
            currentProfile.name || "Not available";

        document.getElementById("settingsEmail").textContent =
            currentProfile.email || "Not available";
    }

    loadNotificationSettings();

    document.getElementById("settingsPanel").hidden = false;
}

function closeSettings() {
    document.getElementById("settingsPanel").hidden = true;
}


// NOTIFICATION SETTINGS
const NOTIFICATION_SETTINGS_KEY = "vyloopNotificationPreferences";

function getDefaultNotificationSettings() {
    return {
        reminders: true,
        friends: true,
        posts: true
    };
}

function loadNotificationSettings() {

    let preferences = getDefaultNotificationSettings();

    try {

        const saved = localStorage.getItem(NOTIFICATION_SETTINGS_KEY);

        if (saved) {
            preferences = {
                ...preferences,
                ...JSON.parse(saved)
            };
        }

    } catch (error) {
        console.error("Unable to read notification settings:", error);
    }

    document.getElementById("reminderNotifications").checked =
        preferences.reminders;

    document.getElementById("friendNotifications").checked =
        preferences.friends;

    document.getElementById("postNotifications").checked =
        preferences.posts;
}

function saveNotificationSettings() {

    const preferences = {
        reminders: document.getElementById("reminderNotifications").checked,
        friends: document.getElementById("friendNotifications").checked,
        posts: document.getElementById("postNotifications").checked
    };

    localStorage.setItem(
        NOTIFICATION_SETTINGS_KEY,
        JSON.stringify(preferences)
    );

    document.getElementById("settingsSaveMessage").textContent =
        "Preferences saved on this device.";
}

function setupNotificationSettings() {

    const settingIds = [
        "reminderNotifications",
        "friendNotifications",
        "postNotifications"
    ];

    loadNotificationSettings();

    settingIds.forEach(function (id) {

        document.getElementById(id)
            ?.addEventListener("change", saveNotificationSettings);
    });
}


// OPEN EDIT PROFILE
function openEditProfile() {

    if (!currentProfile) return;

    document.getElementById("settingsPanel").hidden = true;

    document.getElementById("editUsername").value =
        currentProfile.name || "";

    document.getElementById("editEmail").value =
        currentProfile.email || "";

    document.getElementById("editBio").value =
        currentProfile.bio || "";

    document.getElementById("editProfilePanel").hidden = false;

    displayEditPicture(
        currentProfile.profilePictureUrl,
        currentProfile.name
    );
}

function closeEditProfile() {

    document.getElementById("editProfilePanel").hidden = true;

    selectedProfilePicture = null;

    if (temporaryPreviewUrl) {
        URL.revokeObjectURL(temporaryPreviewUrl);
        temporaryPreviewUrl = null;
    }

    document.getElementById("profilePictureInput").value = "";
    document.getElementById("saveProfilePictureButton").hidden = true;

    if (currentProfile) {
        displayEditPicture(
            currentProfile.profilePictureUrl,
            currentProfile.name
        );
    }

    document.getElementById("profilePictureMessage").textContent = "";
}


// PROFILE PICTURE
function displayProfilePicture(pictureUrl, name) {

    const image = document.getElementById("profilePicturePreview");
    const initial = document.getElementById("profileAvatarInitial");

    if (!image || !initial) return;

    if (pictureUrl) {

        image.src = getPictureUrl(pictureUrl);
        image.hidden = false;
        initial.hidden = true;

        image.style.width = "100%";
        image.style.height = "100%";
        image.style.objectFit = "cover";
        image.style.borderRadius = "50%";

    } else {

        image.removeAttribute("src");
        image.hidden = true;

        initial.hidden = false;
        initial.textContent =
            (name || "U").charAt(0).toUpperCase();
    }
}

function displayEditPicture(pictureUrl, name) {

    const image = document.getElementById("editProfileImage");
    const initial = document.getElementById("editProfileInitial");

    if (!image || !initial) return;

    if (pictureUrl) {

        image.src = getPictureUrl(pictureUrl);
        image.hidden = false;
        initial.hidden = true;

    } else {

        image.removeAttribute("src");
        image.hidden = true;

        initial.hidden = false;
        initial.textContent =
            (name || "U").charAt(0).toUpperCase();
    }
}

function getPictureUrl(pictureUrl) {

    if (pictureUrl.startsWith("http")) {
        return pictureUrl;
    }

    return PROFILE_API_ORIGIN + pictureUrl;
}

function chooseProfilePicture() {
    document.getElementById("profilePictureInput").click();
}

function previewProfilePicture(event) {

    const file = event.target.files[0];

    if (!file) return;

    const message = document.getElementById("profilePictureMessage");

    if (!["image/jpeg", "image/png"].includes(file.type)) {
        message.textContent = "Please select a JPG or PNG image.";
        event.target.value = "";
        return;
    }

    if (file.size > 5 * 1024 * 1024) {
        message.textContent = "Image must be 5MB or smaller.";
        event.target.value = "";
        return;
    }

    selectedProfilePicture = file;

    if (temporaryPreviewUrl) {
        URL.revokeObjectURL(temporaryPreviewUrl);
    }

    temporaryPreviewUrl = URL.createObjectURL(file);

    const editImage = document.getElementById("editProfileImage");
    const editInitial = document.getElementById("editProfileInitial");

    editImage.src = temporaryPreviewUrl;
    editImage.hidden = false;
    editInitial.hidden = true;

    const mainImage = document.getElementById("profilePicturePreview");
    const mainInitial = document.getElementById("profileAvatarInitial");

    mainImage.src = temporaryPreviewUrl;
    mainImage.hidden = false;
    mainInitial.hidden = true;

    document.getElementById("saveProfilePictureButton").hidden = false;

    message.textContent = "Preview ready. Click Save Photo.";
}

async function saveProfilePicture() {

    if (!selectedProfilePicture) {
        alert("Please choose a picture first.");
        return;
    }

    const token = localStorage.getItem("accessToken");
    const message = document.getElementById("profilePictureMessage");
    const saveButton = document.getElementById("saveProfilePictureButton");

    const formData = new FormData();
    formData.append("file", selectedProfilePicture);

    saveButton.disabled = true;
    message.textContent = "Uploading picture...";

    try {

        const response = await fetch(
            PROFILE_API_ORIGIN + "/api/profile/picture",
            {
                method: "POST",
                headers: {
                    "Authorization": `Bearer ${token}`
                },
                body: formData
            }
        );

        const responseText = await response.text();

        let result;

        try {
            result = responseText ? JSON.parse(responseText) : null;
        } catch {
            result = responseText;
        }

        if (!response.ok) {
            throw new Error(
                typeof result === "string"
                    ? result
                    : result?.message || "Picture upload failed."
            );
        }

        selectedProfilePicture = null;

        if (temporaryPreviewUrl) {
            URL.revokeObjectURL(temporaryPreviewUrl);
            temporaryPreviewUrl = null;
        }

        document.getElementById("profilePictureInput").value = "";
        saveButton.hidden = true;

        await loadProfile();

        message.textContent = "Profile picture saved successfully!";

    } catch (error) {

        console.error("Picture upload error:", error);
        message.textContent = error.message;

    } finally {
        saveButton.disabled = false;
    }
}

async function removeProfilePicture() {

    if (!currentProfile?.profilePictureUrl && !selectedProfilePicture) {
        alert("You don't have a profile picture to remove.");
        return;
    }

    if (!confirm("Are you sure you want to remove your profile picture?")) {
        return;
    }

    const message = document.getElementById("profilePictureMessage");
    const removeButton = document.getElementById("removeProfilePictureButton");

    removeButton.disabled = true;
    message.textContent = "Removing picture...";

    try {

        await apiRequest("/api/profile/picture", "DELETE");

        selectedProfilePicture = null;

        if (temporaryPreviewUrl) {
            URL.revokeObjectURL(temporaryPreviewUrl);
            temporaryPreviewUrl = null;
        }

        document.getElementById("profilePictureInput").value = "";
        document.getElementById("saveProfilePictureButton").hidden = true;

        await loadProfile();

        message.textContent = "Profile picture removed successfully!";

    } catch (error) {

        console.error("Remove picture error:", error);
        message.textContent = "Unable to remove picture: " + error.message;

    } finally {
        removeButton.disabled = false;
    }
}


// UPDATE PROFILE
async function updateProfile(event) {

    event.preventDefault();

    const name = document.getElementById("editUsername").value.trim();
    const bio = document.getElementById("editBio").value.trim();

    const updateButton = document.getElementById("updateProfileButton");

    if (!name) {
        alert("Please enter your username.");
        return;
    }

    updateButton.disabled = true;
    updateButton.textContent = "Updating...";

    try {

        await apiRequest("/api/profile", "PUT", {
            name: name,
            bio: bio
        });

        await loadProfile();

        alert("Profile updated successfully!");

        closeEditProfile();

    } catch (error) {

        console.error("Profile update error:", error);
        alert("Unable to update profile: " + error.message);

    } finally {

        updateButton.disabled = false;
        updateButton.textContent = "Update";
    }
}


// LOGOUT
async function logoutUser() {

    if (!confirm("Are you sure you want to log out?")) return;

    try {
        await apiRequest("/api/auth/logout", "POST");
    } catch (error) {
        console.error("Logout request error:", error);
    }

    localStorage.removeItem("accessToken");
    localStorage.removeItem("refreshToken");

    window.location.href = "index.html";
}
