<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html lang="en">
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1">
<link rel="stylesheet" href="${pageContext.request.contextPath}/assets/style.css">
<title><c:out value="${course.code}" /> · Course</title>
</head>
<body class="density-${viewDensity}">
<%@ include file="/WEB-INF/fragments/header.jsp" %>
<main class="page-content">
  <%@ include file="/WEB-INF/fragments/flash.jsp" %>

  <div class="page-header">
    <div>
      <p class="eyebrow">COURSE · <c:out value="${course.code}" /></p>
      <h1><c:out value="${course.title}" /></h1>
    </div>
    <div class="page-actions">
      <a class="btn btn-secondary" href="${pageContext.request.contextPath}/courses">← All Courses</a>
      <c:if test="${sessionScope.currentUser.admin}">
        <c:url var="editUrl" value="/courses/edit"><c:param name="code" value="${course.code}" /></c:url>
        <a class="btn" href="${editUrl}">Edit (Cascade)</a>
      </c:if>
    </div>
  </div>

  <div class="panel">
    <dl class="detail-list">
      <div><dt>Code</dt><dd><c:out value="${course.code}" /></dd></div>
      <div><dt>Coordinator</dt><dd><c:out value="${course.coordinator}" /></dd></div>
      <div><dt>Hours</dt><dd><c:out value="${course.hours}" /> hours</dd></div>
      <div><dt>ECTS Credits</dt><dd><c:out value="${course.credits}" /> ECTS</dd></div>
      <div>
        <dt>Enrollment</dt>
        <dd>
          <c:out value="${course.enrolledCount}" /> / <c:out value="${course.capacity}" />
          <span class="badge ${course.full ? 'badge-danger' : 'badge-success'}">${course.full ? 'Full' : 'Seats Open'}</span>
        </dd>
      </div>
    </dl>
  </div>

  <div class="panel">
    <h2>Enrolled Students in <c:out value="${course.code}" /> (<c:out value="${fn:length(enrollments)}" />)</h2>
    <c:choose>
      <c:when test="${empty enrollments}">
        <p class="muted">No students are enrolled in this course yet.</p>
      </c:when>
      <c:otherwise>
        <div class="table-wrap">
          <table class="data-table">
            <thead>
              <tr><th>Number</th><th>Student</th><th>Enrolled At</th><th>Grade /20</th><th>Status</th><c:if test="${sessionScope.currentUser.admin}"><th>Actions</th></c:if></tr>
            </thead>
            <tbody>
              <c:forEach items="${enrollments}" var="e">
                <tr>
                  <td><strong><c:out value="${e.studentNumber}" /></strong></td>
                  <td>
                    <c:url var="stUrl" value="/students/detail"><c:param name="number" value="${e.studentNumber}" /></c:url>
                    <a href="${stUrl}"><c:out value="${e.studentName}" /></a>
                  </td>
                  <td><c:out value="${e.enrolledAt}" /></td>
                  <td><c:out value="${not empty e.grade ? e.grade : '—'}" /></td>
                  <td>
                    <span class="badge ${e.status == 'PASSED' ? 'badge-success' : (e.status == 'FAILED' ? 'badge-danger' : (e.status == 'CANCELLED' ? 'badge-muted' : 'badge-info'))}">
                      <c:out value="${e.status}" />
                    </span>
                  </td>
                  <c:if test="${sessionScope.currentUser.admin}">
                    <td>
                      <div class="table-actions">
                        <c:url var="editEnrollUrl" value="/enrollments/edit">
                          <c:param name="courseCode" value="${e.courseCode}" />
                          <c:param name="studentNumber" value="${e.studentNumber}" />
                        </c:url>
                        <a class="btn btn-secondary btn-sm" href="${editEnrollUrl}">Edit</a>
                        <form action="${pageContext.request.contextPath}/enrollments/delete" method="POST">
                          <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}" />
                          <input type="hidden" name="courseCode" value="<c:out value='${e.courseCode}' />" />
                          <input type="hidden" name="studentNumber" value="<c:out value='${e.studentNumber}' />" />
                          <input type="hidden" name="from" value="course" />
                          <button type="submit" class="btn btn-outline-danger btn-sm">Unenroll</button>
                        </form>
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

    <c:if test="${sessionScope.currentUser.admin and not course.full}">
      <form class="filter-bar mt-md mb-0" action="${pageContext.request.contextPath}/enrollments/new" method="POST">
        <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}" />
        <input type="hidden" name="courseCode" value="<c:out value='${course.code}' />" />
        <input type="hidden" name="from" value="course" />
        <div class="field">
          <label for="enrollStudent">Enroll a Student in This Course</label>
          <select id="enrollStudent" name="studentNumber" required>
            <option value="">Select a student...</option>
            <c:forEach items="${allStudents}" var="st">
              <option value="<c:out value='${st.number}' />">
                <c:out value="${st.number}" /> — <c:out value="${st.name}" />
              </option>
            </c:forEach>
          </select>
        </div>
        <div class="field">
          <label for="enrollGrade">Grade /20 (optional)</label>
          <input type="number" id="enrollGrade" name="grade" step="0.25" min="0" max="20" placeholder="e.g. 15.0" />
        </div>
        <button type="submit" class="btn">Enroll</button>
      </form>
    </c:if>
  </div>
</main>
<%@ include file="/WEB-INF/fragments/footer.jsp" %>
</body>
</html>
