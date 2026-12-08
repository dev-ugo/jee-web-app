<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html lang="en">
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1">
<link rel="stylesheet" href="${pageContext.request.contextPath}/assets/style.css">
<title>Room #<c:out value="${room.roomNumber}" /> · School</title>
</head>
<body class="density-${viewDensity}">
<%@ include file="/WEB-INF/fragments/header.jsp" %>
<main class="page-content">
  <%@ include file="/WEB-INF/fragments/flash.jsp" %>

  <div class="page-header">
    <div>
      <p class="eyebrow">RESIDENCE · ROOM DETAIL</p>
      <h1>Room #<c:out value="${room.roomNumber}" /></h1>
    </div>
    <div class="page-actions">
      <a class="btn btn-secondary" href="${pageContext.request.contextPath}/rooms">← All Rooms</a>
      <c:if test="${sessionScope.currentUser.admin}">
        <a class="btn" href="${pageContext.request.contextPath}/rooms/edit?number=${room.roomNumber}">Edit (Cascade)</a>
      </c:if>
    </div>
  </div>

  <div class="panel">
    <dl class="detail-list">
      <div><dt>Room Number</dt><dd><c:out value="${room.roomNumber}" /></dd></div>
      <div><dt>Building</dt><dd><c:out value="${not empty room.building ? room.building : 'Not specified'}" /></dd></div>
      <div><dt>Monthly Rent</dt><dd><c:out value="${room.monthlyRent}" /> €</dd></div>
      <div>
        <dt>Occupancy</dt>
        <dd>
          <c:out value="${room.occupantsCount}" /> / <c:out value="${room.capacity}" />
          <span class="badge ${room.full ? 'badge-danger' : 'badge-success'}">
            ${room.full ? 'Full' : 'Available'}
          </span>
        </dd>
      </div>
    </dl>
  </div>

  <div class="panel">
    <h2>Current Occupants (<c:out value="${fn:length(occupants)}" />)</h2>
    <c:choose>
      <c:when test="${empty occupants}">
        <p class="muted">No students are currently assigned to this room.</p>
      </c:when>
      <c:otherwise>
        <div class="table-wrap">
          <table class="data-table">
            <thead><tr><th>Number</th><th>Name</th><th>Age</th><th>Actions</th></tr></thead>
            <tbody>
              <c:forEach items="${occupants}" var="occ">
                <tr>
                  <td><strong><c:out value="${occ.number}" /></strong></td>
                  <td><c:out value="${occ.name}" /></td>
                  <td><c:out value="${occ.age}" /> yrs</td>
                  <td>
                    <div class="table-actions">
                      <c:url var="stUrl" value="/students/detail"><c:param name="number" value="${occ.number}" /></c:url>
                      <a class="btn btn-secondary btn-sm" href="${stUrl}">Student Profile</a>
                      <c:if test="${sessionScope.currentUser.admin}">
                        <form action="${pageContext.request.contextPath}/rooms/release" method="POST">
                          <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}" />
                          <input type="hidden" name="studentNumber" value="<c:out value='${occ.number}' />" />
                          <input type="hidden" name="roomNumber" value="${room.roomNumber}" />
                          <button type="submit" class="btn btn-outline-danger btn-sm">Release</button>
                        </form>
                      </c:if>
                    </div>
                  </td>
                </tr>
              </c:forEach>
            </tbody>
          </table>
        </div>
      </c:otherwise>
    </c:choose>

    <c:if test="${sessionScope.currentUser.admin}">
      <c:choose>
        <c:when test="${room.full}">
          <div class="alert alert-warn mt-md mb-0">
            Maximum capacity reached (<c:out value="${room.occupantsCount}" />/<c:out value="${room.capacity}" />). Release an occupant or increase capacity to assign another student.
          </div>
        </c:when>
        <c:otherwise>
          <form class="filter-bar mt-md mb-0" action="${pageContext.request.contextPath}/rooms/assign" method="POST">
            <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}" />
            <input type="hidden" name="roomNumber" value="${room.roomNumber}" />
            <div class="field">
              <label for="studentNumber">Assign or Transfer a Student to This Room</label>
              <select id="studentNumber" name="studentNumber" required>
                <option value="">Select a student...</option>
                <c:forEach items="${allStudents}" var="st">
                  <c:if test="${st.roomNumber != room.roomNumber}">
                    <option value="<c:out value='${st.number}' />">
                      <c:out value="${st.number}" /> — <c:out value="${st.name}" />
                      <c:choose>
                        <c:when test="${st.roomNumber > 0}"> (currently Room #<c:out value="${st.roomNumber}" />)</c:when>
                        <c:otherwise> (unassigned)</c:otherwise>
                      </c:choose>
                    </option>
                  </c:if>
                </c:forEach>
              </select>
            </div>
            <button type="submit" class="btn">Assign</button>
          </form>
        </c:otherwise>
      </c:choose>
    </c:if>
  </div>
</main>
<%@ include file="/WEB-INF/fragments/footer.jsp" %>
</body>
</html>
