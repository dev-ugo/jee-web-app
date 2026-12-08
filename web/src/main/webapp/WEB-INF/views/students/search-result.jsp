<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html lang="en">
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1">
<link rel="stylesheet" href="${pageContext.request.contextPath}/assets/style.css">
<title>Search Results · School</title>
</head>
<body class="density-${viewDensity}">
<%@ include file="/WEB-INF/fragments/header.jsp" %>
<main class="page-content">
  <div class="page-header">
    <div>
      <p class="eyebrow">STUDENTS · SEARCH RESULTS</p>
      <h1><c:out value="${resultSummary}" /></h1>
    </div>
    <div class="page-actions">
      <a class="btn btn-secondary" href="${pageContext.request.contextPath}/students/search">New Search</a>
      <a class="btn" href="${pageContext.request.contextPath}/students">Full List</a>
    </div>
  </div>

  <c:choose>
    <c:when test="${empty results}">
      <div class="panel">
        <p class="mb-0">No student records match your search.</p>
      </div>
    </c:when>
    <c:otherwise>
      <div class="table-wrap">
        <table class="data-table">
          <thead><tr><th>Number</th><th>Name</th><th>Age</th><th>Room</th><th>Address</th><th>Action</th></tr></thead>
          <tbody>
            <c:forEach items="${results}" var="s">
              <tr>
                <td><strong><c:out value="${s.number}" /></strong></td>
                <td><c:out value="${s.name}" /></td>
                <td><c:out value="${s.age}" /> yrs</td>
                <td><c:out value="${s.roomNumber > 0 ? s.roomNumber : 'Unassigned'}" /></td>
                <td><c:out value="${s.address}" /></td>
                <td>
                  <c:url var="detailUrl" value="/students/detail"><c:param name="number" value="${s.number}" /></c:url>
                  <a class="btn btn-secondary btn-sm" href="${detailUrl}">Open Profile</a>
                </td>
              </tr>
            </c:forEach>
          </tbody>
        </table>
      </div>
    </c:otherwise>
  </c:choose>
</main>
<%@ include file="/WEB-INF/fragments/footer.jsp" %>
</body>
</html>
