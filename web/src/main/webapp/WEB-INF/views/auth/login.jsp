<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html lang="en">
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1">
<link rel="stylesheet" href="${pageContext.request.contextPath}/assets/style.css">
<title>Sign In · School</title>
</head>
<body class="density-${viewDensity}">
<%@ include file="/WEB-INF/fragments/header.jsp" %>
<main class="page-content">
  <div class="panel panel-auth">
    <p class="eyebrow">AUTHENTICATION · SESSION &amp; COOKIES</p>
    <h1>Sign In</h1>

    <%@ include file="/WEB-INF/fragments/flash.jsp" %>

    <c:if test="${not empty infoMessage}">
      <div class="alert alert-info"><c:out value="${infoMessage}" /></div>
    </c:if>
    <c:if test="${not empty errorMessage}">
      <div class="alert alert-error"><c:out value="${errorMessage}" /></div>
    </c:if>

    <form action="${pageContext.request.contextPath}/login" method="POST">
      <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}" />

      <div class="field">
        <label for="username">Username</label>
        <input type="text" id="username" name="username" required autocomplete="username"
               placeholder="e.g. admin or user" value="<c:out value='${rememberedUsername}' />" />
      </div>

      <div class="field">
        <label for="password">Password</label>
        <input type="password" id="password" name="password" required autocomplete="current-password"
               placeholder="Your password" />
      </div>

      <label class="checkbox-row">
        <input type="checkbox" name="rememberMe" ${rememberChecked ? 'checked' : ''} />
        <span>Remember my username for 7 days (secure cookie)</span>
      </label>

      <div class="page-actions">
        <button type="submit" class="btn">Sign In</button>
        <a class="btn btn-secondary" href="${pageContext.request.contextPath}/register">Create Account</a>
      </div>
    </form>

    <c:if test="${applicationScope.appProfile != 'prod'}">
      <div class="demo-box">
        <strong>Demo accounts (local dev profile):</strong><br>
        Administrator: <code>admin</code> / <code>Admin123!</code><br>
        Standard user: <code>user</code> / <code>User123!</code>
      </div>
    </c:if>
  </div>
</main>
<%@ include file="/WEB-INF/fragments/footer.jsp" %>
</body>
</html>
