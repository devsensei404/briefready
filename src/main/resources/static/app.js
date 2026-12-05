const MAX_CHARS = 4000;

const requestInput = document.getElementById("request-input");
const charCount = document.getElementById("char-count");
const reviewBtn = document.getElementById("review-btn");
const clearBtn = document.getElementById("clear-btn");
const errorMessage = document.getElementById("error-message");
const statusLive = document.getElementById("status-live");
const notice = document.getElementById("notice");
const results = document.getElementById("results");
const originalText = document.getElementById("original-text");
const reviewList = document.getElementById("review-list");
const vagueList = document.getElementById("vague-list");
const briefText = document.getElementById("brief-text");
const checklistText = document.getElementById("checklist-text");
const questionsList = document.getElementById("questions-list");
const copyQuestionsBtn = document.getElementById("copy-questions-btn");

const STATUS_CLASS = { MISSING: "missing", UNCLEAR: "unclear", CONFIRMED: "confirmed" };

function updateCharCount() {
    const len = requestInput.value.length;
    const tooLong = len > MAX_CHARS;
    charCount.textContent = tooLong
        ? `${len} / ${MAX_CHARS} - too long`
        : `${len} / ${MAX_CHARS}`;
    reviewBtn.disabled = len === 0 || tooLong;
}

function showError(message) {
    errorMessage.textContent = message;
    errorMessage.hidden = false;
    statusLive.textContent = message;
}

function clearError() {
    errorMessage.hidden = true;
    errorMessage.textContent = "";
}

function setLoading(isLoading) {
    reviewBtn.textContent = isLoading ? "Reviewing…" : "Review";
    if (isLoading) {
        reviewBtn.disabled = true;
        statusLive.textContent = "Reviewing your request.";
    } else {
        updateCharCount();
    }
}

async function callApi(requestText) {
    let response;
    try {
        response = await fetch("/api/review", {
            method: "POST",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify({ request: requestText })
        });
    } catch (err) {
        throw new Error("Could not reach the server. Check your connection and try again.");
    }
    let data;
    try {
        data = await response.json();
    } catch (err) {
        throw new Error("The server sent an unexpected response.");
    }
    if (!response.ok) {
        throw new Error(data.message || "Something went wrong.");
    }
    return data;
}

function findMatchRanges(text, quotedItems) {
    const ranges = [];
    const lowerText = text.toLowerCase();
    const longestFirst = [...quotedItems].sort(
        (a, b) => (b.quote || "").length - (a.quote || "").length
    );
    for (const entry of longestFirst) {
        if (!entry.quote) continue;
        const start = lowerText.indexOf(entry.quote.toLowerCase());
        if (start === -1) continue;
        const end = start + entry.quote.length;
        const overlaps = ranges.some((r) => start < r.end && end > r.start);
        if (overlaps) continue;
        ranges.push({ start, end, className: entry.className });
    }
    ranges.sort((a, b) => a.start - b.start);
    return ranges;
}

function buildHighlightedText(container, text, items, vagueTerms) {
    container.textContent = "";
    const quotedItems = items
        .filter((item) => item.quote)
        .map((item) => ({ quote: item.quote, className: `hl hl-${STATUS_CLASS[item.status] || "unclear"}` }));
    const quotedVague = vagueTerms
        .filter((term) => term.quote)
        .map((term) => ({ quote: term.quote, className: "hl hl-unclear" }));
    const ranges = findMatchRanges(text, [...quotedItems, ...quotedVague]);

    let cursor = 0;
    for (const range of ranges) {
        if (range.start > cursor) {
            container.appendChild(document.createTextNode(text.slice(cursor, range.start)));
        }
        const span = document.createElement("span");
        span.className = range.className;
        span.textContent = text.slice(range.start, range.end);
        container.appendChild(span);
        cursor = range.end;
    }
    if (cursor < text.length) {
        container.appendChild(document.createTextNode(text.slice(cursor)));
    }
}

