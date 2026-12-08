<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html lang="en">
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1">
<link rel="stylesheet" href="${pageContext.request.contextPath}/assets/style.css">
<title>Search Students · School</title>
</head>
<body class="density-${viewDensity}">
<%@ include file="/WEB-INF/fragments/header.jsp" %>
<main class="page-content">
  <div class="panel panel-narrow">
    <p class="eyebrow">STUDENTS · SEARCH</p>
    <h1>Search Students</h1>
    <form action="${pageContext.request.contextPath}/students/search" method="POST">
      <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}" />
      <div class="field">
        <label for="query">Student Number, Name, or Address</label>
        <input type="search" id="query" name="query" placeholder="e.g. S001, Alice, or Paris" />
      </div>
      <div class="field">
        <label for="room">Filter by Room (optional)</label>
        <select id="room" name="room">
          <option value="">All rooms</option>
          <option value="none">Unassigned</option>
          <c:forEach items="${rooms}" var="r">
            <option value="${r.roomNumber}">Room #<c:out value="${r.roomNumber}" /> — <c:out value="${r.building}" /></option>
          </c:forEach>
        </select>
      </div>
      <div class="page-actions">
        <button type="submit" class="btn">Search</button>
        <a class="btn btn-secondary" href="${pageContext.request.contextPath}/students">View Full List</a>
      </div>
    </form>
  </div>
</main>
<%@ include file="/WEB-INF/fragments/footer.jsp" %>
</body>
</html>
