
import "./firebase.js";

import {
    getMessaging,
    getToken,
    onMessage
} from "https://www.gstatic.com/firebasejs/11.0.2/firebase-messaging.js";

const app = window.firebaseApp;

if (!app) {
    throw new Error("Firebase app is not initialized!");
}

const messaging = getMessaging(app);

const VAPID_KEY = "BD_Exu4O7k08pkxJvjS4TZ3JwaKAnTxQg5aLcu8JaVv_xWR_SxTE4SNssL7zE0RbL6S90MJnlJk1E4bPeIQ3m0Q";

async function enableVYLOOPNotifications() {
    try {
        // Check login first
        const accessToken = localStorage.getItem("accessToken");

        if (!accessToken) {
            alert("Please log in before enabling notifications.");
            return null;
        }

        if (!("Notification" in window) ||
            !("serviceWorker" in navigator)) {
            throw new Error("Browser notifications are not supported.");
        }

        // Request browser permission
        const permission = await Notification.requestPermission();

        if (permission !== "granted") {
            console.log("Notification permission not granted.");
            return null;
        }

        // Register the Firebase service worker
        const registration = await navigator.serviceWorker.register(
            "/frontend/firebase-messaging-sw.js",
            { scope: "/frontend/" }
        );

        await navigator.serviceWorker.ready;

        // Generate FCM token
        const token = await getToken(messaging, {
            vapidKey: VAPID_KEY,
            serviceWorkerRegistration: registration
        });

        if (!token) {
            throw new Error("Firebase did not generate an FCM token.");
        }

        // Register token with Spring Boot
        const response = await fetch("/api/fcm/register-token", {
            method: "POST",
            headers: {
                "Content-Type": "application/json",
                "Authorization": `Bearer ${accessToken}`
            },
            body: JSON.stringify({ token })
        });

        if (!response.ok) {
            throw new Error(
                `Backend error ${response.status}: ${await response.text()}`
            );
        }

        console.log("VYLOOP FCM token registered successfully.");

        return token;

    } catch (error) {
        console.error("FCM registration error:", error);
        return null;
    }
}

window.enableVYLOOPNotifications = enableVYLOOPNotifications;

// Receive notifications while VYLOOP is open
onMessage(messaging, async (payload) => {
    console.log("Foreground notification:", payload);

    const title = payload.notification?.title || "VYLOOP";

    const options = {
        body: payload.notification?.body ||
            "You have a new notification!"
    };

    if (Notification.permission === "granted") {
        const registration = await navigator.serviceWorker.ready;
        await registration.showNotification(title, options);
    }
});

// Enable Notifications button
document.addEventListener("DOMContentLoaded", () => {
    const button = document.getElementById("enableNotifications");

    if (!button) return;

    button.addEventListener("click", async () => {
        button.disabled = true;
        button.textContent = "Enabling...";

        const token = await enableVYLOOPNotifications();

        button.disabled = false;
        button.textContent = "Enable Notifications";

        if (token) {
            alert("VYLOOP notifications enabled successfully!");
        } else {
            alert("Unable to enable notifications. Please check the console.");
        }
    });
});

console.log("VYLOOP Firebase Messaging initialized!");
