package murach.email;

import jakarta.persistence.PersistenceException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import murach.business.User;
import murach.data.UserDB;

import java.io.IOException;

@WebServlet({"/emailList", "/join-email"})
public class JoinEmailServlet extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.getRequestDispatcher("/index.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        response.setHeader("Cache-Control", "no-store");
        User user = SubscriptionForm.read(request);
        request.setAttribute("subscription", user);
        String message = SubscriptionForm.validate(user);
        if (message != null) {
            showForm(request, response, HttpServletResponse.SC_BAD_REQUEST, message);
            return;
        }

        try {
            UserDB.insert(user);
        } catch (PersistenceException failure) {
            if (SubscriptionForm.isDuplicateEmail(failure)) {
                showForm(request, response, HttpServletResponse.SC_CONFLICT,
                        "This email address is already on the list.");
            } else {
                log("Could not save the email subscription", failure);
                showForm(request, response, HttpServletResponse.SC_SERVICE_UNAVAILABLE,
                        "The email list is temporarily unavailable. Please try again later.");
            }
            return;
        }
        request.getRequestDispatcher("/WEB-INF/email/joined.jsp").forward(request, response);
    }

    private void showForm(HttpServletRequest request, HttpServletResponse response, int status, String message)
            throws ServletException, IOException {
        response.setStatus(status);
        request.setAttribute("message", message);
        doGet(request, response);
    }
}
