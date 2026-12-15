package murach.email;

import jakarta.servlet.http.HttpServletRequest;
import murach.business.User;

import java.sql.SQLException;
import java.util.Locale;
import java.util.regex.Pattern;

final class SubscriptionForm {
    private static final Pattern EMAIL = Pattern.compile("[^\\s@]+@[^\\s@]+\\.[^\\s@]+");

    private SubscriptionForm() {
    }

    static User read(HttpServletRequest request) {
        String email = field(request, "email").toLowerCase(Locale.ROOT);
        return new User(field(request, "firstName"), field(request, "lastName"), email, null);
    }

    static String validate(User user) {
        if (user.getFirstName().isEmpty() || user.getLastName().isEmpty() || user.getEmail().isEmpty()) {
            return "Please enter your email, first name, and last name.";
        }
        if (user.getFirstName().length() > 100 || user.getLastName().length() > 100) {
            return "First and last names must be 100 characters or fewer.";
        }
        if (user.getEmail().length() > 254 || !EMAIL.matcher(user.getEmail()).matches()) {
            return "Please enter a valid email address.";
        }
        return null;
    }

    static boolean isDuplicateEmail(Throwable failure) {
        for (Throwable cause = failure; cause != null; cause = cause.getCause()) {
            if (cause instanceof SQLException sql && "23505".equals(sql.getSQLState())) {
                return true;
            }
        }
        return false;
    }

    private static String field(HttpServletRequest request, String name) {
        String value = request.getParameter(name);
        return value == null ? "" : value.strip();
    }
}
