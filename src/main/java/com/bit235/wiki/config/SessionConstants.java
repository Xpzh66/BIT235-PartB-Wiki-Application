package com.bit235.wiki.config;

/**
 * Keys and paths shared by the login flow, the interceptor and the templates.
 * Keeping them in one class avoids typos in string literals.
 */
public final class SessionConstants {

    /** Session attribute that holds the username of the logged-in admin. */
    public static final String ADMIN_SESSION_KEY = "loggedInAdmin";

    public static final String LOGIN_PAGE = "/admin/login";

    private SessionConstants() {
    }
}
