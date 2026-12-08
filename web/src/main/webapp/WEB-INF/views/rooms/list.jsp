<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html lang="en">
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1">
<link rel="stylesheet" href="${pageContext.request.contextPath}/assets/style.css">
<title>Rooms · School</title>
</head>
<body class="density-${viewDensity}">
<%@ include file="/WEB-INF/fragments/header.jsp" %>
<main class="page-content">
  <%@ include file="/WEB-INF/fragments/flash.jsp" %>

  <div class="page-header">
    <div>
      <p class="eyebrow">CAMPUS RESIDENCE</p>
      <h1>Rooms (<c:out value="${fn:length(rooms)}" />)</h1>
    </div>
    <c:if test="${sessionScope.currentUser.admin}">
      <div class="page-actions">
        <a class="btn" href="${pageContext.request.contextPath}/rooms/new">+ Add Room</a>
      </div>
    </c:if>
  </div>

  <div class="table-wrap">
    <table class="data-table">
      <thead>
        <tr>
          <th>Number</th>
          <th>Building</th>
          <th>Monthly Rent</th>
          <th>Occupancy</th>
          <th>Status</th>
          <th>Actions</th>
        </tr>
      </thead>
      <tbody>
        <c:forEach items="${rooms}" var="r">
          <tr>
            <td><strong>Room #<c:out value="${r.roomNumber}" /></strong></td>
            <td><c:out value="${not empty r.building ? r.building : '—'}" /></td>
            <td><c:out value="${r.monthlyRent}" /> €</td>
            <td>
              <c:out value="${r.occupantsCount}" /> / <c:out value="${r.capacity}" /> spot(s)
              <progress class="progress-bar ${r.full ? 'full' : ''}" max="${r.capacity}" value="${r.occupantsCount}"></progress>
            </td>
            <td>
              <c:choose>
                <c:when test="${r.full}"><span class="badge badge-danger">Full</span></c:when>
                <c:when test="${r.occupantsCount == 0}"><span class="badge badge-success">Available</span></c:when>
                <c:otherwise><span class="badge badge-info"><c:out value="${r.availableSpots}" /> spot(s) free</span></c:otherwise>
              </c:choose>
            </td>
            <td>
              <div class="table-actions">
                <a class="btn btn-secondary btn-sm" href="${pageContext.request.contextPath}/rooms/detail?number=${r.roomNumber}">Detail</a>
                <c:if test="${sessionScope.currentUser.admin}">
                  <a class="btn btn-secondary btn-sm" href="${pageContext.request.contextPath}/rooms/edit?number=${r.roomNumber}">Edit</a>
                  <details class="confirm-box">
                    <summary class="btn btn-outline-danger btn-sm">Delete</summary>
                    <div class="confirm-popover">
                      <p>Delete Room #<strong><c:out value="${r.roomNumber}" /></strong>? Its <c:out value="${r.occupantsCount}" /> occupant(s) will be unassigned in cascade (<code>SET NULL</code>).</p>
                      <form action="${pageContext.request.contextPath}/rooms/delete" method="POST">
                        <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}" />
                        <input type="hidden" name="number" value="${r.roomNumber}" />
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
