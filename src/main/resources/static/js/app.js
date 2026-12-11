// =========================================================
// SHARED SCRIPT (every page)
//   1. Open a pop-up form and fill it
//   2. Close pop-ups
//   3. "Are you sure?" before deleting / ending
//   4. Payment form: show the "paid" fields only when needed
// =========================================================

/** A date as "2026-11-29" (local time). */
function toDateText(date) {
    const month = String(date.getMonth() + 1).padStart(2, "0");
    const day = String(date.getDate()).padStart(2, "0");
    return date.getFullYear() + "-" + month + "-" + day;
}


// ===== 1. Open a pop-up form =====
// <button data-dialog="unitDialog" data-id="5" data-unit-number="Apt 101">
//   -> opens <dialog id="unitDialog"> and puts 5 in name="id", "Apt 101" in name="unitNumber".
//   (data-unit-number becomes "unitNumber" in JavaScript, the same as the input name)
// Without data-* values the form opens empty (= add new).
document.querySelectorAll("[data-dialog]").forEach(button => {
    button.addEventListener("click", () => {
        const dialog = document.getElementById(button.dataset.dialog);
        const form = dialog.querySelector("form");

        // Empty the form first (but keep the security token and fixed values)
        form.reset();
        form.querySelectorAll("input[type=hidden]:not([data-fixed]):not([name=_csrf])").forEach(input => input.value = "");

        // Put each data-* value in the field with the same name
        for (const [name, value] of Object.entries(button.dataset)) {
            const field = form.elements[name];
            if (field && field.type !== "file") field.value = value;
        }

        // Optional title, e.g. data-title="Renew"
        const title = dialog.querySelector("[data-title]");
        if (title && button.dataset.title) title.textContent = button.dataset.title;

        // Date fields marked data-today: today when empty, and not in the future
        form.querySelectorAll("[data-today]").forEach(input => {
            if (!input.value) input.value = toDateText(new Date());
            input.max = toDateText(new Date());
        });

        showPaidFields(form);
        dialog.showModal();
    });
});


// ===== 2. Close a pop-up: "Cancel" button, or a click on the dark background =====
document.querySelectorAll("dialog").forEach(dialog => {
    dialog.querySelectorAll("[data-close]").forEach(button => button.addEventListener("click", () => dialog.close()));
    dialog.addEventListener("click", event => { if (event.target === dialog) dialog.close(); });
});


// ===== 3. "Are you sure?" =====
// <form data-confirm="Delete Apt 101?"> asks before sending.
document.querySelectorAll("form[data-confirm]").forEach(form => {
    form.addEventListener("submit", event => {
        if (!confirm(form.dataset.confirm)) event.preventDefault();
    });
});


// ===== 4. Payment form =====
// Date paid, amount paid and method are needed only for "Paid (recorded)".
function showPaidFields(form) {
    const state = form.elements["state"];
    const paidFields = form.querySelector(".paid-fields");
    if (state && paidFields) paidFields.hidden = state.value !== "Paid";
}
document.querySelectorAll("select[name=state]").forEach(select => {
    select.addEventListener("change", () => showPaidFields(select.form));
});
