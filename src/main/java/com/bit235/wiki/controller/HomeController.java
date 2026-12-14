package com.bit235.wiki.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import com.bit235.wiki.service.ArticleService;

/**
 * Public entry point of the application.
 * It shows a short preview of the most recent articles with a "Read more" link.
 */
@Controller
public class HomeController {

    /** Number of articles previewed on the home page. */
    private static final int RECENT_ARTICLE_COUNT = 3;

    private final ArticleService articleService;

    public HomeController(ArticleService articleService) {
        this.articleService = articleService;
    }

    @GetMapping("/")
    public String home(Model model) {
        // The controller asks the service for data, then places it in the model
        // so Thymeleaf can render it in the view.
        model.addAttribute("recentArticles", articleService.findRecent(RECENT_ARTICLE_COUNT));
        return "home";
    }
}
