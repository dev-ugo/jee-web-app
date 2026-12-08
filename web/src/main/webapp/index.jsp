<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html lang="en">
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1">
<link rel="stylesheet" href="${pageContext.request.contextPath}/assets/style.css">
<title>School · Home</title>
</head>
<body class="density-${viewDensity}">
<%@ include file="/WEB-INF/fragments/header.jsp" %>
<main class="page-content">
  <%@ include file="/WEB-INF/fragments/flash.jsp" %>

  <section class="welcome">
    <div class="welcome-copy">
      <p class="eyebrow">ACADEMIC PORTAL · JAVA EE</p>
      <h1>School operations,<br>centralized and reliable.</h1>
      <p>Manage students, residence rooms, library books, academic courses, enrollments, and referential integrity in a role-protected interface.</p>
      <div class="page-actions mt-md">
        <c:choose>
          <c:when test="${not empty sessionScope.currentUser}">
            <a class="btn" href="${pageContext.request.contextPath}/students">Browse Students</a>
            <c:if test="${sessionScope.currentUser.admin}">
              <a class="btn btn-secondary" href="${pageContext.request.contextPath}/admin">Admin Dashboard</a>
            </c:if>
          </c:when>
          <c:otherwise>
            <a class="btn" href="${pageContext.request.contextPath}/login">Sign In</a>
            <a class="btn btn-secondary" href="${pageContext.request.contextPath}/register">Create Account</a>
          </c:otherwise>
        </c:choose>
      </div>
    </div>
    <img src="${pageContext.request.contextPath}/assets/campus.jpg" alt="School campus" class="campus-image">
  </section>

  <div class="section-heading">
    <p class="eyebrow">MANAGEMENT MODULES</p>
    <h2>All school entities</h2>
  </div>

  <div class="action-grid">
    <a class="action-card" href="${pageContext.request.contextPath}/students">
      <span class="card-number">01 · STUDENTS</span>
      <h3>Student Records</h3>
      <p>Full CRUD, search, sorting, and complete profiles with room, borrowed books, and course grade average.</p>
      <span class="card-link">Open directory <span aria-hidden="true">↗</span></span>
    </a>
    <a class="action-card" href="${pageContext.request.contextPath}/rooms">
      <span class="card-number">02 · RESIDENCE</span>
      <h3>Rooms &amp; Capacity</h3>
      <p>Track occupancy, assign, transfer, and release students without exceeding capacity.</p>
      <span class="card-link">Manage rooms <span aria-hidden="true">↗</span></span>
    </a>
    <a class="action-card" href="${pageContext.request.contextPath}/books">
      <span class="card-number">03 · LIBRARY</span>
      <h3>Books &amp; Loans</h3>
      <p>Catalog management, live availability status, exclusive borrowing, returns, and complete loan history.</p>
      <span class="card-link">Browse catalog <span aria-hidden="true">↗</span></span>
    </a>
    <a class="action-card" href="${pageContext.request.contextPath}/courses">
      <span class="card-number">04 · ACADEMICS</span>
      <h3>Courses</h3>
      <p>Course codes, titles, teaching hours, ECTS credits, capacity, coordinator, and enrolled rosters.</p>
      <span class="card-link">View courses <span aria-hidden="true">↗</span></span>
    </a>
    <a class="action-card" href="${pageContext.request.contextPath}/enrollments">
      <span class="card-number">05 · ENROLLMENTS</span>
      <h3>Enrollments &amp; Grades</h3>
      <p>Duplicate-free student-course enrollment, grading out of 20, status tracking, and combined filters.</p>
      <span class="card-link">Manage enrollments <span aria-hidden="true">↗</span></span>
    </a>
    <c:choose>
      <c:when test="${not empty sessionScope.currentUser and sessionScope.currentUser.admin}">
        <a class="action-card" href="${pageContext.request.contextPath}/admin">
          <span class="card-number">06 · ADMINISTRATION</span>
          <h3>Dashboard, Cascades &amp; Roles</h3>
          <p>Global statistics, user account management, referential integrity audits, and CSV exports.</p>
          <span class="card-link">Open admin area <span aria-hidden="true">↗</span></span>
        </a>
      </c:when>
      <c:otherwise>
        <a class="action-card" href="${pageContext.request.contextPath}/login">
          <span class="card-number">06 · AUTHENTICATION</span>
          <h3>Role-Based Access</h3>
          <p>Sign in as a standard user or administrator to access school management features.</p>
          <span class="card-link">Go to sign in <span aria-hidden="true">↗</span></span>
        </a>
      </c:otherwise>
    </c:choose>
  </div>
</main>
<%@ include file="/WEB-INF/fragments/footer.jsp" %>
</body>
</html>
