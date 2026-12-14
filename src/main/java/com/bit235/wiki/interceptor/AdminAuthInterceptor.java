package com.bit235.wiki.interceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import com.bit235.wiki.config.SessionConstants;

/**
 * Blocks the admin area for anonymous visitors.
 *
 * The interceptor runs before the controller, so no admin controller method can
 * be reached without a session that contains the admin username. A visitor who
 * is not logged in is redirected to the login page with a "login required" flag.
 */
@Component
public class AdminAuthInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler)
            throws Exception {

        HttpSession session = request.getSession(false);
        boolean loggedIn = session != null
                && session.getAttribute(SessionConstants.ADMIN_SESSION_KEY) != null;

        if (loggedIn) {
            return true; // continue to the controller
        }

        // Not logged in: send the browser to the login page and stop the request here.
        response.sendRedirect(request.getContextPath() + SessionConstants.LOGIN_PAGE + "?required");
        return false;
    }
}
