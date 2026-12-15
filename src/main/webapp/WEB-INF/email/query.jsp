<%@ page contentType="text/html;charset=UTF-8" session="false" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>The Database Gateway</title>
    <link rel="stylesheet" href="<c:url value='/email.css' />">
</head>
<body>
<main class="query-gateway">
    <h1>The Database Gateway</h1>
    <p>Enter a JPQL statement and click the Execute button.</p>

    <form class="query-form" action="<c:url value='/database-gateway' />" method="post">
        <label for="statement">JPQL statement:</label>
        <textarea id="statement" name="statement" rows="4" maxlength="1000" spellcheck="false"
                  required><c:out value="${statement}" /></textarea>
        <c:if test="${passwordRequired}">
            <label for="password">Gateway password:</label>
            <input type="password" id="password" name="password" autocomplete="current-password" required>
        </c:if>
        <button type="submit">Execute</button>
    </form>

    <c:if test="${not empty message}">
        <p class="message" role="alert"><c:out value="${message}" /></p>
    </c:if>
    <c:if test="${querySucceeded}">
        <p role="status">Query executed successfully.</p>
        <c:choose>
            <c:when test="${empty rows}">
                <p>No matching subscribers.</p>
            </c:when>
            <c:otherwise>
                <div class="table-scroll">
                    <table class="query-results">
                        <thead>
                        <tr><th scope="col">email</th><th scope="col">firstName</th>
                            <th scope="col">lastName</th></tr>
                        </thead>
                        <tbody>
                        <c:forEach var="subscriber" items="${rows}">
                            <tr><td><c:out value="${subscriber.email}" /></td>
                                <td><c:out value="${subscriber.firstName}" /></td>
                                <td><c:out value="${subscriber.lastName}" /></td></tr>
                        </c:forEach>
                        </tbody>
                    </table>
                </div>
            </c:otherwise>
        </c:choose>
    </c:if>

    <p class="gateway-link">
        <a href="<c:url value='/' />">Return to email list</a>
        <c:if test="${authenticated}">
            <a class="manage-link" href="<c:url value='/database-gateway/manage' />">Manage subscribers</a>
        </c:if>
    </p>
</main>
</body>
</html>
