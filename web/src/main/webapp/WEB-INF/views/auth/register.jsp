<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html lang="en">
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1">
<link rel="stylesheet" href="${pageContext.request.contextPath}/assets/style.css">
<title>Register · School</title>
</head>
<body class="density-${viewDensity}">
<%@ include file="/WEB-INF/fragments/header.jsp" %>
<main class="page-content">
  <div class="panel panel-auth">
    <p class="eyebrow">ACCOUNT REGISTRATION</p>
    <h1>Create User Account</h1>
    <p class="muted">Register a standard user account to browse records and manage library loans.</p>

    <c:if test="${not empty errorMessage}">
      <div class="alert alert-error"><c:out value="${errorMessage}" /></div>
    </c:if>

    <form action="${pageContext.request.contextPath}/register" method="POST">
      <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}" />

      <div class="field">
        <label for="fullName">Full Name</label>
        <input type="text" id="fullName" name="fullName" required maxlength="255"
               placeholder="e.g. Camille Laurent" value="<c:out value='${formFullName}' />" />
      </div>

      <div class="field">
        <label for="username">Username</label>
        <input type="text" id="username" name="username" required minlength="3" maxlength="50"
               placeholder="3 to 50 characters (letters, digits, ., _, -)" value="<c:out value='${formUsername}' />" />
      </div>

      <div class="field">
        <label for="password">Password</label>
        <input type="password" id="password" name="password" required minlength="6"
               placeholder="Minimum 6 characters" />
      </div>

      <div class="field">
        <label for="confirmPassword">Confirm Password</label>
        <input type="password" id="confirmPassword" name="confirmPassword" required minlength="6" />
      </div>

      <div class="page-actions">
        <button type="submit" class="btn">Create Account</button>
        <a class="btn btn-secondary" href="${pageContext.request.contextPath}/login">Already registered? Sign In</a>
      </div>
    </form>
  </div>
</main>
<%@ include file="/WEB-INF/fragments/footer.jsp" %>
</body>
</html>
