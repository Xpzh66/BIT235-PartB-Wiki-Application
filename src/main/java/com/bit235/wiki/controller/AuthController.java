package com.bit235.wiki.controller;

import java.util.Optional;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.bit235.wiki.config.SessionConstants;
import com.bit235.wiki.model.Admin;
import com.bit235.wiki.service.AdminService;

/**
 * Login, registration and logout.
 *
 * A successful login stores the username in the HTTP session. Because the session
 * survives across requests, the admin stays logged in while browsing the wiki, and
 * the interceptor can check the same attribute on every admin request.
 */
@Controller
@RequestMapping("/admin")
public class AuthController {

    private final AdminService adminService;

    public AuthController(AdminService adminService) {
        this.adminService = adminService;
    }

    /** GET /admin/login - shows the login form (or sends a logged-in admin to the console). */
    @GetMapping("/login")
    public String showLoginPage(HttpSession session) {
        if (session.getAttribute(SessionConstants.ADMIN_SESSION_KEY) != null) {
            return "redirect:/admin";
        }
        return "admin/login";
    }

    /**
     * POST /admin/login - checks the submitted credentials.
     * The password is compared with the stored BCrypt hash inside AdminService.
     */
    @PostMapping("/login")
    public String login(@RequestParam(required = false) String username,
                        @RequestParam(required = false) String password,
                        HttpSession session,
                        Model model) {

        Optional<Admin> admin = adminService.authenticate(username, password);
        if (admin.isEmpty()) {
            // Render the form again with a message instead of a redirect, so the
            // username the visitor typed is not lost.
            model.addAttribute("loginError", "Incorrect username or password. Please try again.");
            model.addAttribute("username", username);
            return "admin/login";
        }

        // Store only the username, never the password, in the session.
        session.setAttribute(SessionConstants.ADMIN_SESSION_KEY, admin.get().getUsername());
        return "redirect:/admin";
    }

    /** GET /admin/register - registration form for a new admin account. */
    @GetMapping("/register")
    public String showRegisterPage() {
        return "admin/register";
    }

    /** POST /admin/register - creates an admin with a hashed password. */
    @PostMapping("/register")
    public String register(@RequestParam(required = false) String username,
                           @RequestParam(required = false) String password,
                           @RequestParam(required = false) String confirmPassword,
                           Model model) {
        try {
            adminService.register(username, password, confirmPassword);
        } catch (IllegalArgumentException ex) {
            model.addAttribute("registerError", ex.getMessage());
            model.addAttribute("username", username);
            return "admin/register";
        }
        return "redirect:/admin/login?registered";
    }

    /** GET /admin/logout - ends the session, so the admin area is closed again. */
    @GetMapping("/logout")
    public String logout(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session != null) {
            session.invalidate(); // removes the login attribute and the JSESSIONID data
        }
        return "redirect:/?loggedOut";
    }
}
