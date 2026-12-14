package com.bit235.wiki.controller;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.bit235.wiki.model.Category;
import com.bit235.wiki.service.ArticleService;
import com.bit235.wiki.service.CategoryService;

/**
 * Public category pages: the list of categories and the articles inside one category.
 */
@Controller
@RequestMapping("/categories")
public class CategoryController {

    private final CategoryService categoryService;
    private final ArticleService articleService;

    public CategoryController(CategoryService categoryService, ArticleService articleService) {
        this.categoryService = categoryService;
        this.articleService = articleService;
    }

    /** GET /categories - all categories with their article counts. */
    @GetMapping
    public String list(Model model) {
        List<Category> categories = categoryService.findAll();
        // Pre-computed article counts so the view does not have to query inside the loop.
        Map<Long, Long> articleCounts = new HashMap<>();
        for (Category category : categories) {
            articleCounts.put(category.getId(), categoryService.countArticles(category.getId()));
        }
        model.addAttribute("categories", categories);
        model.addAttribute("articleCounts", articleCounts);
        return "categories";
    }

    /** GET /categories/{id} - all articles that belong to one category. */
    @GetMapping("/{id}")
    public String view(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        Category category = categoryService.findById(id).orElse(null);
        if (category == null) {
            redirectAttributes.addFlashAttribute("errorMessage", "That category could not be found.");
            return "redirect:/categories";
        }
        model.addAttribute("category", category);
        model.addAttribute("articles", articleService.findByCategory(id));
        return "category";
    }
}
