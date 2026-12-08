<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html lang="en">
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1">
<link rel="stylesheet" href="${pageContext.request.contextPath}/assets/style.css">
<title>${editMode ? 'Edit Enrollment' : 'New Enrollment'} · School</title>
</head>
<body class="density-${viewDensity}">
<%@ include file="/WEB-INF/fragments/header.jsp" %>
<main class="page-content">
  <div class="panel panel-narrow">
    <p class="eyebrow">ENROLLMENTS · ${editMode ? 'EDIT' : 'CREATE'}</p>
    <h1>${editMode ? 'Edit Enrollment' : 'Enroll Student in Course'}</h1>

    <c:if test="${not empty errorMessage}">
      <div class="alert alert-error"><c:out value="${errorMessage}" /></div>
    </c:if>

    <form action="${pageContext.request.contextPath}${editMode ? '/enrollments/edit' : '/enrollments/new'}" method="POST">
      <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}" />

      <c:choose>
        <c:when test="${editMode}">
          <input type="hidden" name="courseCode" value="<c:out value='${enrollment.courseCode}' />" />
          <input type="hidden" name="studentNumber" value="<c:out value='${enrollment.studentNumber}' />" />
          <dl class="detail-list mb-0">
            <div><dt>Course</dt><dd><c:out value="${enrollment.courseCode}" /> — <c:out value="${enrollment.courseTitle}" /></dd></div>
            <div><dt>Student</dt><dd><c:out value="${enrollment.studentName}" /> (<c:out value="${enrollment.studentNumber}" />)</dd></div>
          </dl>
        </c:when>
        <c:otherwise>
          <div class="form-grid">
            <div class="field">
              <label for="courseCode">Course *</label>
              <select id="courseCode" name="courseCode" required>
                <option value="">Select a course...</option>
                <c:forEach items="${courses}" var="c">
                  <option value="<c:out value='${c.code}' />" ${formCourse == c.code ? 'selected' : ''} ${c.full ? 'disabled' : ''}>
                    <c:out value="${c.code}" /> — <c:out value="${c.title}" /> (<c:out value="${c.enrolledCount}" />/<c:out value="${c.capacity}" />${c.full ? ' · Full' : ''})
                  </option>
                </c:forEach>
              </select>
            </div>
            <div class="field">
              <label for="studentNumber">Student *</label>
              <select id="studentNumber" name="studentNumber" required>
                <option value="">Select a student...</option>
                <c:forEach items="${students}" var="st">
                  <option value="<c:out value='${st.number}' />" ${formStudent == st.number ? 'selected' : ''}>
                    <c:out value="${st.number}" /> — <c:out value="${st.name}" />
                  </option>
                </c:forEach>
              </select>
            </div>
          </div>
        </c:otherwise>
      </c:choose>

      <div class="form-grid mt-md">
        <div class="field">
          <label for="grade">Grade out of 20 (optional)</label>
          <input type="number" id="grade" name="grade" step="0.25" min="0" max="20"
                 placeholder="e.g. 14.50" value="<c:out value='${not empty formGrade ? formGrade : enrollment.grade}' />" />
          <span class="field-hint">Leave blank if not yet graded.</span>
        </div>

        <div class="field">
          <label for="status">Academic Status</label>
          <c:set var="curStatus" value="${not empty formStatus ? formStatus : enrollment.status}" />
          <select id="status" name="status">
            <option value="">Auto from grade</option>
            <option value="ENROLLED" ${curStatus == 'ENROLLED' ? 'selected' : ''}>ENROLLED</option>
            <option value="PASSED" ${curStatus == 'PASSED' ? 'selected' : ''}>PASSED</option>
            <option value="FAILED" ${curStatus == 'FAILED' ? 'selected' : ''}>FAILED</option>
            <option value="CANCELLED" ${curStatus == 'CANCELLED' ? 'selected' : ''}>CANCELLED</option>
          </select>
        </div>
      </div>

      <div class="page-actions">
        <button type="submit" class="btn">${editMode ? 'Update Enrollment' : 'Save Enrollment'}</button>
        <a class="btn btn-secondary" href="${pageContext.request.contextPath}/enrollments">Cancel</a>
      </div>
    </form>
  </div>
</main>
<%@ include file="/WEB-INF/fragments/footer.jsp" %>
</body>
</html>
