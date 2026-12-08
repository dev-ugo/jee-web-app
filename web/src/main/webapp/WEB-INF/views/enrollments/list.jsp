<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html lang="en">
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1">
<link rel="stylesheet" href="${pageContext.request.contextPath}/assets/style.css">
<title>Enrollments · School</title>
</head>
<body class="density-${viewDensity}">
<%@ include file="/WEB-INF/fragments/header.jsp" %>
<main class="page-content">
  <%@ include file="/WEB-INF/fragments/flash.jsp" %>

  <div class="page-header">
    <div>
      <p class="eyebrow">ACADEMIC ENROLLMENTS</p>
      <h1>Enrollments (<c:out value="${fn:length(enrollments)}" />)</h1>
    </div>
    <c:if test="${sessionScope.currentUser.admin}">
      <div class="page-actions">
        <a class="btn" href="${pageContext.request.contextPath}/enrollments/new">+ New Enrollment</a>
      </div>
    </c:if>
  </div>

  <form class="filter-bar" action="${pageContext.request.contextPath}/enrollments" method="GET">
    <div class="field">
      <label for="course">Course</label>
      <select id="course" name="course">
        <option value="">All courses</option>
        <c:forEach items="${courses}" var="c">
          <option value="<c:out value='${c.code}' />" ${selectedCourse == c.code ? 'selected' : ''}>
            <c:out value="${c.code}" /> — <c:out value="${c.title}" />
          </option>
        </c:forEach>
      </select>
    </div>
    <div class="field">
      <label for="student">Student</label>
      <select id="student" name="student">
        <option value="">All students</option>
        <c:forEach items="${students}" var="s">
          <option value="<c:out value='${s.number}' />" ${selectedStudent == s.number ? 'selected' : ''}>
            <c:out value="${s.number}" /> — <c:out value="${s.name}" />
          </option>
        </c:forEach>
      </select>
    </div>
    <div class="field">
      <label for="status">Status</label>
      <select id="status" name="status">
        <option value="">All statuses</option>
        <option value="ENROLLED" ${selectedStatus == 'ENROLLED' ? 'selected' : ''}>ENROLLED</option>
        <option value="PASSED" ${selectedStatus == 'PASSED' ? 'selected' : ''}>PASSED</option>
        <option value="FAILED" ${selectedStatus == 'FAILED' ? 'selected' : ''}>FAILED</option>
        <option value="CANCELLED" ${selectedStatus == 'CANCELLED' ? 'selected' : ''}>CANCELLED</option>
      </select>
    </div>
    <button type="submit" class="btn">Filter</button>
    <a class="btn btn-secondary" href="${pageContext.request.contextPath}/enrollments">Reset</a>
  </form>

  <c:choose>
    <c:when test="${empty enrollments}">
      <div class="panel"><p class="mb-0">No enrollments match the selected filters.</p></div>
    </c:when>
    <c:otherwise>
      <div class="table-wrap">
        <table class="data-table">
          <thead>
            <tr>
              <th>Course</th>
              <th>Student</th>
              <th>Date</th>
              <th>Grade /20</th>
              <th>Status</th>
              <c:if test="${sessionScope.currentUser.admin}"><th>Actions</th></c:if>
            </tr>
          </thead>
          <tbody>
            <c:forEach items="${enrollments}" var="e">
              <tr>
                <td>
                  <c:url var="courseUrl" value="/courses/detail"><c:param name="code" value="${e.courseCode}" /></c:url>
                  <a href="${courseUrl}"><strong><c:out value="${e.courseCode}" /></strong></a>
                  <div class="muted"><c:out value="${e.courseTitle}" /></div>
                </td>
                <td>
                  <c:url var="stUrl" value="/students/detail"><c:param name="number" value="${e.studentNumber}" /></c:url>
                  <a href="${stUrl}"><c:out value="${e.studentName}" /></a>
                  <span class="muted"> (<c:out value="${e.studentNumber}" />)</span>
                </td>
                <td><c:out value="${e.enrolledAt}" /></td>
                <td><strong><c:out value="${not empty e.grade ? e.grade : '—'}" /></strong></td>
                <td>
                  <span class="badge ${e.status == 'PASSED' ? 'badge-success' : (e.status == 'FAILED' ? 'badge-danger' : (e.status == 'CANCELLED' ? 'badge-muted' : 'badge-info'))}">
                    <c:out value="${e.status}" />
                  </span>
                </td>
                <c:if test="${sessionScope.currentUser.admin}">
                  <td>
                    <div class="table-actions">
                      <c:url var="editUrl" value="/enrollments/edit">
                        <c:param name="courseCode" value="${e.courseCode}" />
                        <c:param name="studentNumber" value="${e.studentNumber}" />
                      </c:url>
                      <a class="btn btn-secondary btn-sm" href="${editUrl}">Edit</a>
                      <details class="confirm-box">
                        <summary class="btn btn-outline-danger btn-sm">Remove</summary>
                        <div class="confirm-popover">
                          <p>Delete enrollment of <strong><c:out value="${e.studentName}" /></strong> in <strong><c:out value="${e.courseCode}" /></strong>?</p>
                          <form action="${pageContext.request.contextPath}/enrollments/delete" method="POST">
                            <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}" />
                            <input type="hidden" name="courseCode" value="<c:out value='${e.courseCode}' />" />
                            <input type="hidden" name="studentNumber" value="<c:out value='${e.studentNumber}' />" />
                            <button type="submit" class="btn btn-danger btn-sm">Confirm</button>
                          </form>
                        </div>
                      </details>
                    </div>
                  </td>
                </c:if>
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
