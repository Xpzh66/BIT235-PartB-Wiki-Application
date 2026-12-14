package com.bit235.wiki.repository;

import java.util.List;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import com.bit235.wiki.model.Article;

/**
 * Repository layer for wiki articles.
 * The repository only knows about storage; sorting rules for the pages are
 * expressed here as method names so the service layer stays readable.
 */
public interface ArticleRepository extends JpaRepository<Article, Long> {

    /** All articles, newest first - used by the articles page and admin console. */
    List<Article> findAllByOrderByCreatedDateDescIdDesc();

    /** Newest articles only - used by the home page preview (page size limited by Pageable). */
    List<Article> findAllByOrderByCreatedDateDescIdDesc(Pageable pageable);

    /** Articles that belong to one category, newest first. */
    List<Article> findByCategoryIdOrderByCreatedDateDescIdDesc(Long categoryId);

    long countByCategoryId(Long categoryId);
}
