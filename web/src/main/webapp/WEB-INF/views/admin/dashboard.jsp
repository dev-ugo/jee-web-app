<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html lang="en">
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1">
<link rel="stylesheet" href="${pageContext.request.contextPath}/assets/style.css">
<title>Admin Dashboard · School</title>
</head>
<body class="density-${viewDensity}">
<%@ include file="/WEB-INF/fragments/header.jsp" %>
<main class="page-content">
  <%@ include file="/WEB-INF/fragments/flash.jsp" %>

  <div class="page-header">
    <div>
      <p class="eyebrow">ADMINISTRATION · OVERVIEW</p>
      <h1>Global Dashboard</h1>
    </div>
    <div class="page-actions">
      <a class="btn btn-secondary" href="${pageContext.request.contextPath}/admin/users">Accounts &amp; Roles (<c:out value="${stats.totalUsers}" />)</a>
      <a class="btn btn-secondary" href="${pageContext.request.contextPath}/admin/cascade">Integrity &amp; Cascades</a>
    </div>
  </div>

  <div class="kpi-grid">
    <div class="kpi-card">
      <div class="kpi-label">Students</div>
      <div class="kpi-value"><c:out value="${stats.totalStudents}" /></div>
      <div class="kpi-sub"><c:out value="${stats.housedStudents}" /> housed on campus</div>
    </div>
    <div class="kpi-card">
      <div class="kpi-label">Rooms</div>
      <div class="kpi-value"><c:out value="${stats.totalRooms}" /></div>
      <div class="kpi-sub">Occupancy: <c:out value="${stats.roomOccupancyPercent}" />% (<c:out value="${stats.housedStudents}" />/<c:out value="${stats.totalRoomCapacity}" />)</div>
    </div>
    <div class="kpi-card">
      <div class="kpi-label">Library</div>
      <div class="kpi-value"><c:out value="${stats.totalBooks}" /></div>
      <div class="kpi-sub"><c:out value="${stats.availableBooks}" /> available · <c:out value="${stats.borrowedBooks}" /> borrowed</div>
    </div>
    <div class="kpi-card">
      <div class="kpi-label">Courses</div>
      <div class="kpi-value"><c:out value="${stats.totalCourses}" /></div>
      <div class="kpi-sub"><c:out value="${stats.totalEnrollments}" /> enrollment(s) · <c:out value="${stats.passedEnrollments}" /> passed</div>
    </div>
    <div class="kpi-card">
      <div class="kpi-label">Overall Average</div>
      <div class="kpi-value">
        <c:choose>
          <c:when test="${not empty stats.averageGrade}"><c:out value="${stats.averageGrade}" />/20</c:when>
          <c:otherwise>—</c:otherwise>
        </c:choose>
      </div>
      <div class="kpi-sub">Across all graded courses</div>
    </div>
    <div class="kpi-card">
      <div class="kpi-label">DB Integrity</div>
      <div class="kpi-value">
        <span class="badge ${audit.healthy ? 'badge-success' : 'badge-danger'}">
          ${audit.healthy ? 'Healthy (0 orphans)' : 'Issue detected'}
        </span>
      </div>
      <div class="kpi-sub"><c:out value="${stats.adminUsers}" /> admin(s) / <c:out value="${stats.totalUsers}" /> account(s)</div>
    </div>
  </div>

  <div class="panel">
    <h2>Quick Actions &amp; CSV Exports</h2>
    <div class="page-actions">
      <a class="btn btn-sm" href="${pageContext.request.contextPath}/students/new">+ Student</a>
      <a class="btn btn-sm" href="${pageContext.request.contextPath}/rooms/new">+ Room</a>
      <a class="btn btn-sm" href="${pageContext.request.contextPath}/books/new">+ Book</a>
      <a class="btn btn-sm" href="${pageContext.request.contextPath}/courses/new">+ Course</a>
      <a class="btn btn-sm" href="${pageContext.request.contextPath}/enrollments/new">+ Enrollment</a>
      <a class="btn btn-secondary btn-sm" href="${pageContext.request.contextPath}/admin/export?entity=students">CSV Students</a>
      <a class="btn btn-secondary btn-sm" href="${pageContext.request.contextPath}/admin/export?entity=rooms">CSV Rooms</a>
      <a class="btn btn-secondary btn-sm" href="${pageContext.request.contextPath}/admin/export?entity=books">CSV Books</a>
      <a class="btn btn-secondary btn-sm" href="${pageContext.request.contextPath}/admin/export?entity=courses">CSV Courses</a>
      <a class="btn btn-secondary btn-sm" href="${pageContext.request.contextPath}/admin/export?entity=enrollments">CSV Enrollments</a>
    </div>
  </div>

  <div class="two-col">
    <div class="panel">
      <h2>Room Occupancy</h2>
      <div class="table-wrap mb-0">
        <table class="data-table">
          <thead><tr><th>Room</th><th>Building</th><th>Occupancy</th></tr></thead>
          <tbody>
            <c:forEach items="${rooms}" var="r">
              <tr>
                <td><a href="${pageContext.request.contextPath}/rooms/detail?number=${r.roomNumber}"><strong>#<c:out value="${r.roomNumber}" /></strong></a></td>
                <td><c:out value="${r.building}" /></td>
                <td>
                  <c:out value="${r.occupantsCount}" />/<c:out value="${r.capacity}" />
                  <progress class="progress-bar ${r.full ? 'full' : ''}" max="${r.capacity}" value="${r.occupantsCount}"></progress>
                </td>
              </tr>
            </c:forEach>
          </tbody>
        </table>
      </div>
    </div>

    <div class="panel">
      <h2>Course Capacity</h2>
      <div class="table-wrap mb-0">
        <table class="data-table">
          <thead><tr><th>Course</th><th>Coordinator</th><th>Enrolled</th></tr></thead>
          <tbody>
            <c:forEach items="${courses}" var="c">
              <tr>
                <td>
                  <c:url var="courseUrl" value="/courses/detail"><c:param name="code" value="${c.code}" /></c:url>
                  <a href="${courseUrl}"><strong><c:out value="${c.code}" /></strong></a>
                </td>
                <td><c:out value="${c.coordinator}" /></td>
                <td>
                  <c:out value="${c.enrolledCount}" />/<c:out value="${c.capacity}" />
                  <progress class="progress-bar ${c.full ? 'full' : ''}" max="${c.capacity}" value="${c.enrolledCount}"></progress>
                </td>
              </tr>
            </c:forEach>
          </tbody>
        </table>
      </div>
    </div>
  </div>

  <div class="panel">
    <h2>Recent Library Activity</h2>
    <c:choose>
      <c:when test="${empty recentLoans}">
        <p class="muted mb-0">No loan activity recorded yet.</p>
      </c:when>
      <c:otherwise>
        <div class="table-wrap mb-0">
          <table class="data-table">
            <thead><tr><th>Book</th><th>Student</th><th>Borrowed</th><th>Returned</th><th>Status</th></tr></thead>
            <tbody>
              <c:forEach items="${recentLoans}" var="loan">
                <tr>
                  <td>
                    <c:url var="bookUrl" value="/books/detail"><c:param name="callNumber" value="${loan.bookCallNumber}" /></c:url>
                    <a href="${bookUrl}"><strong><c:out value="${loan.bookCallNumber}" /></strong></a> — <c:out value="${loan.bookTitle}" />
                  </td>
                  <td><c:out value="${loan.studentNameSnapshot}" /></td>
                  <td><c:out value="${loan.borrowedAt}" /></td>
                  <td><c:out value="${not empty loan.returnedAt ? loan.returnedAt : '—'}" /></td>
                  <td>
                    <span class="badge ${loan.active ? 'badge-warn' : 'badge-success'}">
                      ${loan.active ? 'Active' : 'Returned'}
                    </span>
                  </td>
                </tr>
              </c:forEach>
            </tbody>
          </table>
        </div>
      </c:otherwise>
    </c:choose>
  </div>
</main>
<%@ include file="/WEB-INF/fragments/footer.jsp" %>
</body>
</html>
