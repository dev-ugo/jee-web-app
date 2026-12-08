<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html lang="en">
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1">
<link rel="stylesheet" href="${pageContext.request.contextPath}/assets/style.css">
<title>${editMode ? 'Edit Course' : 'Add Course'} · School</title>
</head>
<body class="density-${viewDensity}">
<%@ include file="/WEB-INF/fragments/header.jsp" %>
<main class="page-content">
  <div class="panel panel-narrow">
    <p class="eyebrow">COURSES · ${editMode ? 'EDIT & CASCADE' : 'CREATE'}</p>
    <h1>${editMode ? 'Edit Course ' : 'Add Course'}<c:if test="${editMode}"><c:out value="${originalCode}" /></c:if></h1>

    <c:if test="${editMode}">
      <div class="alert alert-info">
        <strong>Cascade active:</strong> changing the course code automatically updates all linked enrollments (<code>ON UPDATE CASCADE</code>).
      </div>
    </c:if>

    <c:if test="${not empty errorMessage}">
      <div class="alert alert-error"><c:out value="${errorMessage}" /></div>
    </c:if>

    <form action="${pageContext.request.contextPath}${editMode ? '/courses/edit' : '/courses/new'}" method="POST">
      <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}" />
      <c:if test="${editMode}">
        <input type="hidden" name="originalCode" value="<c:out value='${originalCode}' />" />
      </c:if>

      <div class="form-grid">
        <div class="field">
          <label for="code">Course Code *</label>
          <input type="text" id="code" name="code" required maxlength="50"
                 placeholder="e.g. JEE-202" value="<c:out value='${not empty formCode ? formCode : course.code}' />" />
        </div>
        <div class="field">
          <label for="coordinator">Coordinator *</label>
          <input type="text" id="coordinator" name="coordinator" required maxlength="255"
                 placeholder="e.g. Prof. M. Durand" value="<c:out value='${not empty formCoordinator ? formCoordinator : course.coordinator}' />" />
        </div>
      </div>

      <div class="field">
        <label for="title">Course Title *</label>
        <input type="text" id="title" name="title" required maxlength="255"
               placeholder="e.g. Distributed Architecture & Microservices" value="<c:out value='${not empty formTitle ? formTitle : course.title}' />" />
      </div>

      <div class="form-grid">
        <div class="field">
          <label for="hours">Hours *</label>
          <input type="number" id="hours" name="hours" required min="1" max="500"
                 value="<c:out value='${not empty formHours ? formHours : (not empty course ? course.hours : 36)}' />" />
        </div>
        <div class="field">
          <label for="credits">ECTS Credits *</label>
          <input type="number" id="credits" name="credits" required min="1" max="30"
                 value="<c:out value='${not empty formCredits ? formCredits : (not empty course ? course.credits : 4)}' />" />
        </div>
        <div class="field">
          <label for="capacity">Maximum Capacity *</label>
          <input type="number" id="capacity" name="capacity" required min="1" max="500"
                 value="<c:out value='${not empty formCapacity ? formCapacity : (not empty course ? course.capacity : 30)}' />" />
        </div>
      </div>

      <div class="page-actions">
        <button type="submit" class="btn">${editMode ? 'Save Changes' : 'Create Course'}</button>
        <a class="btn btn-secondary" href="${pageContext.request.contextPath}/courses">Cancel</a>
      </div>
    </form>
  </div>
</main>
<%@ include file="/WEB-INF/fragments/footer.jsp" %>
</body>
</html>
