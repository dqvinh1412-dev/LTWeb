package murach.email;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import murach.business.User;
import murach.business.Survey;
import murach.business.SurveyDTO;
import murach.data.UserDB;

import java.io.IOException;
import java.util.Calendar;
import java.util.GregorianCalendar;
import java.time.LocalDate;
import java.util.ArrayList;

@WebServlet("/emailList")
public class EmailListServlet extends HttpServlet {

    @Override
    public void init() throws ServletException {
        getServletContext().setAttribute("users", new ArrayList<User>());
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        GregorianCalendar currentDate = new GregorianCalendar();
        int currentYear = currentDate.get(Calendar.YEAR);
        request.setAttribute("currentYear", currentYear);
        request.setAttribute("currentDate", currentDate.getTime());

        request.setCharacterEncoding("UTF-8");
        String url = "/index.jsp";
        String action = request.getParameter("action");

        if (action == null) {
            action = "join";
        }

        if (action.equals("join")) {
            url = "/index.jsp";
        } else if (action.equals("add")) {
            String firstName = request.getParameter("firstName");
            String lastName = request.getParameter("lastName");
            String email = request.getParameter("email");
            String dateOfBirth = request.getParameter("dateOfBirth");

            if (firstName == null || firstName.trim().isEmpty()
                    || lastName == null || lastName.trim().isEmpty()
                    || email == null || email.trim().isEmpty()
                    || dateOfBirth == null || dateOfBirth.trim().isEmpty()) {
                request.setAttribute("message", "Please fill out all fields.");
                url = "/index.jsp";
            } else {
                String hearAbout = request.getParameter("hearAbout");
                boolean wantsAnnouncements = "YES".equals(request.getParameter("wantsAnnouncements"));
                boolean wantsCdReleases = "YES".equals(request.getParameter("wantsCdReleases"));
                String contactVia = request.getParameter("contactVia");

                User user = new User(firstName, lastName, email, LocalDate.parse(dateOfBirth));
                Survey survey = new Survey(hearAbout, wantsAnnouncements,
                        wantsCdReleases, contactVia);
                SurveyDTO surveyDTO = new SurveyDTO(user, survey);
                UserDB.insert(surveyDTO);

                @SuppressWarnings("unchecked")
                ArrayList<User> users = (ArrayList<User>) getServletContext().getAttribute("users");
                users.add(user);

                request.setAttribute("surveyDTO", surveyDTO);
                request.setAttribute("user", user);
                url = "/thanks.jsp";
            }
        }

        System.out.println("EmailListServlet action: " + action);
        log("EmailListServlet action: " + action);

        getServletContext()
                .getRequestDispatcher(url)
                .forward(request, response);
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        doPost(request, response);
    }
}
