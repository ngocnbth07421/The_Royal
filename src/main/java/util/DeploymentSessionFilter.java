package util;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.FilterConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.util.UUID;

/**
 * Prevents Tomcat's persisted sessions from restoring an authenticated account
 * after the application has been redeployed.
 */
public class DeploymentSessionFilter implements Filter {
    private static final String SESSION_DEPLOYMENT_ATTRIBUTE = "appDeploymentId";

    private String deploymentId;

    @Override
    public void init(FilterConfig filterConfig) {
        deploymentId = UUID.randomUUID().toString();
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest httpRequest = (HttpServletRequest) request;
        HttpServletResponse httpResponse = (HttpServletResponse) response;
        HttpSession session = httpRequest.getSession(false);

        if (session != null) {
            Object sessionDeploymentId = session.getAttribute(SESSION_DEPLOYMENT_ATTRIBUTE);
            if (sessionDeploymentId == null || !deploymentId.equals(sessionDeploymentId)) {
                session.invalidate();
                httpResponse.sendRedirect(httpRequest.getContextPath() + "/");
                return;
            }
        }

        chain.doFilter(request, response);

        // A successful login may create its session while processing this request.
        HttpSession currentSession = httpRequest.getSession(false);
        if (currentSession != null && currentSession.getAttribute(SESSION_DEPLOYMENT_ATTRIBUTE) == null) {
            currentSession.setAttribute(SESSION_DEPLOYMENT_ATTRIBUTE, deploymentId);
        }
    }
}
