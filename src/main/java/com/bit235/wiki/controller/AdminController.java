package com.bit235.wiki.controller;

import javax.validation.Valid;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.bit235.wiki.form.ArticleForm;
import com.bit235.wiki.form.CategoryForm;
import com.bit235.wiki.model.Article;
import com.bit235.wiki.service.ArticleService;
import com.bit235.wiki.service.CategoryService;

/**
 * Admin console: the CRUD workflow for articles plus category creation.
 *
 * Every method here is protected by AdminAuthInterceptor, so only a logged-in
 * admin can reach these mappings.
 */
@Controller
@RequestMapping("/admin")
public class AdminController {

    private final ArticleService articleService;
    private final CategoryService categoryService;

    public AdminController(ArticleService articleService, CategoryService categoryService) {
        this.articleService = articleService;
        this.categoryService = categoryService;
    }

    /** GET /admin - console overview listing every article with Edit / Delete actions. */
    @GetMapping
    public String dashboard(Model model) {
        model.addAttribute("articles", articleService.findAll());
        model.addAttribute("categories", categoryService.findAll());
        return "admin/dashboard";
    }

    /** GET /admin/articles/new - empty create form. */
    @GetMapping("/articles/new")
    public String showCreateForm(Model model) {
        if (!model.containsAttribute("articleForm")) {
            model.addAttribute("articleForm", new ArticleForm());
        }
        model.addAttribute("categories", categoryService.findAll());
        model.addAttribute("editing", false);
        return "admin/article-form";
    }

    /** POST /admin/articles - validates and stores a new article, then returns to the console. */
    @PostMapping("/articles")
    public String createArticle(@Valid @ModelAttribute("articleForm") ArticleForm form,
                                BindingResult bindingResult,
                                Model model,
                                RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("categories", categoryService.findAll());
            model.addAttribute("editing", false);
            return "admin/article-form";
        }
        try {
            Article article = articleService.create(form.getTitle(), form.getContent(), form.getCategoryId());
            redirectAttributes.addFlashAttribute("successMessage",
                    "Article \"" + article.getTitle() + "\" was created.");
            return "redirect:/admin";
        } catch (IllegalArgumentException ex) {
            model.addAttribute("formError", ex.getMessage());
            model.addAttribute("categories", categoryService.findAll());
            model.addAttribute("editing", false);
            return "admin/article-form";
        }
    }

    /** GET /admin/articles/{id}/edit - edit form filled with the current values. */
    @GetMapping("/articles/{id}/edit")
    public String showEditForm(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        Article article = articleService.findById(id).orElse(null);
        if (article == null) {
            redirectAttributes.addFlashAttribute("errorMessage", "That article could not be found.");
            return "redirect:/admin";
        }
        if (!model.containsAttribute("articleForm")) {
            ArticleForm form = new ArticleForm();
            form.setTitle(article.getTitle());
            form.setContent(article.getContent());
            form.setCategoryId(article.getCategory().getId());
            model.addAttribute("articleForm", form);
        }
        model.addAttribute("article", article);
        model.addAttribute("categories", categoryService.findAll());
        model.addAttribute("editing", true);
        return "admin/article-form";
    }

    /** POST /admin/articles/{id} - saves the changes made on the edit form. */
    @PostMapping("/articles/{id}")
    public String updateArticle(@PathVariable Long id,
                                @Valid @ModelAttribute("articleForm") ArticleForm form,
                                BindingResult bindingResult,
                                Model model,
                                RedirectAttributes redirectAttributes) {
        Article existing = articleService.findById(id).orElse(null);
        if (existing == null) {
            redirectAttributes.addFlashAttribute("errorMessage", "That article could not be found.");
            return "redirect:/admin";
        }
        if (bindingResult.hasErrors()) {
            model.addAttribute("article", existing);
            model.addAttribute("categories", categoryService.findAll());
            model.addAttribute("editing", true);
            return "admin/article-form";
        }
        try {
            articleService.update(id, form.getTitle(), form.getContent(), form.getCategoryId());
            redirectAttributes.addFlashAttribute("successMessage", "The article was updated.");
            return "redirect:/admin";
        } catch (IllegalArgumentException ex) {
            model.addAttribute("formError", ex.getMessage());
            model.addAttribute("article", existing);
            model.addAttribute("categories", categoryService.findAll());
            model.addAttribute("editing", true);
            return "admin/article-form";
        }
    }

    /** GET /admin/articles/{id}/delete - confirmation page shown before anything is removed. */
    @GetMapping("/articles/{id}/delete")
    public String showDeleteConfirmation(@PathVariable Long id, Model model,
                                         RedirectAttributes redirectAttributes) {
        Article article = articleService.findById(id).orElse(null);
        if (article == null) {
            redirectAttributes.addFlashAttribute("errorMessage", "That article could not be found.");
            return "redirect:/admin";
        }
        model.addAttribute("article", article);
        return "admin/delete-confirm";
    }

    /** POST /admin/articles/{id}/delete - performs the delete after the admin confirms. */
    @PostMapping("/articles/{id}/delete")
    public String deleteArticle(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            articleService.delete(id);
            redirectAttributes.addFlashAttribute("successMessage", "The article was deleted.");
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        }
        return "redirect:/admin";
    }

    /** GET /admin/categories/new - create category form. */
    @GetMapping("/categories/new")
    public String showCreateCategoryForm(Model model) {
        if (!model.containsAttribute("categoryForm")) {
            model.addAttribute("categoryForm", new CategoryForm());
        }
        return "admin/category-form";
    }

    /** POST /admin/categories - stores a new category. */
    @PostMapping("/categories")
    public String createCategory(@Valid @ModelAttribute("categoryForm") CategoryForm form,
                                 BindingResult bindingResult,
                                 Model model,
                                 RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            return "admin/category-form";
        }
        try {
            categoryService.create(form.getName(), form.getDescription());
            redirectAttributes.addFlashAttribute("successMessage",
                    "Category \"" + form.getName().trim() + "\" was created.");
            return "redirect:/admin";
        } catch (IllegalArgumentException ex) {
            model.addAttribute("formError", ex.getMessage());
            return "admin/category-form";
        }
    }
}
