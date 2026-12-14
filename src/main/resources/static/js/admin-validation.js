/*
 * BIT235 Wiki - client-side validation for the article form.
 *
 * Why this file exists:
 *  - the HTML attributes (required / minlength / maxlength) already stop the most
 *    obvious mistakes, but they accept a title made of spaces only;
 *  - this script trims the values, checks the real length and shows an inline
 *    message, so an invalid form is never sent to the server (fewer server calls);
 *  - when the input is valid the admin is asked to confirm the save.
 */
(function () {
    "use strict";

    var MIN_TITLE_LENGTH = 5;
    var MIN_CONTENT_LENGTH = 20;

    var form = document.getElementById("articleForm");
    if (!form) {
        return;
    }

    var titleInput = document.getElementById("title");
    var contentInput = document.getElementById("content");
    var categorySelect = document.getElementById("categoryId");

    var titleError = document.getElementById("titleError");
    var contentError = document.getElementById("contentError");
    var categoryError = document.getElementById("categoryError");

    function showError(element, message) {
        if (element) {
            element.textContent = message;
            element.classList.add("visible");
        }
    }

    function clearError(element) {
        if (element) {
            element.classList.remove("visible");
        }
    }

    // Returns true when the title is acceptable.
    function validateTitle() {
        var value = titleInput.value.trim();
        if (value.length < MIN_TITLE_LENGTH) {
            showError(titleError, "Please enter a title of at least " + MIN_TITLE_LENGTH + " characters.");
            titleInput.classList.add("input-invalid");
            return false;
        }
        clearError(titleError);
        titleInput.classList.remove("input-invalid");
        return true;
    }

    function validateContent() {
        var value = contentInput.value.trim();
        if (value.length < MIN_CONTENT_LENGTH) {
            showError(contentError, "The content must be at least " + MIN_CONTENT_LENGTH + " characters long.");
            contentInput.classList.add("input-invalid");
            return false;
        }
        clearError(contentError);
        contentInput.classList.remove("input-invalid");
        return true;
    }

    function validateCategory() {
        if (!categorySelect.value) {
            showError(categoryError, "Please choose a category.");
            return false;
        }
        clearError(categoryError);
        return true;
    }

    // Check the fields while typing so the admin sees the problem early.
    titleInput.addEventListener("blur", validateTitle);
    contentInput.addEventListener("blur", validateContent);
    categorySelect.addEventListener("change", validateCategory);

    form.addEventListener("submit", function (event) {
        var titleOk = validateTitle();
        var contentOk = validateContent();
        var categoryOk = validateCategory();

        if (!titleOk || !contentOk || !categoryOk) {
            event.preventDefault();
            return;
        }

        // Ask for confirmation before the changes are sent to the controller.
        var confirmed = window.confirm("Save these changes to the wiki?");
        if (!confirmed) {
            event.preventDefault();
        }
    });
}());
