<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:url var="gatewayUrl" value="/database-gateway" />
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Database Gateway</title>
    <link rel="stylesheet" href="<c:url value='/email.css' />">
</head>
<body>
<main class="gateway">
    <h1>Database Gateway</h1>
    <c:if test="${not empty message}">
        <p class="message" role="alert"><c:out value="${message}" /></p>
    </c:if>

    <c:choose>
        <c:when test="${not gatewayEnabled}">
            <p>The database gateway is disabled. Set <code>GATEWAY_PASSWORD</code> on the server to enable it.</p>
        </c:when>
        <c:when test="${not sessionScope.gatewayAuthenticated}">
            <form action="${gatewayUrl}" method="post">
                <input type="hidden" name="token" value="${sessionScope.gatewayToken}">
                <input type="hidden" name="action" value="login">
                <label for="password">Gateway password</label>
                <input type="password" id="password" name="password" autocomplete="current-password" required>
                <button type="submit">Sign in</button>
            </form>
        </c:when>
        <c:otherwise>
            <c:choose>
                <c:when test="${not empty subscribers}">
                    <div class="table-scroll">
                        <table>
                            <thead>
                            <tr><th scope="col">Email</th><th scope="col">First Name</th>
                                <th scope="col">Last Name</th><th scope="col">Actions</th></tr>
                            </thead>
                            <tbody>
                            <c:forEach var="subscriber" items="${subscribers}">
                                <c:set var="formId" value="subscriber-${subscriber.userId}" />
                                <tr>
                                    <td><input type="email" form="${formId}" name="email" maxlength="254"
                                               aria-label="Subscriber ${subscriber.userId} email"
                                               value="<c:out value='${subscriber.email}' />" required></td>
                                    <td><input type="text" form="${formId}" name="firstName" maxlength="100"
                                               aria-label="Subscriber ${subscriber.userId} first name"
                                               value="<c:out value='${subscriber.firstName}' />" required></td>
                                    <td><input type="text" form="${formId}" name="lastName" maxlength="100"
                                               aria-label="Subscriber ${subscriber.userId} last name"
                                               value="<c:out value='${subscriber.lastName}' />" required></td>
                                    <td>
                                        <form id="${formId}" action="${gatewayUrl}" method="post">
                                            <input type="hidden" name="token" value="${sessionScope.gatewayToken}">
                                            <input type="hidden" name="userId" value="${subscriber.userId}">
                                            <button type="submit" name="action" value="update">Save</button>
                                            <button type="submit" name="action" value="delete" formnovalidate>Delete</button>
                                        </form>
                                    </td>
                                </tr>
                            </c:forEach>
                            </tbody>
                        </table>
                    </div>
                </c:when>
                <c:when test="${empty message}">
                    <p>There are no subscribers yet.</p>
                </c:when>
            </c:choose>
            <form action="${gatewayUrl}" method="post">
                <input type="hidden" name="token" value="${sessionScope.gatewayToken}">
                <button type="submit" name="action" value="logout">Sign out</button>
            </form>
        </c:otherwise>
    </c:choose>

    <p><a href="<c:url value='/' />">Back to the email list</a></p>
</main>
</body>
</html>
