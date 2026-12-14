package com.bit235.wiki.service;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.bit235.wiki.model.Article;
import com.bit235.wiki.model.Category;
import com.bit235.wiki.repository.ArticleRepository;

/**
 * Service layer for wiki articles.
 *
 * The controller never talks to the repository directly: every read or write
 * goes through here, which keeps validation and business rules in one place.
 */
@Service
public class ArticleService {

    /** Smallest accepted body, so an empty page cannot be published. */
    public static final int MIN_CONTENT_LENGTH = 20;

    private final ArticleRepository articleRepository;
    private final CategoryService categoryService;

    public ArticleService(ArticleRepository articleRepository, CategoryService categoryService) {
        this.articleRepository = articleRepository;
        this.categoryService = categoryService;
    }

    /** Every article, newest first (articles page and admin console). */
    @Transactional(readOnly = true)
    public List<Article> findAll() {
        return articleRepository.findAllByOrderByCreatedDateDescIdDesc();
    }

    /** The most recent articles, used for the home page preview. */
    @Transactional(readOnly = true)
    public List<Article> findRecent(int limit) {
        return articleRepository.findAllByOrderByCreatedDateDescIdDesc(PageRequest.of(0, Math.max(1, limit)));
    }

    @Transactional(readOnly = true)
    public List<Article> findByCategory(Long categoryId) {
        return articleRepository.findByCategoryIdOrderByCreatedDateDescIdDesc(categoryId);
    }

    @Transactional(readOnly = true)
    public Optional<Article> findById(Long id) {
        return articleRepository.findById(id);
    }

    /**
     * Creates a new article and stamps it with today's date.
     *
     * @throws IllegalArgumentException when the title, body or category is invalid
     */
    @Transactional
    public Article create(String title, String content, Long categoryId) {
        String cleanTitle = validateTitle(title);
        String cleanContent = validateContent(content);
        Category category = requireCategory(categoryId);
        Article article = new Article(cleanTitle, cleanContent, LocalDate.now(), category);
        return articleRepository.save(article);
    }

    /** Updates an existing article. The original created date is preserved. */
    @Transactional
    public Article update(Long id, String title, String content, Long categoryId) {
        Article article = articleRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("That article no longer exists."));
        article.setTitle(validateTitle(title));
        article.setContent(validateContent(content));
        article.setCategory(requireCategory(categoryId));
        return articleRepository.save(article);
    }

    /** Deletes an article by id. */
    @Transactional
    public void delete(Long id) {
        if (!articleRepository.existsById(id)) {
            throw new IllegalArgumentException("That article no longer exists.");
        }
        articleRepository.deleteById(id);
    }

    private String validateTitle(String title) {
        String cleanTitle = title == null ? "" : title.trim();
        if (cleanTitle.isEmpty()) {
            throw new IllegalArgumentException("An article title is required.");
        }
        if (cleanTitle.length() > 150) {
            throw new IllegalArgumentException("An article title cannot be longer than 150 characters.");
        }
        return cleanTitle;
    }

    private String validateContent(String content) {
        String cleanContent = content == null ? "" : content.trim();
        if (cleanContent.length() < MIN_CONTENT_LENGTH) {
            throw new IllegalArgumentException(
                    "An article needs at least " + MIN_CONTENT_LENGTH + " characters of content.");
        }
        return cleanContent;
    }

    private Category requireCategory(Long categoryId) {
        if (categoryId == null) {
            throw new IllegalArgumentException("Please choose a category for the article.");
        }
        return categoryService.findById(categoryId)
                .orElseThrow(() -> new IllegalArgumentException("That category no longer exists."));
    }
}
