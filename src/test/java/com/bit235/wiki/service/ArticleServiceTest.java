package com.bit235.wiki.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.LocalDate;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import com.bit235.wiki.model.Article;
import com.bit235.wiki.model.Category;

/**
 * Tests article creation, the home page preview text and input validation.
 */
@SpringBootTest
@Transactional
class ArticleServiceTest {

    @Autowired
    private ArticleService articleService;

    @Autowired
    private CategoryService categoryService;

    private Category category;

    @BeforeEach
    void setUp() {
        category = categoryService.create("Test Category " + System.nanoTime(),
                "Category used by the unit tests.");
    }

    @Test
    void createArticleSavesContentAndStampsToday() {
        Article article = articleService.create("Spring Boot basics",
                "Spring Boot removes most of the manual configuration of a Java web application.",
                category.getId());

        assertThat(article.getId()).isNotNull();
        assertThat(article.getTitle()).isEqualTo("Spring Boot basics");
        assertThat(article.getCategory().getId()).isEqualTo(category.getId());
        assertThat(article.getCreatedDate()).isEqualTo(LocalDate.now());
        assertThat(articleService.findAll()).anyMatch(a -> a.getId().equals(article.getId()));
    }

    @Test
    void previewIsShortenedForLongArticles() {
        String longContent = "The American Revolution was an ideological and political revolution that occurred "
                + "in British America between 1765 and 1791. The Americans in the Thirteen Colonies formed "
                + "independent states that defeated the British in the American Revolutionary War.";

        Article article = articleService.create("American Revolution", longContent, category.getId());

        assertThat(article.getPreview()).endsWith("...");
        // 140 characters plus the three dots of the ellipsis
        assertThat(article.getPreview().length()).isLessThanOrEqualTo(Article.PREVIEW_LENGTH + 3);
    }

    @Test
    void shortArticleIsNotShortened() {
        Article article = articleService.create("Ants", "Ants are eusocial insects of the family Formicidae.",
                category.getId());

        assertThat(article.getPreview()).isEqualTo("Ants are eusocial insects of the family Formicidae.");
        assertThat(article.getPreview()).doesNotEndWith("...");
    }

    @Test
    void invalidArticleInputIsRejected() {
        // Empty title
        assertThrows(IllegalArgumentException.class,
                () -> articleService.create("   ", "A body that is definitely long enough to be saved.",
                        category.getId()));

        // Content shorter than the minimum
        assertThrows(IllegalArgumentException.class,
                () -> articleService.create("Too short", "Not enough text", category.getId()));

        // Missing category
        assertThrows(IllegalArgumentException.class,
                () -> articleService.create("No category", "A body that is definitely long enough to be saved.",
                        null));
    }

    @Test
    void deleteRemovesTheArticle() {
        Article article = articleService.create("Temporary page",
                "This page is created only so that the delete operation can be tested.",
                category.getId());

        articleService.delete(article.getId());

        assertThat(articleService.findById(article.getId())).isEmpty();
    }
}
