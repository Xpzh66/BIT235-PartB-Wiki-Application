package com.bit235.wiki.config;

import java.time.LocalDate;
import java.util.List;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import com.bit235.wiki.model.Article;
import com.bit235.wiki.model.Category;
import com.bit235.wiki.repository.ArticleRepository;
import com.bit235.wiki.repository.CategoryRepository;
import com.bit235.wiki.service.AdminService;

/**
 * Fills the in-memory H2 database on start-up so the marker can open the site and
 * immediately see sample content.
 *
 * Two admin accounts are created:
 *   admin / admin123  - the normal administrator account
 *   1 / 1             - the test account required by the assignment brief
 * Both passwords are stored as BCrypt hashes, never as plain text.
 */
@Component
public class DataInitializer implements CommandLineRunner {

    private final AdminService adminService;
    private final CategoryRepository categoryRepository;
    private final ArticleRepository articleRepository;

    public DataInitializer(AdminService adminService,
                           CategoryRepository categoryRepository,
                           ArticleRepository articleRepository) {
        this.adminService = adminService;
        this.categoryRepository = categoryRepository;
        this.articleRepository = articleRepository;
    }

    @Override
    public void run(String... args) {
        seedAdmins();
        seedContent();
    }

    private void seedAdmins() {
        adminService.createWithHashedPassword("admin", "admin123");
        // Test record requested in the brief: username 1, password 1 (hashed like the others).
        adminService.createWithHashedPassword("1", "1");
    }

    private void seedContent() {
        Category history = categoryRepository.save(new Category("History",
                "Past events, revolutions and the people who shaped them."));
        Category science = categoryRepository.save(new Category("Science",
                "Biology, chemistry, physics and the natural world."));
        Category technology = categoryRepository.save(new Category("Technology",
                "Software, hardware and the ideas behind modern computing."));

        List<Article> articles = List.of(
                new Article("American Revolution",
                        "The American Revolution was an ideological and political revolution that occurred in "
                                + "British America between 1765 and 1791. The Americans in the Thirteen Colonies "
                                + "formed independent states that defeated the British in the American Revolutionary "
                                + "War (1775-1783), gaining independence from the British Crown and establishing the "
                                + "United States as the first nation-state founded on Enlightenment principles of "
                                + "liberal democracy.",
                        LocalDate.of(2023, 3, 20), history),
                new Article("Ants",
                        "Ants are eusocial insects of the family Formicidae and, along with the related wasps and "
                                + "bees, belong to the order Hymenoptera. Ants evolved from vespoid wasp ancestors in "
                                + "the Cretaceous period and diversified after the rise of flowering plants. More than "
                                + "13,800 of an estimated total of 22,000 species have been classified.",
                        LocalDate.of(2023, 3, 22), science),
                new Article("Object-oriented programming",
                        "Object-oriented programming (OOP) is a programming paradigm based on the concept of "
                                + "\"objects\", which can contain data and code. The data is in the form of fields "
                                + "(often known as attributes or properties), and the code is in the form of "
                                + "procedures (often known as methods). A feature of objects is that an object's own "
                                + "procedures can access and often modify the data fields of the object with which "
                                + "they are associated.",
                        LocalDate.of(2023, 4, 2), technology),
                new Article("Spring Boot",
                        "Spring Boot is an opinionated framework that builds on the Spring Framework. It removes "
                                + "most of the manual configuration needed to start a Java web application by "
                                + "providing starter dependencies, an embedded Tomcat server and auto-configuration. "
                                + "Controllers, services and repositories are still written by the developer.",
                        LocalDate.of(2023, 4, 15), technology));

        articleRepository.saveAll(articles);
    }
}
