package com.bit235.wiki.form;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;

/**
 * Data entered on the create / edit article page.
 *
 * Bean Validation annotations give a second line of defence behind the HTML and
 * JavaScript checks: even if the browser checks are bypassed, the controller
 * refuses the request and the form is shown again with an error message.
 */
public class ArticleForm {

    @NotBlank(message = "Please enter a title.")
    @Size(max = 150, message = "The title cannot be longer than 150 characters.")
    private String title;

    @NotBlank(message = "Please write the article content.")
    @Size(min = 20, max = 8000, message = "The content must be between 20 and 8000 characters.")
    private String content;

    @NotNull(message = "Please choose a category.")
    private Long categoryId;

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public Long getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(Long categoryId) {
        this.categoryId = categoryId;
    }
}
