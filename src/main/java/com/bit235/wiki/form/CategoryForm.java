package com.bit235.wiki.form;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;

/**
 * Data entered on the create category page.
 */
public class CategoryForm {

    @NotBlank(message = "Please enter a category name.")
    @Size(max = 80, message = "The name cannot be longer than 80 characters.")
    private String name;

    @Size(max = 255, message = "The description cannot be longer than 255 characters.")
    private String description;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }
}
