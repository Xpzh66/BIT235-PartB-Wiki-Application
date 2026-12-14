package com.bit235.wiki.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.bit235.wiki.model.Article;
import com.bit235.wiki.service.ArticleService;

/**
 * Public article pages: the list of all articles and a single article.
 * Editing and deleting live in the admin controller, not here.
 */
@Controller
@RequestMapping("/articles")
public class ArticleController {

    private final ArticleService articleService;

    public ArticleController(ArticleService articleService) {
        this.articleService = articleService;
    }

    /** GET /articles - every article, newest first. */
    @GetMapping
    public String list(Model model) {
        model.addAttribute("articles", articleService.findAll());
        return "articles";
    }

    /** GET /articles/{id} - one wiki page. */
    @GetMapping("/{id}")
    public String view(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        Article article = articleService.findById(id).orElse(null);
        if (article == null) {
            redirectAttributes.addFlashAttribute("errorMessage", "That article could not be found.");
            return "redirect:/articles";
        }
        model.addAttribute("article", article);
        return "article";
    }
}
