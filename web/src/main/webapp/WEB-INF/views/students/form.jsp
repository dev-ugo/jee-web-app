<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html lang="en">
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1">
<link rel="stylesheet" href="${pageContext.request.contextPath}/assets/style.css">
<title>${editMode ? 'Edit Student' : 'Add Student'} · School</title>
</head>
<body class="density-${viewDensity}">
<%@ include file="/WEB-INF/fragments/header.jsp" %>
<main class="page-content">
  <div class="panel panel-narrow">
    <p class="eyebrow">STUDENTS · ${editMode ? 'EDIT & CASCADE' : 'CREATE'}</p>
    <h1>${editMode ? 'Edit Student ' : 'Add Student'}<c:if test="${editMode}"><c:out value="${originalNumber}" /></c:if></h1>

    <c:if test="${editMode}">
      <div class="alert alert-info">
        <strong>Cascade active:</strong> changing the student number automatically updates their borrowed books and course enrollments (<code>ON UPDATE CASCADE</code>).
      </div>
    </c:if>

    <c:if test="${not empty errorMessage}">
      <div class="alert alert-error"><c:out value="${errorMessage}" /></div>
    </c:if>

    <form action="${pageContext.request.contextPath}${editMode ? '/students/edit' : '/students/new'}" method="POST">
      <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}" />
      <c:if test="${editMode}">
        <input type="hidden" name="originalNumber" value="<c:out value='${originalNumber}' />" />
      </c:if>

      <div class="form-grid">
        <div class="field">
          <label for="studentNumber">Student Number ${editMode ? '(Primary Key) ' : ''}*</label>
          <input type="text" id="studentNumber" name="studentNumber" required maxlength="255"
                 placeholder="e.g. S005" value="<c:out value='${not empty formNumber ? formNumber : student.number}' />" />
          <c:if test="${editMode}">
            <span class="field-hint">Editable: cascaded to related entities.</span>
          </c:if>
        </div>

        <div class="field">
          <label for="name">Full Name *</label>
          <input type="text" id="name" name="name" required maxlength="255"
                 placeholder="e.g. Nadia Benali" value="<c:out value='${not empty formName ? formName : student.name}' />" />
        </div>

        <div class="field">
          <label for="age">Age *</label>
          <input type="number" id="age" name="age" required min="5" max="120"
                 placeholder="e.g. 21" value="<c:out value='${not empty formAge ? formAge : (editMode ? student.age : "")}' />" />
        </div>

        <div class="field">
          <label for="roomNumber">Room (optional)</label>
          <c:set var="currentRoom" value="${not empty formRoomNumber ? formRoomNumber : (not empty student and student.roomNumber > 0 ? student.roomNumber.toString() : '')}" />
          <select id="roomNumber" name="roomNumber">
            <option value="">No room${editMode ? ' (unassign)' : ''}</option>
            <c:forEach items="${rooms}" var="r">
              <c:set var="isCurrent" value="${currentRoom == r.roomNumber.toString()}" />
              <option value="${r.roomNumber}" ${isCurrent ? 'selected' : ''} ${r.full and not isCurrent ? 'disabled' : ''}>
                Room #<c:out value="${r.roomNumber}" /> — <c:out value="${r.building}" />
                (<c:out value="${r.occupantsCount}" />/<c:out value="${r.capacity}" />${r.full and not isCurrent ? ' · Full' : ''})
              </option>
            </c:forEach>
          </select>
        </div>
      </div>

      <div class="field">
        <label for="address">Postal Address</label>
        <input type="text" id="address" name="address" maxlength="1000"
               placeholder="e.g. 15 Republic Street, 75011 Paris"
               value="<c:out value='${not empty formAddress ? formAddress : student.address}' />" />
      </div>

      <div class="page-actions">
        <button type="submit" class="btn">${editMode ? 'Save Changes' : 'Create Student'}</button>
        <c:choose>
          <c:when test="${editMode}">
            <c:url var="backUrl" value="/students/detail"><c:param name="number" value="${originalNumber}" /></c:url>
            <a class="btn btn-secondary" href="${backUrl}">Cancel</a>
          </c:when>
          <c:otherwise>
            <a class="btn btn-secondary" href="${pageContext.request.contextPath}/students">Cancel</a>
          </c:otherwise>
        </c:choose>
      </div>
    </form>
  </div>
</main>
<%@ include file="/WEB-INF/fragments/footer.jsp" %>
</body>
</html>
