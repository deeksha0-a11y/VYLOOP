
(() => {
    "use strict";

    const $ = (id) => document.getElementById(id);

    let currentCards = [];
    let currentPoints = 0;
    let activeScratchId = null;
    let scratchInProgress = false;
    let claimInProgress = false;

    const escapeHtml = (value) =>
        String(value ?? "").replace(/[&<>"']/g, char => ({
            "&": "&amp;",
            "<": "&lt;",
            ">": "&gt;",
            '"': "&quot;",
            "'": "&#39;"
        }[char]));

    function setStatus(message) {
        const status = $("scratchCardsStatus");
        if (status) status.textContent = message || "";
    }

    function getMilestone(card) {
        return Number(card.milestonePoints || 0);
    }

    function renderCards(cards, points) {
        const grid = $("scratchCardsGrid");
        if (!grid) return;

        grid.replaceChildren();

        if (!cards.length) {
            setStatus("No scratch cards are available yet.");
            return;
        }

        setStatus("");

        cards.forEach((card, index) => {
            const milestone = getMilestone(card);
            const unlocked = Boolean(card.unlocked) && points >= milestone;
            const scratched = Boolean(card.scratched);

            const article = document.createElement("article");
            article.className = [
                "reward-card",
                unlocked ? "available" : "locked",
                scratched ? "revealed" : ""
            ].join(" ");

            let cardContent = "";

            if (scratched) {
                const productName = card.productName || card.title || "Your product";
                const productUrl = card.productUrl || "";
                const imageUrl = card.productImageUrl || "";

                cardContent = `
                    <div class="revealed-product">
                        ${imageUrl ? `
                            <img
                                class="revealed-product-image"
                                src="${escapeHtml(imageUrl)}"
                                alt="${escapeHtml(productName)}"
                                loading="lazy"
                            >
                        ` : ""}

                        <div class="revealed-product-details">
                            <span class="revealed-label">PRODUCT REVEALED</span>
                            <h4>${escapeHtml(productName)}</h4>
                            <p>Your product card has been revealed.</p>

                            ${productUrl ? `
                                <a
                                    class="product-link"
                                    href="${escapeHtml(productUrl)}"
                                    target="_blank"
                                    rel="noopener noreferrer"
                                >View product ↗</a>
                            ` : `
                                <span class="product-link-disabled">
                                    Product link unavailable
                                </span>
                            `}
                        </div>
                    </div>
                `;
            } else if (unlocked) {
                cardContent = `
                    <div class="scratch-inline-area">
                        <div class="scratch-inline-underlay">
                            <strong>VYLOOP</strong>
                            <span>YOUR PRODUCT</span>
                            <small>Scratch to reveal</small>
                        </div>
                        <canvas
                            class="inline-scratch-canvas"
                            data-card-id="${escapeHtml(card.id)}"
                            aria-label="Scratch to reveal your product"
                        ></canvas>
                    </div>
                    <p class="scratch-instruction">
                        Scratch the silver surface to reveal your product.
                    </p>
                `;
            } else {
                cardContent = `
                    <div class="locked-card-cover">
                        <span class="locked-symbol">✦</span>
                        <strong>LOCKED</strong>
                        <small>Reach ${milestone} points</small>
                    </div>
                `;
            }

            article.innerHTML = `
                <div class="card-copy">
                    <div class="card-heading-row">
                        <div>
                            <span class="card-number">PRODUCT CARD ${index + 1}</span>
                            <h3>${scratched ? "Your reward" : "Mystery product"}</h3>
                        </div>
                        <span class="milestone-tag">${milestone} points</span>
                    </div>

                    <div class="card-meta">
                        <span class="state-tag">
                            ${scratched ? "Revealed" : unlocked ? "Unlocked" : "Locked"}
                        </span>
                    </div>
                </div>

                ${cardContent}
            `;

            grid.appendChild(article);
        });

        initialiseScratchSurfaces();
    }

    function initialiseScratchSurfaces() {
        document.querySelectorAll(".inline-scratch-canvas").forEach(canvas => {
            prepareCanvas(canvas);

            canvas.addEventListener("pointerdown", event => {
                if (claimInProgress) return;

                activeScratchId = canvas.dataset.cardId;
                scratchInProgress = true;

                canvas.setPointerCapture?.(event.pointerId);
                scratchAt(canvas, event);
            });

            canvas.addEventListener("pointermove", event => {
                if (!scratchInProgress || claimInProgress) return;
                if (activeScratchId !== canvas.dataset.cardId) return;

                scratchAt(canvas, event);
            });

            canvas.addEventListener("pointerup", async () => {
                if (!scratchInProgress) return;

                scratchInProgress = false;

                if (activeScratchId !== canvas.dataset.cardId) return;

                if (getScratchCoverage(canvas) >= 0.40) {
                    await claimScratch(canvas.dataset.cardId);
                }
            });

            canvas.addEventListener("pointercancel", () => {
                scratchInProgress = false;
            });
        });
    }

    function prepareCanvas(canvas) {
        const rect = canvas.getBoundingClientRect();
        const ratio = Math.max(1, window.devicePixelRatio || 1);

        canvas.width = Math.round(rect.width * ratio);
        canvas.height = Math.round(rect.height * ratio);

        const context = canvas.getContext("2d", {
            willReadFrequently: true
        });

        if (!context) return;

        context.setTransform(ratio, 0, 0, ratio, 0, 0);

        const gradient = context.createLinearGradient(
            0, 0, rect.width, rect.height
        );

        gradient.addColorStop(0, "#bfc5c1");
        gradient.addColorStop(0.45, "#f5f6f4");
        gradient.addColorStop(1, "#aeb7b1");

        context.fillStyle = gradient;
        context.fillRect(0, 0, rect.width, rect.height);

        context.fillStyle = "#65736a";
        context.textAlign = "center";
        context.font = "800 15px Arial";
        context.fillText("SCRATCH HERE", rect.width / 2, rect.height / 2 - 4);

        context.font = "12px Arial";
        context.fillText(
            "to reveal your product",
            rect.width / 2,
            rect.height / 2 + 17
        );
    }

    function scratchAt(canvas, event) {
        const context = canvas.getContext("2d");
        if (!context) return;

        const rect = canvas.getBoundingClientRect();
        const x = event.clientX - rect.left;
        const y = event.clientY - rect.top;

        context.globalCompositeOperation = "destination-out";
        context.beginPath();
        context.arc(x, y, 20, 0, Math.PI * 2);
        context.fill();
    }

    function getScratchCoverage(canvas) {
        const context = canvas.getContext("2d", {
            willReadFrequently: true
        });

        if (!context) return 0;

        const pixels = context.getImageData(
            0, 0, canvas.width, canvas.height
        ).data;

        let transparent = 0;
        let sampled = 0;

        for (let i = 3; i < pixels.length; i += 4 * 12) {
            sampled++;

            if (pixels[i] < 40) {
                transparent++;
            }
        }

        return sampled ? transparent / sampled : 0;
    }

    async function claimScratch(cardId) {
        if (claimInProgress) return;

        claimInProgress = true;
        setStatus("Revealing your product...");

        try {
            await window.apiRequest(
                `/api/scratch-cards/${encodeURIComponent(cardId)}/scratch`,
                "POST"
            );

            await loadScratchCards();

            setStatus("Your product has been revealed!");
        } catch (error) {
            setStatus(
                error?.message || "Unable to reveal the product. Please try again."
            );
        } finally {
            claimInProgress = false;
            activeScratchId = null;
        }
    }

    function updateProfilePoints(points) {
        const pointsElement = $("profilePoints");

        if (pointsElement) {
            pointsElement.textContent = points;
        }
    }

    async function loadScratchCards() {
        try {
            if (typeof window.apiRequest !== "function") {
                throw new Error("api.js did not load correctly.");
            }

            const response = await window.apiRequest("/api/scratch-cards");
            const data = response?.data ?? response;

            currentPoints = Number(data?.currentPoints ?? 0);
            currentCards = Array.isArray(data?.cards) ? data.cards : [];

            updateProfilePoints(currentPoints);
            renderCards(currentCards, currentPoints);

        } catch (error) {
            setStatus(
                error?.message || "Couldn't load scratch cards. Please refresh the page."
            );
        }
    }

    if (document.readyState === "loading") {
        document.addEventListener("DOMContentLoaded", loadScratchCards);
    } else {
        loadScratchCards();
    }
})();
