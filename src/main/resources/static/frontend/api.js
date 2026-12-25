
const isLocalFrontend =
    ["localhost", "127.0.0.1"].includes(window.location.hostname)
    && window.location.port !== "8094";
const API_BASE_URL = isLocalFrontend
    ? "http://localhost:8094"
    : "";

const PUBLIC_ENDPOINTS = [
    "/api/auth/register",
    "/api/auth/login",
    "/api/auth/verify-email"
];

async function apiRequest(endpoint, method = "GET", data = null) {

    const options = {
        method,
        headers: {
            "Content-Type": "application/json"
        }
    };

    const isPublicEndpoint = PUBLIC_ENDPOINTS.some(
        path => endpoint.split("?")[0] === path
    );

    const token = localStorage.getItem("accessToken");

    if (token && !isPublicEndpoint) {
        options.headers["Authorization"] = `Bearer ${token}`;
    }

    if (data !== null) {
        options.body = JSON.stringify(data);
    }

    const response = await fetch(`${API_BASE_URL}${endpoint}`, options);

    const responseText = await response.text();

    let result;

    try {
        result = responseText ? JSON.parse(responseText) : null;
    } catch {
        result = responseText;
    }

    if (!response.ok) {
        const message = typeof result === "string"
            ? result
            : result?.error
                || result?.message
                || (Array.isArray(result?.errors)
                    ? result.errors.join(", ")
                    : `Request failed (${response.status})`);

        throw new Error(message);
    }

    return result;
}

window.apiRequest = apiRequest;
