<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html lang="en">
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1">
<link rel="stylesheet" href="${pageContext.request.contextPath}/assets/style.css">
<title>${editMode ? 'Edit Room' : 'Add Room'} · School</title>
</head>
<body class="density-${viewDensity}">
<%@ include file="/WEB-INF/fragments/header.jsp" %>
<main class="page-content">
  <div class="panel panel-narrow">
    <p class="eyebrow">ROOMS · ${editMode ? 'EDIT & CASCADE' : 'CREATE'}</p>
    <h1>${editMode ? 'Edit Room #' : 'Add Room'}<c:if test="${editMode}"><c:out value="${originalRoomNumber}" /></c:if></h1>

    <c:if test="${editMode}">
      <div class="alert alert-info">
        <strong>Cascade active:</strong> changing the room number automatically updates all students assigned to this room (<code>ON UPDATE CASCADE</code>).
      </div>
    </c:if>

    <c:if test="${not empty errorMessage}">
      <div class="alert alert-error"><c:out value="${errorMessage}" /></div>
    </c:if>

    <form action="${pageContext.request.contextPath}${editMode ? '/rooms/edit' : '/rooms/new'}" method="POST">
      <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}" />
      <c:if test="${editMode}">
        <input type="hidden" name="originalRoomNumber" value="<c:out value='${originalRoomNumber}' />" />
      </c:if>

      <div class="form-grid">
        <div class="field">
          <label for="roomNumber">Room Number *</label>
          <input type="number" id="roomNumber" name="roomNumber" required min="1"
                 placeholder="e.g. 203" value="<c:out value='${not empty formRoomNumber ? formRoomNumber : room.roomNumber}' />" />
        </div>
        <div class="field">
          <label for="building">Building</label>
          <input type="text" id="building" name="building" maxlength="100"
                 placeholder="e.g. Building B" value="<c:out value='${not empty formBuilding ? formBuilding : room.building}' />" />
        </div>
        <div class="field">
          <label for="monthlyRent">Monthly Rent (€) *</label>
          <input type="number" id="monthlyRent" name="monthlyRent" required min="0" step="0.01"
                 placeholder="e.g. 420.00" value="<c:out value='${not empty formMonthlyRent ? formMonthlyRent : room.monthlyRent}' />" />
        </div>
        <div class="field">
          <label for="capacity">Maximum Capacity *</label>
          <input type="number" id="capacity" name="capacity" required min="1" max="20"
                 value="<c:out value='${not empty formCapacity ? formCapacity : (not empty room ? room.capacity : 2)}' />" />
        </div>
      </div>

      <div class="page-actions">
        <button type="submit" class="btn">${editMode ? 'Save Changes' : 'Create Room'}</button>
        <a class="btn btn-secondary" href="${pageContext.request.contextPath}/rooms">Cancel</a>
      </div>
    </form>
  </div>
</main>
<%@ include file="/WEB-INF/fragments/footer.jsp" %>
</body>
</html>
