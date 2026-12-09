"use strict";

const form = document.getElementById("point-form");
const canvas = document.getElementById("graph");
const context = canvas.getContext("2d");
const xInput = document.getElementById("x-input");
const yInput = document.getElementById("y-input");
const rInput = document.getElementById("r-input");
const radiusButtons = document.querySelectorAll("[data-radius]");
const requestError = document.getElementById("request-error");
const graphStatus = document.getElementById("graph-status");
const historyBody = document.getElementById("history-body");
const graphLimit = 6;
const center = canvas.width / 2;
const scale = center / graphLimit;
let pendingGraphCheck = Promise.resolve();

function drawGraph() {
    const radius = Number(rInput.value);
    const area = (radius || 5) * scale;
    context.clearRect(0, 0, canvas.width, canvas.height);
    context.fillStyle = "#3399ff";

    context.beginPath();
    context.moveTo(center, center);
    context.lineTo(center, center - area / 2);
    context.lineTo(center + area / 2, center);
    context.closePath();
    context.fill();

    context.beginPath();
    context.moveTo(center, center);
    context.arc(center, center, area, Math.PI, Math.PI / 2, true);
    context.closePath();
    context.fill();

    context.fillRect(center, center, area, area / 2);

    const axisStart = 20;
    const axisEnd = canvas.width - axisStart;
    context.beginPath();
    context.moveTo(axisStart, center);
    context.lineTo(axisEnd, center);
    context.lineTo(axisEnd - 8, center - 5);
    context.moveTo(axisEnd, center);
    context.lineTo(axisEnd - 8, center + 5);
    context.moveTo(center, axisEnd);
    context.lineTo(center, axisStart);
    context.lineTo(center - 5, axisStart + 8);
    context.moveTo(center, axisStart);
    context.lineTo(center + 5, axisStart + 8);
    context.strokeStyle = "#222";
    context.lineWidth = 1.5;
    context.stroke();

    const marks = radius ? [-5, -4, -3, -2, -1, 1, 2, 3, 4, 5] : [-5, -2.5, 2.5, 5];
    const labels = radius ? marks.map(String) : ["−R", "−R/2", "R/2", "R"];
    context.fillStyle = "#222";
    context.font = "14px sans-serif";
    context.textBaseline = "middle";
    for (const [index, mark] of marks.entries()) {
        const x = center + mark * scale;
        const y = center - mark * scale;
        context.beginPath();
        context.moveTo(x, center - 4);
        context.lineTo(x, center + 4);
        context.moveTo(center - 4, y);
        context.lineTo(center + 4, y);
        context.stroke();
        context.textAlign = "center";
        context.fillText(labels[index], x, center + 18);
        context.textAlign = "left";
        context.fillText(labels[index], center + 10, y);
    }
    context.fillText("0", center - 15, center + 18);
    context.fillText("x", axisEnd - 2, center - 14);
    context.fillText("y", center + 10, axisStart);

    for (const row of historyBody.rows) {
        if (Number(row.dataset.r) !== radius) {
            continue;
        }
        const x = center + Number(row.dataset.x) * scale;
        const y = center - Number(row.dataset.y) * scale;
        context.beginPath();
        context.arc(x, y, 4, 0, 2 * Math.PI);
        context.fillStyle = row.dataset.hit === "true" ? "green" : "#b00020";
        context.fill();
        context.strokeStyle = "white";
        context.lineWidth = 1;
        context.stroke();
    }
}

function showGraphStatus(message, isError = false) {
    graphStatus.textContent = message;
    graphStatus.classList.toggle("error", isError);
}

for (const button of radiusButtons) {
    button.addEventListener("click", () => {
        rInput.value = button.dataset.radius;
        for (const option of radiusButtons) {
            option.setAttribute("aria-pressed", String(option === button));
        }
        requestError.textContent = "";
        showGraphStatus("");
        drawGraph();
    });
}

for (const input of [xInput, yInput]) {
    input.addEventListener("input", () => {
        input.removeAttribute("aria-invalid");
        requestError.textContent = "";
    });
}

form.addEventListener("submit", (event) => {
    requestError.textContent = "";
    const y = yInput.value.trim();
    const integerPart = Number(y.replace(/^[+-]/, "").split(/[.,]/)[0]);
    const yLimit = y.startsWith("-") ? 5 : 3;
    const decimalPattern = /^[+-]?(?:\d+(?:[.,]\d*)?|[.,]\d+)$/;

    let invalidInput;
    if (xInput.value === "") {
        requestError.textContent = "Выберите X.";
        invalidInput = xInput;
    } else if (!decimalPattern.test(y) || y.length > 32 || integerPart >= yLimit) {
        requestError.textContent = "Введите Y строго между −5 и 3.";
        invalidInput = yInput;
    } else if (rInput.value === "") {
        requestError.textContent = "Выберите радиус R.";
        invalidInput = radiusButtons[0];
    }

    if (invalidInput) {
        event.preventDefault();
        if (invalidInput === xInput || invalidInput === yInput) {
            invalidInput.setAttribute("aria-invalid", "true");
        }
        invalidInput.focus();
    }
});

canvas.addEventListener("click", (event) => {
    const radius = rInput.value;
    if (radius === "") {
        showGraphStatus("Невозможно определить координаты точки. Сначала выберите радиус R.", true);
        return;
    }
    const bounds = canvas.getBoundingClientRect();
    const canvasX = (event.clientX - bounds.left) * canvas.width / bounds.width;
    const canvasY = (event.clientY - bounds.top) * canvas.height / bounds.height;
    const x = (canvasX - center) / scale;
    const y = (center - canvasY) / scale;
    pendingGraphCheck = pendingGraphCheck.then(() => checkGraphPoint(x, y, radius));
});

async function checkGraphPoint(x, y, radius) {
    showGraphStatus("Проверяем точку…");
    try {
        const body = new URLSearchParams({
            x: x.toFixed(3),
            y: y.toFixed(3),
            r: radius,
            source: "graph"
        });
        const response = await fetch(form.action, {method: "POST", body});
        const page = new DOMParser().parseFromString(await response.text(), "text/html");
        const updatedHistory = page.getElementById("history-body");
        const result = page.getElementById("latest-result");

        if (!response.ok || !updatedHistory || !result) {
            const error = page.getElementById("request-error")?.textContent.trim();
            showGraphStatus(error || "Сервер не вернул результат проверки.", true);
            return;
        }

        historyBody.replaceChildren(...updatedHistory.rows);
        drawGraph();
        const outcome = result.dataset.hit === "true" ? "попадание" : "промах";
        showGraphStatus(`Точка (${result.dataset.x}; ${result.dataset.y}) при R = ${result.dataset.r} — ${outcome}.`);
    } catch {
        showGraphStatus("Не удалось получить результат проверки.", true);
    }
}

drawGraph();
