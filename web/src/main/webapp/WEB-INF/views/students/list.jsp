<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html lang="en">
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1">
<link rel="stylesheet" href="${pageContext.request.contextPath}/assets/style.css">
<title>Students · School</title>
</head>
<body class="density-${viewDensity}">
<%@ include file="/WEB-INF/fragments/header.jsp" %>
<main class="page-content">
  <%@ include file="/WEB-INF/fragments/flash.jsp" %>

  <div class="page-header">
    <div>
      <p class="eyebrow">ACADEMICS</p>
      <h1>Students (<c:out value="${fn:length(students)}" />)</h1>
    </div>
    <div class="page-actions">
      <a class="btn btn-secondary" href="${pageContext.request.contextPath}/students/search">Advanced Search</a>
      <c:if test="${sessionScope.currentUser.admin}">
        <a class="btn" href="${pageContext.request.contextPath}/students/new">+ Add Student</a>
      </c:if>
    </div>
  </div>

  <form class="filter-bar" action="${pageContext.request.contextPath}/students" method="GET">
    <div class="field">
      <label for="q">Search</label>
      <input type="search" id="q" name="q" placeholder="Number, name, or address..." value="<c:out value='${q}' />" />
    </div>
    <div class="field">
      <label for="room">Room</label>
      <select id="room" name="room">
        <option value="">All rooms</option>
        <option value="none" ${selectedRoom == 'none' ? 'selected' : ''}>Unassigned</option>
        <c:forEach items="${rooms}" var="r">
          <option value="${r.roomNumber}" ${selectedRoom == r.roomNumber.toString() ? 'selected' : ''}>
            Room #<c:out value="${r.roomNumber}" /> (<c:out value="${r.occupantsCount}" />/<c:out value="${r.capacity}" />)
          </option>
        </c:forEach>
      </select>
    </div>
    <div class="field">
      <label for="sort">Sort by</label>
      <select id="sort" name="sort">
        <option value="number" ${sortBy == 'number' ? 'selected' : ''}>Student Number</option>
        <option value="name" ${sortBy == 'name' ? 'selected' : ''}>Full Name</option>
        <option value="age" ${sortBy == 'age' ? 'selected' : ''}>Age</option>
        <option value="room" ${sortBy == 'room' ? 'selected' : ''}>Room</option>
      </select>
    </div>
    <div class="field">
      <label for="dir">Order</label>
      <select id="dir" name="dir">
        <option value="asc" ${sortDir != 'desc' ? 'selected' : ''}>Ascending</option>
        <option value="desc" ${sortDir == 'desc' ? 'selected' : ''}>Descending</option>
      </select>
    </div>
    <button type="submit" class="btn">Filter</button>
    <a class="btn btn-secondary" href="${pageContext.request.contextPath}/students">Reset</a>
  </form>

  <c:choose>
    <c:when test="${empty students}">
      <div class="panel">
        <p class="mb-0">No students match the selected criteria.</p>
      </div>
    </c:when>
    <c:otherwise>
      <div class="table-wrap">
        <table class="data-table">
          <thead>
            <tr>
              <th>Number</th>
              <th>Name</th>
              <th>Age</th>
              <th>Room</th>
              <th>Address</th>
              <th>Actions</th>
            </tr>
          </thead>
          <tbody>
            <c:forEach items="${students}" var="s">
              <tr>
                <td><strong><c:out value="${s.number}" /></strong></td>
                <td><c:out value="${s.name}" /></td>
                <td><c:out value="${s.age}" /> yrs</td>
                <td>
                  <c:choose>
                    <c:when test="${s.roomNumber > 0}">
                      <a class="badge badge-success" href="${pageContext.request.contextPath}/rooms/detail?number=${s.roomNumber}">
                        Room <c:out value="${s.roomNumber}" />
                      </a>
                    </c:when>
                    <c:otherwise>
                      <span class="badge badge-muted">Unassigned</span>
                    </c:otherwise>
                  </c:choose>
                </td>
                <td><c:out value="${s.address}" /></td>
                <td>
                  <div class="table-actions">
                    <c:url var="detailUrl" value="/students/detail"><c:param name="number" value="${s.number}" /></c:url>
                    <a class="btn btn-secondary btn-sm" href="${detailUrl}">Profile</a>
                    <c:if test="${sessionScope.currentUser.admin}">
                      <c:url var="editUrl" value="/students/edit"><c:param name="number" value="${s.number}" /></c:url>
                      <a class="btn btn-secondary btn-sm" href="${editUrl}">Edit</a>
                      <details class="confirm-box">
                        <summary class="btn btn-outline-danger btn-sm">Delete</summary>
                        <div class="confirm-popover">
                          <p>Delete <strong><c:out value="${s.name}" /></strong>? Cascade effects: room freed, borrowed books returned, and enrollments removed.</p>
                          <form action="${pageContext.request.contextPath}/students/delete" method="POST">
                            <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}" />
                            <input type="hidden" name="number" value="<c:out value='${s.number}' />" />
                            <button type="submit" class="btn btn-danger btn-sm">Confirm Delete</button>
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
    </c:otherwise>
  </c:choose>
</main>
<%@ include file="/WEB-INF/fragments/footer.jsp" %>
</body>
</html>
