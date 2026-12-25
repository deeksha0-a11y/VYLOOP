
import { initializeApp } from "https://www.gstatic.com/firebasejs/11.0.2/firebase-app.js";

import {
    getAnalytics,
    isSupported
} from "https://www.gstatic.com/firebasejs/11.0.2/firebase-analytics.js";

import {
    getAuth,
    createUserWithEmailAndPassword,
    signInWithEmailAndPassword,
    RecaptchaVerifier,
    signInWithPhoneNumber
} from "https://www.gstatic.com/firebasejs/11.0.2/firebase-auth.js";

import {
    getFirestore,
    doc,
    setDoc
} from "https://www.gstatic.com/firebasejs/11.0.2/firebase-firestore.js";

// Firebase configuration
const firebaseConfig = {
    apiKey: "AIzaSyCMlUsfvGyHjLMfEC0CrgfQRH0h3rhHyjs",
    authDomain: "vyloop-3e127.firebaseapp.com",
    projectId: "vyloop-3e127",
    storageBucket: "vyloop-3e127.firebasestorage.app",
    messagingSenderId: "636134624291",
    appId: "1:636134624291:web:aa3c1c711bed94d23f7596",
    measurementId: "G-Z4P68PQD9K"
};

// Initialize Firebase
const app = initializeApp(firebaseConfig);

// Initialize Authentication and Firestore
const auth = getAuth(app);
const db = getFirestore(app);

// Make Firebase available globally
window.firebaseApp = app;

// Initialize Analytics when supported
isSupported().then((supported) => {
    if (supported) {
        getAnalytics(app);
    }
});

// Export existing and new authentication functions
export {
    app,
    auth,
    db,
    doc,
    setDoc,
    createUserWithEmailAndPassword,
    signInWithEmailAndPassword,
    RecaptchaVerifier,
    signInWithPhoneNumber
};

console.log("VYLOOP Firebase connected successfully!");
