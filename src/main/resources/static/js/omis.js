const filters = document.querySelector("[data-filter-form]");
if (filters) {
    filters.querySelectorAll("select").forEach(select =>
        select.addEventListener("change", () => filters.requestSubmit()));
}

const chat = document.querySelector("[data-chat]");
if (chat) chat.scrollTop = chat.scrollHeight;

const compose = document.querySelector("[data-send]");
if (compose) {
    compose.addEventListener("submit", () => {
        const button = compose.querySelector("button");
        button.disabled = true;
        button.textContent = "Отправка…";
        compose.setAttribute("aria-busy", "true");
    });
}
