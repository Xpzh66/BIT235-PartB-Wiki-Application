package com.bit235.wiki.model;

import java.time.LocalDate;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.Table;

/**
 * Article - one wiki page.
 *
 * Each article belongs to exactly one Category, and a Category can hold many
 * articles, so the relationship is many-to-one from the article side.
 */
@Entity
@Table(name = "article")
public class Article {

    /** Number of characters shown on the home page preview. */
    public static final int PREVIEW_LENGTH = 140;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "title", nullable = false, length = 150)
    private String title;

    /** Body text of the wiki page. */
    @Column(name = "content", nullable = false, length = 8000)
    private String content;

    @Column(name = "created_date", nullable = false)
    private LocalDate createdDate;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "category_id", nullable = false)
    private Category category;

    protected Article() {
        // Required by JPA
    }

    public Article(String title, String content, LocalDate createdDate, Category category) {
        this.title = title;
        this.content = content;
        this.createdDate = createdDate;
        this.category = category;
    }

    /**
     * Builds the short teaser used on the home page and the article lists.
     * A single space is collapsed so the preview stays one readable line.
     *
     * @return at most PREVIEW_LENGTH characters, ending with "..." when cut
     */
    public String getPreview() {
        if (content == null) {
            return "";
        }
        String normalised = content.replaceAll("\\s+", " ").trim();
        if (normalised.length() <= PREVIEW_LENGTH) {
            return normalised;
        }
        // Cut at the last complete word so the teaser does not end mid-word.
        String cut = normalised.substring(0, PREVIEW_LENGTH);
        int lastSpace = cut.lastIndexOf(' ');
        if (lastSpace > PREVIEW_LENGTH / 2) {
            cut = cut.substring(0, lastSpace);
        }
        return cut.trim() + "...";
    }

    public Long getId() {
        return id;
    }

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

    public LocalDate getCreatedDate() {
        return createdDate;
    }

    public void setCreatedDate(LocalDate createdDate) {
        this.createdDate = createdDate;
    }

    public Category getCategory() {
        return category;
    }

    public void setCategory(Category category) {
        this.category = category;
    }
}
