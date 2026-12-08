<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html lang="en">
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1">
<link rel="stylesheet" href="${pageContext.request.contextPath}/assets/style.css">
<title><c:out value="${detail.student.name}" /> · Student Profile</title>
</head>
<body class="density-${viewDensity}">
<%@ include file="/WEB-INF/fragments/header.jsp" %>
<main class="page-content">
  <%@ include file="/WEB-INF/fragments/flash.jsp" %>

  <div class="page-header">
    <div>
      <p class="eyebrow">STUDENT PROFILE · <c:out value="${detail.student.number}" /></p>
      <h1><c:out value="${detail.student.name}" /></h1>
    </div>
    <div class="page-actions">
      <a class="btn btn-secondary" href="${pageContext.request.contextPath}/students">← All Students</a>
      <c:if test="${sessionScope.currentUser.admin}">
        <c:url var="editUrl" value="/students/edit"><c:param name="number" value="${detail.student.number}" /></c:url>
        <a class="btn" href="${editUrl}">Edit (Cascade)</a>
        <details class="confirm-box">
          <summary class="btn btn-outline-danger">Delete</summary>
          <div class="confirm-popover">
            <p>Confirm cascade deletion of <strong><c:out value="${detail.student.name}" /></strong>?
              Frees their room, returns <c:out value="${fn:length(detail.borrowedBooks)}" /> book(s), and removes <c:out value="${fn:length(detail.enrollments)}" /> enrollment(s).</p>
            <form action="${pageContext.request.contextPath}/students/delete" method="POST">
              <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}" />
              <input type="hidden" name="number" value="<c:out value='${detail.student.number}' />" />
              <button type="submit" class="btn btn-danger btn-sm">Delete Permanently</button>
            </form>
          </div>
        </details>
      </c:if>
    </div>
  </div>

  <div class="panel">
    <h2>General Information</h2>
    <dl class="detail-list">
      <div><dt>Student Number</dt><dd><c:out value="${detail.student.number}" /></dd></div>
      <div><dt>Age</dt><dd><c:out value="${detail.student.age}" /> yrs</dd></div>
      <div><dt>Address</dt><dd><c:out value="${not empty detail.student.address ? detail.student.address : 'Not provided'}" /></dd></div>
      <div>
        <dt>Grade Average</dt>
        <dd>
          <c:choose>
            <c:when test="${not empty detail.averageGrade}">
              <span class="badge ${detail.averageGrade >= 10 ? 'badge-success' : 'badge-danger'}">
                <c:out value="${detail.averageGrade}" /> / 20
              </span>
            </c:when>
            <c:otherwise><span class="muted">No grades yet</span></c:otherwise>
          </c:choose>
        </dd>
      </div>
    </dl>
  </div>

  <div class="two-col">
    <div class="panel">
      <h2>Housing (Room)</h2>
      <c:choose>
        <c:when test="${not empty detail.room}">
          <dl class="detail-list">
            <div><dt>Room Number</dt><dd><a href="${pageContext.request.contextPath}/rooms/detail?number=${detail.room.roomNumber}">Room #<c:out value="${detail.room.roomNumber}" /></a></dd></div>
            <div><dt>Building</dt><dd><c:out value="${detail.room.building}" /></dd></div>
            <div><dt>Monthly Rent</dt><dd><c:out value="${detail.room.monthlyRent}" /> €</dd></div>
            <div><dt>Occupancy</dt><dd><c:out value="${detail.room.occupantsCount}" /> / <c:out value="${detail.room.capacity}" /></dd></div>
          </dl>
          <c:if test="${sessionScope.currentUser.admin}">
            <form class="mt-md" action="${pageContext.request.contextPath}/rooms/release" method="POST">
              <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}" />
              <input type="hidden" name="studentNumber" value="<c:out value='${detail.student.number}' />" />
              <input type="hidden" name="from" value="student" />
              <button type="submit" class="btn btn-outline-danger btn-sm">Release Room</button>
            </form>
          </c:if>
        </c:when>
        <c:otherwise>
          <p class="muted">This student is not currently assigned to any room.</p>
        </c:otherwise>
      </c:choose>

      <c:if test="${sessionScope.currentUser.admin}">
        <form class="mt-md" action="${pageContext.request.contextPath}/rooms/assign" method="POST">
          <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}" />
          <input type="hidden" name="studentNumber" value="<c:out value='${detail.student.number}' />" />
          <input type="hidden" name="from" value="student" />
          <div class="field">
            <label for="assignRoom">Assign or Transfer Room</label>
            <select id="assignRoom" name="roomNumber" required>
              <option value="">Select an available room...</option>
              <c:forEach items="${rooms}" var="r">
                <c:if test="${not r.full and r.roomNumber != detail.student.roomNumber}">
                  <option value="${r.roomNumber}">
                    Room #<c:out value="${r.roomNumber}" /> — <c:out value="${r.building}" /> (<c:out value="${r.availableSpots}" /> spot(s) free)
                  </option>
                </c:if>
              </c:forEach>
            </select>
          </div>
          <button type="submit" class="btn btn-sm">Assign Room</button>
        </form>
      </c:if>
    </div>

    <div class="panel">
      <h2>Borrowed Books (<c:out value="${fn:length(detail.borrowedBooks)}" />)</h2>
      <c:choose>
        <c:when test="${empty detail.borrowedBooks}">
          <p class="muted">No books currently borrowed by this student.</p>
        </c:when>
        <c:otherwise>
          <div class="table-wrap">
            <table class="data-table">
              <thead><tr><th>Call Number</th><th>Title</th><th>Loan Date</th><th>Action</th></tr></thead>
              <tbody>
                <c:forEach items="${detail.borrowedBooks}" var="b">
                  <tr>
                    <td>
                      <c:url var="bookUrl" value="/books/detail"><c:param name="callNumber" value="${b.callNumber}" /></c:url>
                      <a href="${bookUrl}"><strong><c:out value="${b.callNumber}" /></strong></a>
                    </td>
                    <td><c:out value="${b.title}" /></td>
                    <td><c:out value="${b.loanDate}" /></td>
                    <td>
                      <form action="${pageContext.request.contextPath}/books/return" method="POST">
                        <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}" />
                        <input type="hidden" name="callNumber" value="<c:out value='${b.callNumber}' />" />
                        <input type="hidden" name="studentNumber" value="<c:out value='${detail.student.number}' />" />
                        <input type="hidden" name="from" value="student" />
                        <button type="submit" class="btn btn-secondary btn-sm">Return</button>
                      </form>
                    </td>
                  </tr>
                </c:forEach>
              </tbody>
            </table>
          </div>
        </c:otherwise>
      </c:choose>
      <a class="btn btn-secondary btn-sm" href="${pageContext.request.contextPath}/books?status=available">Borrow a Book</a>
    </div>
  </div>

  <div class="panel">
    <h2>Course Enrollments (<c:out value="${fn:length(detail.enrollments)}" />)</h2>
    <c:choose>
      <c:when test="${empty detail.enrollments}">
        <p class="muted">Not enrolled in any course yet.</p>
      </c:when>
      <c:otherwise>
        <div class="table-wrap">
          <table class="data-table">
            <thead>
              <tr><th>Course Code</th><th>Title</th><th>Date</th><th>Grade /20</th><th>Status</th><c:if test="${sessionScope.currentUser.admin}"><th>Actions</th></c:if></tr>
            </thead>
            <tbody>
              <c:forEach items="${detail.enrollments}" var="e">
                <tr>
                  <td>
                    <c:url var="courseUrl" value="/courses/detail"><c:param name="code" value="${e.courseCode}" /></c:url>
                    <a href="${courseUrl}"><strong><c:out value="${e.courseCode}" /></strong></a>
                  </td>
                  <td><c:out value="${e.courseTitle}" /></td>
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
                        <a class="btn btn-secondary btn-sm" href="${editEnrollUrl}">Grade</a>
                        <form action="${pageContext.request.contextPath}/enrollments/delete" method="POST">
                          <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}" />
                          <input type="hidden" name="courseCode" value="<c:out value='${e.courseCode}' />" />
                          <input type="hidden" name="studentNumber" value="<c:out value='${e.studentNumber}' />" />
                          <input type="hidden" name="from" value="student" />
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

    <c:if test="${sessionScope.currentUser.admin}">
      <form class="filter-bar mt-md mb-0" action="${pageContext.request.contextPath}/enrollments/new" method="POST">
        <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}" />
        <input type="hidden" name="studentNumber" value="<c:out value='${detail.student.number}' />" />
        <input type="hidden" name="from" value="student" />
        <div class="field">
          <label for="quickCourse">Quick Enroll in Course</label>
          <select id="quickCourse" name="courseCode" required>
            <option value="">Select a course...</option>
            <c:forEach items="${courses}" var="c">
              <option value="<c:out value='${c.code}' />" ${c.full ? 'disabled' : ''}>
                <c:out value="${c.code}" /> — <c:out value="${c.title}" /> (<c:out value="${c.enrolledCount}" />/<c:out value="${c.capacity}" />)
              </option>
            </c:forEach>
          </select>
        </div>
        <div class="field">
          <label for="quickGrade">Grade /20 (optional)</label>
          <input type="number" id="quickGrade" name="grade" step="0.25" min="0" max="20" placeholder="e.g. 14.5" />
        </div>
        <button type="submit" class="btn">Enroll</button>
      </form>
    </c:if>
  </div>
</main>
<%@ include file="/WEB-INF/fragments/footer.jsp" %>
</body>
</html>
