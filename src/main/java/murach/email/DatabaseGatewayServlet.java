package murach.email;

import jakarta.persistence.PersistenceException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import murach.business.User;
import murach.data.SubscriberQuery;
import murach.data.UserDB;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.UUID;

@WebServlet({"/database-gateway", "/database-gateway/manage"})
public class DatabaseGatewayServlet extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if ("/database-gateway/manage".equals(request.getServletPath())) {
            showManagement(request, response);
        } else {
            showQuery(request, response);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        if ("/database-gateway".equals(request.getServletPath())) {
            executeQuery(request, response);
            return;
        }

        String action = request.getParameter("action");
        if ("login".equals(action)) {
            String password = System.getenv("GATEWAY_PASSWORD");
            if (password != null && !password.isBlank() && authenticate(request, password)) {
                response.sendRedirect(request.getContextPath() + "/database-gateway/manage");
            } else {
                showError(request, response, HttpServletResponse.SC_FORBIDDEN,
                        "Incorrect gateway password. Please try again.");
            }
            return;
        }

        HttpSession session = request.getSession(false);
        String token = request.getParameter("token");
        if (!isAuthenticated(session) || token == null || !token.equals(session.getAttribute("gatewayToken"))) {
            showError(request, response, HttpServletResponse.SC_FORBIDDEN,
                    "Your form expired. Sign in again or reload this page before saving changes.");
            return;
        }

        if ("logout".equals(action)) {
            session.invalidate();
            response.sendRedirect(request.getContextPath() + "/database-gateway");
            return;
        }
        if (saveChange(request, response, action)) {
            response.sendRedirect(request.getContextPath() + "/database-gateway/manage");
        }
    }

    private void executeQuery(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String statement = request.getParameter("statement");
        if (statement != null && statement.length() <= 1000) {
            request.setAttribute("statement", statement);
        }
        try {
            request.setAttribute("rows", SubscriberQuery.execute(statement));
            request.setAttribute("querySucceeded", true);
        } catch (IllegalArgumentException failure) {
            request.setAttribute("message", failure.getMessage());
        } catch (PersistenceException failure) {
            log("Could not run the demo subscriber query", failure);
            response.setStatus(HttpServletResponse.SC_SERVICE_UNAVAILABLE);
            request.setAttribute("message", "Could not query the database. Please try again later.");
        }
        showQuery(request, response);
    }

    private boolean authenticate(HttpServletRequest request, String password) {
        String supplied = request.getParameter("password");
        if (supplied == null || !MessageDigest.isEqual(password.getBytes(StandardCharsets.UTF_8),
                supplied.getBytes(StandardCharsets.UTF_8))) {
            return false;
        }

        HttpSession session = request.getSession();
        request.changeSessionId();
        session.setAttribute("gatewayToken", UUID.randomUUID().toString());
        session.setAttribute("gatewayAuthenticated", true);
        return true;
    }

    private boolean isAuthenticated(HttpSession session) {
        return session != null && Boolean.TRUE.equals(session.getAttribute("gatewayAuthenticated"));
    }

    private void showQuery(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.setHeader("Cache-Control", "no-store");
        if (request.getAttribute("statement") == null) {
            request.setAttribute("statement", SubscriberQuery.DEFAULT_STATEMENT);
        }
        request.setAttribute("authenticated", isAuthenticated(request.getSession(false)));
        request.getRequestDispatcher("/WEB-INF/email/query.jsp").forward(request, response);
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
        showManagement(request, response);
    }

    private void showManagement(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.setHeader("Cache-Control", "no-store");
        String password = System.getenv("GATEWAY_PASSWORD");
        request.setAttribute("managementEnabled", password != null && !password.isBlank());
        if (isAuthenticated(request.getSession(false))) {
            try {
                request.setAttribute("subscribers", UserDB.selectUsers());
            } catch (PersistenceException failure) {
                log("Could not load the email list", failure);
                response.setStatus(HttpServletResponse.SC_SERVICE_UNAVAILABLE);
                request.setAttribute("message", "The database is temporarily unavailable.");
            }
        }
        request.getRequestDispatcher("/WEB-INF/email/gateway.jsp").forward(request, response);
    }
}
