package com.serveease.filter;

import java.io.IOException;
import java.util.Set;

import jakarta.servlet.DispatcherType;
import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

/**
 * Enforces strict role isolation so logged-in professionals and admins can only
 * access their own work-related pages and never browse visitor/customer pages.
 */
@WebFilter(urlPatterns = "/*", dispatcherTypes = { DispatcherType.REQUEST })
public class RoleAccessFilter implements Filter {

	private static final Set<String> VISITOR_AND_CUSTOMER_PUBLIC_PATHS = Set.of("", "/", "/index.jsp", "/services",
			"/service-details", "/login", "/register", "/professional-register");

	private static final Set<String> CUSTOMER_ONLY_PATHS = Set.of("/book-service", "/my-bookings", "/addresses");

	@Override
	public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain)
			throws IOException, ServletException {

		HttpServletRequest request = (HttpServletRequest) req;
		HttpServletResponse response = (HttpServletResponse) res;

		String contextPath = request.getContextPath();
		String uri = request.getRequestURI();
		String path = uri.substring(contextPath.length());

		if (path.startsWith("/assets/")) {
			chain.doFilter(request, response);
			return;
		}

		HttpSession session = request.getSession(false);
		if (session == null || session.getAttribute("userId") == null) {
			chain.doFilter(request, response);
			return;
		}

		String role = (String) session.getAttribute("role");

		if ("PROFESSIONAL".equals(role)) {
			if (CUSTOMER_ONLY_PATHS.contains(path) || "/admin-dashboard".equals(path)) {
				response.sendError(HttpServletResponse.SC_FORBIDDEN,
						"Professionals can only access work-related pages.");
				return;
			}
			if (VISITOR_AND_CUSTOMER_PUBLIC_PATHS.contains(path)) {
				response.sendRedirect(contextPath + "/professional-dashboard");
				return;
			}
		} else if ("ADMIN".equals(role)) {
			if (CUSTOMER_ONLY_PATHS.contains(path) || "/professional-dashboard".equals(path)) {
				response.sendError(HttpServletResponse.SC_FORBIDDEN,
						"Admins can only access administration pages.");
				return;
			}
			if (VISITOR_AND_CUSTOMER_PUBLIC_PATHS.contains(path)) {
				response.sendRedirect(contextPath + "/admin-dashboard");
				return;
			}
		}

		chain.doFilter(request, response);
	}
}
