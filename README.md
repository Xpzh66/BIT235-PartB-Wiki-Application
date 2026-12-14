# BIT235 Assessment 2 – Part B: Wiki Content Management and Admin Console

A Spring Boot MVC wiki application built with Thymeleaf and Spring Data JPA.
Public visitors can read articles and browse categories; a logged-in admin can
create, edit and delete articles and add categories.

**Student:** Guanzhang He (1580804)
**Course:** BIT235 Object Oriented Programming (Java OOP) – 2026 Sem 1

---

## 1. How to run the application

### Option A – from an IDE or the command line with Maven

```bash
cd wiki-app
mvn spring-boot:run
```

### Option B – build the jar and run it

```bash
cd wiki-app
mvn clean package
java -jar target/wiki-app-1.0.0.jar
```

Then open <http://localhost:8080>.

The project uses Java 11 and Spring Boot 2.7.18. No database server has to be
installed: the application uses an in-memory H2 database
(`jdbc:h2:mem:wikidb`) that Hibernate creates on start-up, and
`DataInitializer` inserts the sample categories, articles and admin accounts
every time the application starts.

### Admin accounts

| Username | Password  | Note                                            |
|----------|-----------|-------------------------------------------------|
| `admin`  | `admin123`| Normal administrator account                    |
| `1`      | `1`       | Test record required by the assessment brief    |

Both passwords are stored as BCrypt hashes (`$2a$10$...`) in the `ADMIN` table.
A new admin can also be created with the **Register** button on the login page.

---

## 2. User interface

Every page is rendered from the same Thymeleaf fragment, so the white top
navigation bar (logo, Home / Articles / Categories / Admin, the signed-in admin
and Logout) and the footer with the web master name never change. The pages are
built from a small design system in `static/css/style.css`: a teal accent colour
(`#0f766e`), rounded cards, soft shadows and one stylesheet shared by all views.
The home page opens with a gradient hero and a three card preview of the newest
articles; the article list adds a row of category filter chips; the admin console
shows counters, action buttons and two data tables.

## 3. Project structure

```
wiki-app
├── pom.xml
└── src
    ├── main
    │   ├── java/com/bit235/wiki
    │   │   ├── WikiApplication.java          Spring Boot entry point
    │   │   ├── config
    │   │   │   ├── DataInitializer.java      Seeds sample data and admin accounts
    │   │   │   ├── SessionConstants.java     Session attribute names
    │   │   │   └── WebMvcConfig.java         Registers the login interceptor
    │   │   ├── controller
    │   │   │   ├── HomeController.java       "/" – recent articles preview
    │   │   │   ├── ArticleController.java    "/articles", "/articles/{id}"
    │   │   │   ├── CategoryController.java   "/categories", "/categories/{id}"
    │   │   │   ├── AuthController.java       Login, register, logout
    │   │   │   └── AdminController.java      Admin console + article CRUD
    │   │   ├── form
    │   │   │   ├── ArticleForm.java          Bean validation for the article form
    │   │   │   └── CategoryForm.java         Bean validation for the category form
    │   │   ├── interceptor
    │   │   │   └── AdminAuthInterceptor.java Blocks /admin/** for anonymous users
    │   │   ├── model
    │   │   │   ├── Admin.java                Admin account (hashed password)
    │   │   │   ├── Article.java              Article entity + preview logic
    │   │   │   └── Category.java             Category entity
    │   │   ├── repository
    │   │   │   ├── AdminRepository.java
    │   │   │   ├── ArticleRepository.java
    │   │   │   └── CategoryRepository.java
    │   │   └── service
    │   │       ├── AdminService.java         Hashing and login checks
    │   │       ├── ArticleService.java       Validation + article use cases
    │   │       └── CategoryService.java      Validation + category use cases
    │   └── resources
    │       ├── application.properties
    │       ├── static
    │       │   ├── css/style.css             External stylesheet
    │       │   ├── images/logo.svg           Logo used in the navigation bar
    │       │   └── js/admin-validation.js    JavaScript form validation
    │       └── templates
    │           ├── fragments/layout.html     Shared head, top navigation bar and footer
    │           ├── home.html
    │           ├── articles.html
    │           ├── article.html
    │           ├── categories.html
    │           ├── category.html
    │           └── admin
    │               ├── login.html
    │               ├── register.html
    │               ├── dashboard.html
    │               ├── article-form.html
    │               ├── delete-confirm.html
    │               └── category-form.html
    └── test/java/com/bit235/wiki/service
        ├── AdminServiceTest.java             4 JUnit 5 tests (login / hashing)
        └── ArticleServiceTest.java           5 JUnit 5 tests (CRUD / validation)
```

---

## 4. Request flow (MVC)

Example: the admin deletes an article.

1. The browser requests `GET /admin/articles/3/delete`.
2. `AdminAuthInterceptor` checks the session attribute `loggedInAdmin`. If it is
   missing, the browser is redirected to `/admin/login` and the controller is
   never reached.
3. `AdminController.showDeleteConfirmation()` calls
   `ArticleService.findById(3)`, which calls `ArticleRepository.findById(3)`
   (Spring Data JPA) and returns the entity.
4. The controller puts the article into the `Model` and returns the view name
   `admin/delete-confirm`, so Thymeleaf renders the confirmation page.
5. Confirming sends `POST /admin/articles/3/delete`; the controller calls
   `ArticleService.delete(3)`, which deletes the row through the repository and
   redirects back to `/admin` with a flash message.

---

## 5. Requirements covered

| Requirement | Where |
|---|---|
| Navigation bar on every page (Home, Articles, Categories, Admin, Logout) | `templates/fragments/layout.html` (top bar) |
| Home page with 120–150 character previews and "Read more" | `home.html`, `Article.getPreview()` |
| Single article page with created date and category link | `article.html` |
| Admin area protected by session, redirect to login | `AdminAuthInterceptor`, `WebMvcConfig` |
| Complete CRUD workflow for articles | `AdminController`, `ArticleService` |
| Confirmation before saving and before deleting | `admin-validation.js` (confirm), `delete-confirm.html` |
| Hashed passwords | `AdminService` (BCrypt), `Admin` entity |
| Service + Repository layers | `service/`, `repository/` |
| Thymeleaf fragments | `fragments/layout.html` |
| Test admin record `1` / `1` (hashed) | `DataInitializer` |
| Web master name in the footer | `fragments/layout.html` |
| HTML + JavaScript validation | form attributes + `static/js/admin-validation.js` |
| JUnit tests | `src/test/java/.../service` |
| External CSS, logo image, consistent layout | `static/css/style.css`, `static/images/logo.svg` |

---

## 6. Tests

```bash
mvn test
```

Nine JUnit 5 tests cover password hashing, login success/failure, duplicate
usernames, the seeded test account, article creation, preview truncation,
validation of empty or too-short input, and deletion.
