package murach.email;

import jakarta.persistence.PersistenceException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import murach.business.User;
import murach.data.UserDB;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.UUID;

@WebServlet("/database-gateway")
public class DatabaseGatewayServlet extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        showPage(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        HttpSession session = request.getSession(false);
        String token = request.getParameter("token");
        if (token == null || session == null || !token.equals(session.getAttribute("gatewayToken"))) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }

        String action = request.getParameter("action");
        String password = System.getenv("GATEWAY_PASSWORD");
        if ("login".equals(action) && password != null && !password.isBlank()) {
            String suppliedPassword = request.getParameter("password");
            if (suppliedPassword == null || !MessageDigest.isEqual(password.getBytes(StandardCharsets.UTF_8),
                    suppliedPassword.getBytes(StandardCharsets.UTF_8))) {
                showError(request, response, HttpServletResponse.SC_FORBIDDEN, "Incorrect password.");
                return;
            }
            request.changeSessionId();
            session.setAttribute("gatewayToken", UUID.randomUUID().toString());
            session.setAttribute("gatewayAuthenticated", true);
        } else if (!Boolean.TRUE.equals(session.getAttribute("gatewayAuthenticated"))) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        } else if ("logout".equals(action)) {
            session.invalidate();
        } else if (!saveChange(request, response, action)) {
            return;
        }

        response.sendRedirect(request.getContextPath() + "/database-gateway");
    }

    private boolean saveChange(HttpServletRequest request, HttpServletResponse response, String action)
            throws ServletException, IOException {
        long id;
        try {
            id = Long.parseLong(request.getParameter("userId"));
        } catch (NumberFormatException failure) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST);
            return false;
        }

        try {
            boolean found;
            if ("delete".equals(action)) {
                found = UserDB.delete(id);
            } else if ("update".equals(action)) {
                User user = SubscriptionForm.read(request);
                String message = SubscriptionForm.validate(user);
                if (message != null) {
                    showError(request, response, HttpServletResponse.SC_BAD_REQUEST, message);
                    return false;
                }
                found = UserDB.update(id, user);
            } else {
                response.sendError(HttpServletResponse.SC_BAD_REQUEST);
                return false;
            }
            if (!found) {
                showError(request, response, HttpServletResponse.SC_NOT_FOUND, "This subscriber no longer exists.");
            }
            return found;
        } catch (PersistenceException failure) {
            if (SubscriptionForm.isDuplicateEmail(failure)) {
                showError(request, response, HttpServletResponse.SC_CONFLICT, "This email address is already on the list.");
            } else {
                log("Could not save the gateway change", failure);
                showError(request, response, HttpServletResponse.SC_SERVICE_UNAVAILABLE, "The database is temporarily unavailable.");
            }
            return false;
        }
    }

    private void showError(HttpServletRequest request, HttpServletResponse response, int status, String message)
            throws ServletException, IOException {
        response.setStatus(status);
        request.setAttribute("message", message);
        showPage(request, response);
    }

    private void showPage(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.setHeader("Cache-Control", "no-store");
        String password = System.getenv("GATEWAY_PASSWORD");
        boolean enabled = password != null && !password.isBlank();
        request.setAttribute("gatewayEnabled", enabled);

        if (enabled) {
            HttpSession session = request.getSession();
            if (session.getAttribute("gatewayToken") == null) {
                session.setAttribute("gatewayToken", UUID.randomUUID().toString());
            }
            if (Boolean.TRUE.equals(session.getAttribute("gatewayAuthenticated"))) {
                try {
                    request.setAttribute("subscribers", UserDB.selectUsers());
                } catch (PersistenceException failure) {
                    log("Could not load the email list", failure);
                    response.setStatus(HttpServletResponse.SC_SERVICE_UNAVAILABLE);
                    request.setAttribute("message", "The database is temporarily unavailable.");
                }
            }
        }
        request.getRequestDispatcher("/WEB-INF/email/gateway.jsp").forward(request, response);
    }
}
