<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html lang="en">
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1">
<link rel="stylesheet" href="${pageContext.request.contextPath}/assets/style.css">
<title>Accounts &amp; Roles · Administration</title>
</head>
<body class="density-${viewDensity}">
<%@ include file="/WEB-INF/fragments/header.jsp" %>
<main class="page-content">
  <%@ include file="/WEB-INF/fragments/flash.jsp" %>

  <div class="page-header">
    <div>
      <p class="eyebrow">ADMINISTRATION · SECURITY &amp; ROLES</p>
      <h1>User Accounts &amp; Permissions</h1>
    </div>
    <div class="page-actions">
      <a class="btn btn-secondary" href="${pageContext.request.contextPath}/admin">← Dashboard</a>
    </div>
  </div>

  <div class="panel">
    <h2>Create Account</h2>
    <form class="filter-bar mb-0" action="${pageContext.request.contextPath}/admin/users/new" method="POST">
      <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}" />
      <div class="field">
        <label for="username">Username *</label>
        <input type="text" id="username" name="username" required minlength="3" maxlength="50" placeholder="e.g. sophie.admin" />
      </div>
      <div class="field">
        <label for="fullName">Full Name *</label>
        <input type="text" id="fullName" name="fullName" required maxlength="255" placeholder="e.g. Sophie Mercier" />
      </div>
      <div class="field">
        <label for="password">Password *</label>
        <input type="password" id="password" name="password" required minlength="6" placeholder="Min. 6 chars" />
      </div>
      <div class="field">
        <label for="role">Role *</label>
        <select id="role" name="role">
          <option value="USER">Standard User</option>
          <option value="ADMIN">Administrator</option>
        </select>
      </div>
      <button type="submit" class="btn">Create</button>
    </form>
  </div>

  <div class="table-wrap">
    <table class="data-table">
      <thead>
        <tr>
          <th>Username</th>
          <th>Full Name</th>
          <th>Role</th>
          <th>Status</th>
          <th>Actions</th>
        </tr>
      </thead>
      <tbody>
        <c:forEach items="${users}" var="u">
          <tr>
            <td><strong><c:out value="${u.username}" /></strong></td>
            <td><c:out value="${u.fullName}" /></td>
            <td>
              <span class="badge ${u.admin ? 'badge-success' : 'badge-info'}">
                <c:out value="${u.role.label}" />
              </span>
            </td>
            <td>
              <span class="badge ${u.active ? 'badge-success' : 'badge-danger'}">
                ${u.active ? 'Active' : 'Disabled'}
              </span>
            </td>
            <td>
              <div class="table-actions">
                <form class="inline-form" action="${pageContext.request.contextPath}/admin/users/role" method="POST">
                  <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}" />
                  <input type="hidden" name="userId" value="${u.id}" />
                  <input type="hidden" name="role" value="${u.admin ? 'USER' : 'ADMIN'}" />
                  <button type="submit" class="btn btn-secondary btn-sm">
                    ${u.admin ? 'Set as User' : 'Promote to Admin'}
                  </button>
                </form>
                <form class="inline-form" action="${pageContext.request.contextPath}/admin/users/toggle" method="POST">
                  <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}" />
                  <input type="hidden" name="userId" value="${u.id}" />
                  <input type="hidden" name="active" value="${u.active ? 'false' : 'true'}" />
                  <button type="submit" class="btn btn-secondary btn-sm">
                    ${u.active ? 'Disable' : 'Enable'}
                  </button>
                </form>
                <c:if test="${u.id != sessionScope.currentUser.id}">
                  <details class="confirm-box">
                    <summary class="btn btn-outline-danger btn-sm">Delete</summary>
                    <div class="confirm-popover">
                      <p>Delete account <strong><c:out value="${u.username}" /></strong>?</p>
                      <form action="${pageContext.request.contextPath}/admin/users/delete" method="POST">
                        <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}" />
                        <input type="hidden" name="userId" value="${u.id}" />
                        <button type="submit" class="btn btn-danger btn-sm">Confirm</button>
                      </form>
                    </div>
                  </details>
                </c:if>
              </div>
            </td>
          </tr>
        </c:forEach>
      </tbody>
    </table>
  </div>
</main>
<%@ include file="/WEB-INF/fragments/footer.jsp" %>
</body>
</html>
