document.addEventListener("DOMContentLoaded", () => {
    loadScratchCards();
});

let scratchPointsRequired = 50;

async function loadScratchCards() {
    const status = document.getElementById("scratchCardsStatus");
    const grid = document.getElementById("scratchCardsGrid");
    if (!status || !grid) return;

    status.textContent = "Loading scratch cards...";
    grid.replaceChildren();

    try {
        const result = await apiRequest("/api/scratch-cards");
        scratchPointsRequired = result.pointsRequired;
        window.vyloopScratchPoints = result.currentPoints ?? 0;
        document.getElementById("profilePoints").textContent =
            window.vyloopScratchPoints;
        const note = document.querySelector(".scratch-cards-note");
        if (note) {
            note.textContent =
                `Scratch cards unlock at ${scratchPointsRequired} points. Points are not deducted.`;
        }
        status.textContent = result.currentPoints >= result.pointsRequired
            ? `You have ${result.currentPoints} points. Scratch any card once.`
            : `You have ${result.currentPoints} points. Reach ${result.pointsRequired} points to unlock the cards.`;

        result.cards.forEach(card => {
            grid.appendChild(createScratchCard(card));
        });

        if (!result.cards.length) {
            status.textContent = "No scratch cards are available right now.";
        }
    } catch (error) {
        console.error("Scratch cards could not be loaded:", error);
        status.textContent =
            error.message || "Unable to load scratch cards. Please try again.";
    }
}

function createScratchCard(cardData) {
    const card = document.createElement("article");
    card.className = "scratch-card";

    const title = document.createElement("h4");
    title.textContent = cardData.scratched
        ? cardData.title
        : "VYLOOP Mystery Reward";
    card.appendChild(title);

    if (cardData.scratched) {
        card.appendChild(createRevealedReward(cardData));
        return card;
    }

    if (!cardData.unlocked) {
        const locked = document.createElement("div");
        locked.className = "scratch-card-locked";
        locked.textContent =
            `Unlock at ${scratchPointsRequired} points`;
        card.appendChild(locked);
        return card;
    }

    const instructions = document.createElement("p");
    instructions.className = "scratch-card-instructions";
    instructions.textContent = "Scratch with your finger or mouse to reveal.";
    card.appendChild(instructions);

    const canvas = document.createElement("canvas");
    canvas.className = "scratch-card-canvas";
    canvas.setAttribute("aria-label", "Scratch to reveal your reward");
    canvas.setAttribute("role", "img");
    card.appendChild(canvas);

    const message = document.createElement("p");
    message.className = "scratch-card-message";
    message.setAttribute("aria-live", "polite");
    card.appendChild(message);

    window.requestAnimationFrame(() =>
        setupScratchCanvas(canvas, cardData.id, message)
    );
    return card;
}

function createRevealedReward(cardData) {
    const reward = document.createElement("div");
    reward.className = "scratch-card-reward";

    const description = document.createElement("p");
    description.textContent = cardData.rewardDescription || "Reward revealed.";

    const points = document.createElement("strong");
    points.textContent = `+${cardData.rewardPoints || 0} points`;

    const codeLabel = document.createElement("span");
    codeLabel.textContent = "Your coupon code";

    const code = document.createElement("code");
    code.textContent = cardData.couponCode || "";

    const copyButton = document.createElement("button");
    copyButton.type = "button";
    copyButton.textContent = "Copy code";
    copyButton.addEventListener("click", async () => {
        try {
            await navigator.clipboard.writeText(code.textContent);
            copyButton.textContent = "Copied";
        } catch (error) {
            console.error("Could not copy coupon code:", error);
            copyButton.textContent = "Copy unavailable";
        }
    });

    reward.append(description, points, codeLabel, code, copyButton);
    return reward;
}

function setupScratchCanvas(canvas, couponId, message) {
    const context = canvas.getContext("2d", { willReadFrequently: true });
    if (!context) {
        message.textContent = "Scratch cards are unavailable in this browser.";
        return;
    }

    const ratio = Math.min(window.devicePixelRatio || 1, 2);
    const width = canvas.clientWidth || 280;
    const height = canvas.clientHeight || 140;
    canvas.width = Math.round(width * ratio);
    canvas.height = Math.round(height * ratio);
    context.scale(ratio, ratio);

    const cover = context.createLinearGradient(0, 0, width, height);
    cover.addColorStop(0, "#D7B465");
    cover.addColorStop(0.5, "#F2D992");
    cover.addColorStop(1, "#B9903D");
    context.fillStyle = cover;
    context.fillRect(0, 0, width, height);
    context.fillStyle = "#342B17";
    context.font = "700 18px Arial, sans-serif";
    context.textAlign = "center";
    context.textBaseline = "middle";
    context.fillText("Scratch to reveal", width / 2, height / 2);

    let drawing = false;
    let claiming = false;
    let previousPoint = null;

    function pointFromEvent(event) {
        const bounds = canvas.getBoundingClientRect();
        return {
            x: (event.clientX - bounds.left) * width / bounds.width,
            y: (event.clientY - bounds.top) * height / bounds.height
        };
    }

    function scratchAt(point) {
        context.globalCompositeOperation = "destination-out";
        context.lineWidth = 34;
        context.lineCap = "round";
        context.lineJoin = "round";
        context.beginPath();

        if (previousPoint) {
            context.moveTo(previousPoint.x, previousPoint.y);
            context.lineTo(point.x, point.y);
        } else {
            context.moveTo(point.x, point.y);
            context.lineTo(point.x + 0.1, point.y + 0.1);
        }

        context.stroke();
        previousPoint = point;
    }

    canvas.addEventListener("pointerdown", event => {
        if (claiming) return;
        drawing = true;
        previousPoint = null;
        canvas.setPointerCapture(event.pointerId);
        scratchAt(pointFromEvent(event));
        event.preventDefault();
    });

    canvas.addEventListener("pointermove", event => {
        if (!drawing || claiming) return;
        scratchAt(pointFromEvent(event));
        event.preventDefault();
    });

    const finishScratch = async () => {
        if (!drawing) return;
        drawing = false;
        previousPoint = null;

        if (claiming || getScratchCoverage(context, canvas.width, canvas.height) < 0.35) {
            return;
        }

        claiming = true;
        canvas.classList.add("scratch-card-claiming");
        message.textContent = "Revealing your reward...";

        try {
            const result = await apiRequest(
                `/api/scratch-cards/${couponId}/scratch`,
                "POST"
            );
            window.vyloopScratchPoints = result.currentPoints;
            document.getElementById("profilePoints").textContent =
                window.vyloopScratchPoints;
            message.textContent = "Reward revealed!";
            await loadScratchCards();
        } catch (error) {
            console.error("Scratch card claim failed:", error);
            message.textContent =
                error.message || "Unable to claim this card. Try scratching again.";
            claiming = false;
            canvas.classList.remove("scratch-card-claiming");
        }
    };

    canvas.addEventListener("pointerup", finishScratch);
    canvas.addEventListener("pointercancel", finishScratch);
}

function getScratchCoverage(context, width, height) {
    const pixels = context.getImageData(0, 0, width, height).data;
    const stride = 4;
    let transparent = 0;
    let sampled = 0;

    for (let y = 0; y < height; y += stride) {
        for (let x = 0; x < width; x += stride) {
            const alpha = pixels[(y * width + x) * 4 + 3];
            if (alpha < 128) transparent++;
            sampled++;
        }
    }

    return sampled ? transparent / sampled : 0;
}
