package com.bit235.wiki.service;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.bit235.wiki.model.Category;
import com.bit235.wiki.repository.ArticleRepository;
import com.bit235.wiki.repository.CategoryRepository;

/**
 * Service layer for categories.
 * Categories are created from the admin console and then used to group articles.
 */
@Service
public class CategoryService {

    private final CategoryRepository categoryRepository;
    private final ArticleRepository articleRepository;

    public CategoryService(CategoryRepository categoryRepository, ArticleRepository articleRepository) {
        this.categoryRepository = categoryRepository;
        this.articleRepository = articleRepository;
    }

    @Transactional(readOnly = true)
    public List<Category> findAll() {
        return categoryRepository.findAllByOrderByNameAsc();
    }

    @Transactional(readOnly = true)
    public Optional<Category> findById(Long id) {
        return categoryRepository.findById(id);
    }

    /** Number of articles in a category, shown on the categories page. */
    @Transactional(readOnly = true)
    public long countArticles(Long categoryId) {
        return articleRepository.countByCategoryId(categoryId);
    }

    /**
     * Creates a category. Names are unique and compared ignoring case so the
     * wiki does not end up with "History" and "history" side by side.
     */
    @Transactional
    public Category create(String name, String description) {
        String cleanName = name == null ? "" : name.trim();
        if (cleanName.isEmpty()) {
            throw new IllegalArgumentException("A category name is required.");
        }
        if (cleanName.length() > 80) {
            throw new IllegalArgumentException("A category name cannot be longer than 80 characters.");
        }
        if (categoryRepository.existsByNameIgnoreCase(cleanName)) {
            throw new IllegalArgumentException("The category \"" + cleanName + "\" already exists.");
        }
        String cleanDescription = description == null ? "" : description.trim();
        return categoryRepository.save(new Category(cleanName, cleanDescription));
    }
}