function buildReviewList(items) {
    reviewList.textContent = "";
    for (const item of items) {
        const li = document.createElement("li");
        li.className = "review-item";

        const topic = document.createElement("div");
        topic.className = "review-item-topic";
        topic.textContent = item.topic;
        li.appendChild(topic);

        const status = document.createElement("span");
        status.className = `status-label status-${STATUS_CLASS[item.status] || "unclear"}`;
        status.textContent = item.status;
        li.appendChild(status);

        if (item.quote) {
            const quote = document.createElement("div");
            quote.className = "review-item-quote";
            quote.textContent = `"${item.quote}"`;
            li.appendChild(quote);
        }

        const note = document.createElement("div");
        note.className = "review-item-note";
        note.textContent = item.note;
        li.appendChild(note);

        reviewList.appendChild(li);
    }
}

function buildVagueList(vagueTerms) {
    vagueList.textContent = "";
    for (const term of vagueTerms) {
        const li = document.createElement("li");
        li.className = "vague-item";

        const topic = document.createElement("div");
        topic.className = "review-item-topic";
        topic.textContent = term.term;
        li.appendChild(topic);

        const note = document.createElement("div");
        note.className = "review-item-note";
        note.textContent = term.why;
        li.appendChild(note);

        vagueList.appendChild(li);
    }
}

function buildQuestionsList(questions) {
    questionsList.textContent = "";
    for (const question of questions) {
        const li = document.createElement("li");
        li.className = "question-item";

        const priority = document.createElement("span");
        priority.className = "question-priority";
        priority.textContent = `[${question.priority}]`;
        li.appendChild(priority);

        li.appendChild(document.createTextNode(question.text));
        questionsList.appendChild(li);
    }
}

function renderResults(data) {
    buildHighlightedText(originalText, data.original, data.items, data.vagueTerms);
    buildReviewList(data.items);
    buildVagueList(data.vagueTerms);
    briefText.value = data.brief;
    checklistText.value = data.checklist.join("\n");
    buildQuestionsList(data.questions);

    notice.hidden = false;
    results.hidden = false;
    results.scrollIntoView({ behavior: "smooth", block: "start" });
}

async function handleReview() {
    const text = requestInput.value.trim();
    clearError();

    if (text.length === 0) {
        showError("Paste a request before reviewing.");
        return;
    }
    if (text.length > MAX_CHARS) {
        showError(`The request is too long. Limit is ${MAX_CHARS} characters.`);
        return;
    }

    setLoading(true);
    try {
        const data = await callApi(text);
        renderResults(data);
        statusLive.textContent = "Review complete.";
    } catch (err) {
        showError(err.message || "Something went wrong.");
    } finally {
        setLoading(false);
    }
}

function handleClear() {
    requestInput.value = "";
    updateCharCount();
    clearError();
    results.hidden = true;
    notice.hidden = true;
    requestInput.focus();
}

async function copyTextTo(button, text) {
    let copied = false;
    try {
        await navigator.clipboard.writeText(text);
        copied = true;
    } catch (err) {
        copied = copyWithFallback(text);
    }
    flashButton(button, copied ? "Copied" : "Copy failed");
}

function copyWithFallback(text) {
    const temp = document.createElement("textarea");
    temp.value = text;
    temp.style.position = "fixed";
    temp.style.opacity = "0";
    document.body.appendChild(temp);
    temp.select();
    const ok = document.execCommand("copy");
    document.body.removeChild(temp);
    return ok;
}

function flashButton(button, message) {
    const original = button.textContent;
    button.textContent = message;
    setTimeout(() => {
        button.textContent = original;
    }, 2000);
}

function setupCopyButtons() {
    document.querySelectorAll(".copy-btn").forEach((button) => {
        button.addEventListener("click", () => {
            const targetId = button.getAttribute("data-copy-target");
            const target = document.getElementById(targetId);
            copyTextTo(button, target.value);
        });
    });

    copyQuestionsBtn.addEventListener("click", () => {
        const lines = Array.from(questionsList.children).map((li, index) => {
            const text = li.textContent.replace(/^\[[A-Z]+\]\s*/, "");
            return `${index + 1}. ${text}`;
        });
        copyTextTo(copyQuestionsBtn, lines.join("\n"));
    });
}

requestInput.addEventListener("input", updateCharCount);
reviewBtn.addEventListener("click", handleReview);
clearBtn.addEventListener("click", handleClear);
setupCopyButtons();
updateCharCount();