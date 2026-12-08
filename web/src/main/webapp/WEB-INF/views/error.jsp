<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" isErrorPage="true" %>
<c:set var="resolvedCode" value="${not empty errorCode ? errorCode : requestScope['javax.servlet.error.status_code']}" />
<c:if test="${empty resolvedCode}">
  <c:set var="resolvedCode" value="500" />
</c:if>
<!DOCTYPE html>
<html lang="en">
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1">
<link rel="stylesheet" href="${pageContext.request.contextPath}/assets/style.css">
<title>Error <c:out value="${resolvedCode}" /> · School</title>
</head>
<body class="density-${viewDensity}">
<%@ include file="/WEB-INF/fragments/header.jsp" %>
<main class="page-content">
  <div class="panel panel-narrow">
    <p class="eyebrow">ERROR HANDLING · HTTP <c:out value="${resolvedCode}" /></p>
    <h1>
      <c:choose>
        <c:when test="${not empty errorTitle}"><c:out value="${errorTitle}" /></c:when>
        <c:when test="${resolvedCode == 403}">Access Denied</c:when>
        <c:when test="${resolvedCode == 404}">Page Not Found</c:when>
        <c:when test="${resolvedCode == 400}">Bad Request</c:when>
        <c:otherwise>Something Went Wrong</c:otherwise>
      </c:choose>
    </h1>

    <div class="alert alert-error">
      <c:choose>
        <c:when test="${not empty errorMessage}"><c:out value="${errorMessage}" /></c:when>
        <c:when test="${resolvedCode == 403}">You do not have permission to access this resource.</c:when>
        <c:when test="${resolvedCode == 404}">The requested page or resource does not exist or has moved.</c:when>
        <c:when test="${resolvedCode == 400}">The submitted parameters are invalid.</c:when>
        <c:otherwise>The server could not process your request. Please check database connectivity or try again.</c:otherwise>
      </c:choose>
    </div>

    <div class="page-actions">
      <a class="btn" href="${pageContext.request.contextPath}/">Back to Home</a>
      <c:if test="${not empty sessionScope.currentUser}">
        <a class="btn btn-secondary" href="${pageContext.request.contextPath}/students">Student List</a>
      </c:if>
      <c:if test="${empty sessionScope.currentUser}">
        <a class="btn btn-secondary" href="${pageContext.request.contextPath}/login">Sign In</a>
      </c:if>
    </div>
  </div>
</main>
<%@ include file="/WEB-INF/fragments/footer.jsp" %>
</body>
</html>
