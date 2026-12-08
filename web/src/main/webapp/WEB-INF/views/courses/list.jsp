<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html lang="en">
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1">
<link rel="stylesheet" href="${pageContext.request.contextPath}/assets/style.css">
<title>Courses · School</title>
</head>
<body class="density-${viewDensity}">
<%@ include file="/WEB-INF/fragments/header.jsp" %>
<main class="page-content">
  <%@ include file="/WEB-INF/fragments/flash.jsp" %>

  <div class="page-header">
    <div>
      <p class="eyebrow">ACADEMICS</p>
      <h1>Courses (<c:out value="${fn:length(courses)}" />)</h1>
    </div>
    <c:if test="${sessionScope.currentUser.admin}">
      <div class="page-actions">
        <a class="btn" href="${pageContext.request.contextPath}/courses/new">+ Add Course</a>
      </div>
    </c:if>
  </div>

  <div class="table-wrap">
    <table class="data-table">
      <thead>
        <tr>
          <th>Code</th>
          <th>Title</th>
          <th>Hours</th>
          <th>Credits</th>
          <th>Coordinator</th>
          <th>Enrolled / Capacity</th>
          <th>Actions</th>
        </tr>
      </thead>
      <tbody>
        <c:forEach items="${courses}" var="c">
          <tr>
            <td><strong><c:out value="${c.code}" /></strong></td>
            <td><c:out value="${c.title}" /></td>
            <td><c:out value="${c.hours}" /> h</td>
            <td><span class="badge badge-info"><c:out value="${c.credits}" /> ECTS</span></td>
            <td><c:out value="${c.coordinator}" /></td>
            <td>
              <c:out value="${c.enrolledCount}" /> / <c:out value="${c.capacity}" />
              <progress class="progress-bar ${c.full ? 'full' : ''}" max="${c.capacity}" value="${c.enrolledCount}"></progress>
            </td>
            <td>
              <div class="table-actions">
                <c:url var="detailUrl" value="/courses/detail"><c:param name="code" value="${c.code}" /></c:url>
                <a class="btn btn-secondary btn-sm" href="${detailUrl}">Roster</a>
                <c:if test="${sessionScope.currentUser.admin}">
                  <c:url var="editUrl" value="/courses/edit"><c:param name="code" value="${c.code}" /></c:url>
                  <a class="btn btn-secondary btn-sm" href="${editUrl}">Edit</a>
                  <details class="confirm-box">
                    <summary class="btn btn-outline-danger btn-sm">Delete</summary>
                    <div class="confirm-popover">
                      <p>Delete course <strong><c:out value="${c.code}" /></strong>? All <c:out value="${c.enrolledCount}" /> enrollment(s) will be removed in cascade.</p>
                      <form action="${pageContext.request.contextPath}/courses/delete" method="POST">
                        <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}" />
                        <input type="hidden" name="code" value="<c:out value='${c.code}' />" />
                        <button type="submit" class="btn btn-danger btn-sm">Confirm</button>
                      </form>
                    </div>
                  </details>
                </c:if>
              </div>
            </td>
          </tr>
        </c:forEach>
      </tbody>
    </table>
  </div>
</main>
<%@ include file="/WEB-INF/fragments/footer.jsp" %>
</body>
</html>
