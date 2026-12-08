<%@ page pageEncoding="UTF-8" %>
<header class="site-header">
  <div class="header-inner">
    <a class="brand" href="${pageContext.request.contextPath}/">
      <span class="brand-mark" aria-hidden="true">S</span>
      <span>School<span class="brand-caption">ACADEMIC MANAGEMENT · JEE</span></span>
    </a>

    <nav aria-label="Primary navigation">
      <a href="${pageContext.request.contextPath}/" class="${activeNav == 'home' ? 'active' : ''}">Home</a>
      <c:if test="${not empty sessionScope.currentUser}">
        <a href="${pageContext.request.contextPath}/students" class="${activeNav == 'students' ? 'active' : ''}">Students</a>
        <a href="${pageContext.request.contextPath}/rooms" class="${activeNav == 'rooms' ? 'active' : ''}">Rooms</a>
        <a href="${pageContext.request.contextPath}/books" class="${activeNav == 'books' ? 'active' : ''}">Books</a>
        <a href="${pageContext.request.contextPath}/courses" class="${activeNav == 'courses' ? 'active' : ''}">Courses</a>
        <a href="${pageContext.request.contextPath}/enrollments" class="${activeNav == 'enrollments' ? 'active' : ''}">Enrollments</a>
        <c:if test="${sessionScope.currentUser.admin}">
          <a href="${pageContext.request.contextPath}/admin" class="nav-admin ${activeNav == 'admin' ? 'active' : ''}">Admin</a>
        </c:if>
      </c:if>
      <a href="${pageContext.request.contextPath}/docs" class="${activeNav == 'docs' ? 'active' : ''}">Docs</a>
    </nav>

    <div class="user-area">
      <c:choose>
        <c:when test="${not empty sessionScope.currentUser}">
          <span class="user-chip">
            <c:out value="${sessionScope.currentUser.fullName}" />
            <span class="badge ${sessionScope.currentUser.admin ? 'badge-success' : 'badge-info'}">
              <c:out value="${sessionScope.currentUser.role.label}" />
            </span>
          </span>
          <form class="inline-form" action="${pageContext.request.contextPath}/logout" method="POST">
            <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}" />
            <button type="submit" class="btn btn-secondary btn-sm">Sign Out</button>
          </form>
        </c:when>
        <c:otherwise>
          <a href="${pageContext.request.contextPath}/login" class="btn btn-sm">Sign In</a>
          <a href="${pageContext.request.contextPath}/register" class="btn btn-secondary btn-sm">Register</a>
        </c:otherwise>
      </c:choose>
    </div>
  </div>
</header>
