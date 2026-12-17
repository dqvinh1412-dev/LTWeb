<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ include file="/includes/header.html" %>
<main>
    <img src="images/murach_logo.jpg" alt="Murach Logo" class="logo">

    <h1>Thanks for completing our survey</h1>
    <p>Here is the information that you entered:</p>

    <p>
        <strong>Email:</strong>
        <span class="data">${surveyDTO.user.email}</span><br>

        <strong>First Name:</strong>
        <span class="data">${surveyDTO.user.firstName}</span><br>

        <strong>Last Name:</strong>
        <span class="data">${surveyDTO.user.lastName}</span><br>

        <strong>Date of Birth:</strong>
        <span class="data">${surveyDTO.user.dateOfBirth}</span><br>

        <strong>How did you hear about us?</strong>
        <span class="data">${surveyDTO.survey.hearAbout}</span><br>

        <strong>Announcements:</strong>
        <span class="data">${surveyDTO.survey.wantsAnnouncements ? 'Yes' : 'No'}</span><br>

        <strong>New CD releases:</strong>
        <span class="data">${surveyDTO.survey.wantsCdReleases ? 'Yes' : 'No'}</span><br>

        <strong>Contact me by:</strong>
        <span class="data">${surveyDTO.survey.contactVia}</span>
    </p>

    <h2>Survey details</h2>
    <p>Current date: <c:out value="${requestScope.currentDate}" /></p>
    <p>Customer service email: <c:out value="${initParam.custServEmail}" /></p>

    <h2>Users who have completed the survey</h2>
    <ul>
        <c:forEach var="user" items="${applicationScope.users}" begin="0" end="1">
            <li><c:out value="${user.firstName}" /> <c:out value="${user.lastName}" /> -
                <c:out value="${user.email}" /></li>
        </c:forEach>
    </ul>

    <p>To complete another survey, click the Return button below.</p>

    <form action="<c:url value='/survey-response' />" method="post">
        <input type="hidden" name="action" value="join">
        <input type="submit" value="Return">
    </form>
</main>
<%@ include file="/includes/footer.jsp" %>
