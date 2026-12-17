<%@ page contentType="text/html;charset=UTF-8" session="false" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Thanks for joining</title>
    <link rel="stylesheet" href="<c:url value='/email-list.css' />">
</head>
<body>
<main class="confirmation">
    <h1>Thanks for joining our email list</h1>
    <p>Here is the information that you entered:</p>

    <dl class="subscription-details">
        <dt>Email:</dt>
        <dd><c:out value="${subscription.email}" /></dd>
        <dt>First Name:</dt>
        <dd><c:out value="${subscription.firstName}" /></dd>
        <dt>Last Name:</dt>
        <dd><c:out value="${subscription.lastName}" /></dd>
    </dl>

    <p>To enter another email address, use the Back button in your browser or the Return button below.</p>
    <form action="<c:url value='/emailList' />" method="get">
        <button type="submit">Return</button>
    </form>
</main>
</body>
</html>
