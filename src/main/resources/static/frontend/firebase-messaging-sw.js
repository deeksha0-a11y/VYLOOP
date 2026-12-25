
importScripts(
    "https://www.gstatic.com/firebasejs/11.0.2/firebase-app-compat.js"
);

importScripts(
    "https://www.gstatic.com/firebasejs/11.0.2/firebase-messaging-compat.js"
);

firebase.initializeApp({
    apiKey: "AIzaSyCMlUsfvGyHjLMfEC0CrgfQRH0h3rhHyjs",
    authDomain: "vyloop-3e127.firebaseapp.com",
    projectId: "vyloop-3e127",
    storageBucket: "vyloop-3e127.firebasestorage.app",
    messagingSenderId: "636134624291",
    appId: "1:636134624291:web:aa3c1c711bed94d23f7596",
    measurementId: "G-Z4P68PQD9K"
});

const messaging = firebase.messaging();

messaging.onBackgroundMessage((payload) => {
    console.log("VYLOOP background notification:", payload);

    const title = payload.notification?.title || "VYLOOP";

    self.registration.showNotification(title, {
        body: payload.notification?.body ||
            "You have a new notification!"
    });
});

// Activate updated service worker
self.addEventListener("install", event => {
    event.waitUntil(self.skipWaiting());
});

self.addEventListener("activate", event => {
    event.waitUntil(self.clients.claim());
});

// Handle notification clicks
self.addEventListener("notificationclick", event => {
    event.notification.close();

    event.waitUntil(
        clients.matchAll({
            type: "window",
            includeUncontrolled: true
        }).then(clientList => {
            for (const client of clientList) {
                if (client.url.startsWith(self.registration.scope)) {
                    return client.focus();
                }
            }

            return clients.openWindow(
                new URL("home.html", self.registration.scope).href
            );
        })
    );
});
