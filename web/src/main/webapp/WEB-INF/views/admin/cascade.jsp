<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html lang="en">
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1">
<link rel="stylesheet" href="${pageContext.request.contextPath}/assets/style.css">
<title>Cascades &amp; Referential Integrity · Administration</title>
</head>
<body class="density-${viewDensity}">
<%@ include file="/WEB-INF/fragments/header.jsp" %>
<main class="page-content">
  <%@ include file="/WEB-INF/fragments/flash.jsp" %>

  <div class="page-header">
    <div>
      <p class="eyebrow">ADMINISTRATION · CASCADE MODE &amp; INTEGRITY</p>
      <h1>Cascade Propagation &amp; Referential Integrity</h1>
    </div>
    <div class="page-actions">
      <a class="btn btn-secondary" href="${pageContext.request.contextPath}/admin">← Dashboard</a>
    </div>
  </div>

  <div class="alert ${audit.healthy ? 'alert-success' : 'alert-error'}">
    <strong>Live database status:</strong>
    <c:choose>
      <c:when test="${audit.healthy}">
        Referential integrity verified — 0 orphan records, 0 capacity violations.
      </c:when>
      <c:otherwise>
        Referential inconsistencies were detected. Review the counters below.
      </c:otherwise>
    </c:choose>
  </div>

  <div class="kpi-grid">
    <div class="kpi-card">
      <div class="kpi-label">Students → Invalid Room</div>
      <div class="kpi-value"><c:out value="${audit.orphanStudentRooms}" /></div>
      <div class="kpi-sub">Constraint <code>fk_students_room</code></div>
    </div>
    <div class="kpi-card">
      <div class="kpi-label">Books → Invalid Student</div>
      <div class="kpi-value"><c:out value="${audit.orphanBookBorrowers}" /></div>
      <div class="kpi-sub">Constraint <code>fk_books_student</code></div>
    </div>
    <div class="kpi-card">
      <div class="kpi-label">Enrollments → Orphan Student</div>
      <div class="kpi-value"><c:out value="${audit.orphanEnrollmentStudents}" /></div>
      <div class="kpi-sub">Constraint <code>fk_enrollments_student</code></div>
    </div>
    <div class="kpi-card">
      <div class="kpi-label">Enrollments → Orphan Course</div>
      <div class="kpi-value"><c:out value="${audit.orphanEnrollmentCourses}" /></div>
      <div class="kpi-sub">Constraint <code>fk_enrollments_course</code></div>
    </div>
    <div class="kpi-card">
      <div class="kpi-label">Over-Capacity Rooms</div>
      <div class="kpi-value"><c:out value="${audit.overCapacityRooms}" /></div>
      <div class="kpi-sub">Business validation active</div>
    </div>
    <div class="kpi-card">
      <div class="kpi-label">Over-Capacity Courses</div>
      <div class="kpi-value"><c:out value="${audit.overCapacityCourses}" /></div>
      <div class="kpi-sub">Business validation active</div>
    </div>
  </div>

  <div class="panel">
    <h2>Configured Cascade Rules (InnoDB SQL + Service Layer)</h2>
    <div class="table-wrap mb-0">
      <table class="data-table">
        <thead>
          <tr>
            <th>Parent Entity</th>
            <th>Child Entity</th>
            <th>Foreign Key</th>
            <th>ON UPDATE</th>
            <th>ON DELETE</th>
            <th>CascadeType</th>
            <th>Observable Effect</th>
          </tr>
        </thead>
        <tbody>
          <c:forEach items="${audit.configuredRules}" var="rule">
            <tr>
              <td><strong><c:out value="${rule.parentEntity}" /></strong></td>
              <td><c:out value="${rule.childEntity}" /></td>
              <td><code><c:out value="${rule.foreignKeyName}" /></code></td>
              <td><span class="badge badge-info"><c:out value="${rule.onUpdateAction}" /></span></td>
              <td><span class="badge ${rule.onDeleteAction == 'ON DELETE CASCADE' ? 'badge-danger' : 'badge-warn'}"><c:out value="${rule.onDeleteAction}" /></span></td>
              <td><code><c:out value="${rule.javaCascade}" /></code></td>
              <td><c:out value="${rule.description}" /></td>
            </tr>
          </c:forEach>
        </tbody>
      </table>
    </div>
  </div>

  <div class="panel">
    <h2>Test Cascades Live from the UI</h2>
    <p class="muted">Every edit form allows renaming the primary key and displays a summary report of how many related records were cascaded:</p>
    <div class="page-actions">
      <a class="btn btn-secondary" href="${pageContext.request.contextPath}/rooms">Rename / Delete a Room</a>
      <a class="btn btn-secondary" href="${pageContext.request.contextPath}/students">Rename / Delete a Student</a>
      <a class="btn btn-secondary" href="${pageContext.request.contextPath}/courses">Rename / Delete a Course</a>
      <a class="btn btn-secondary" href="${pageContext.request.contextPath}/books">Rename / Delete a Book</a>
    </div>
  </div>
</main>
<%@ include file="/WEB-INF/fragments/footer.jsp" %>
</body>
</html>
