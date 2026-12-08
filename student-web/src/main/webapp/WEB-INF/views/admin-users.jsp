<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html lang="fr">
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1">
<link rel="stylesheet" href="${pageContext.request.contextPath}/resources/style.css">
<title>Gestion des comptes &amp; droits · Administration</title>
</head>
<body class="density-${viewDensity}">
<%@ include file="/WEB-INF/menu.jsp" %>
<main class="page-content">
  <%@ include file="/WEB-INF/flash.jsp" %>

  <div class="page-header">
    <div>
      <p class="eyebrow">ADMINISTRATION · SÉCURITÉ &amp; RÔLES</p>
      <h1>Comptes utilisateurs et gestion des droits</h1>
    </div>
    <div class="page-actions">
      <a class="btn btn-secondary" href="${pageContext.request.contextPath}/admin">← Tableau de bord</a>
    </div>
  </div>

  <div class="panel">
    <h2>Créer un nouveau compte</h2>
    <form class="filter-bar mb-0" action="${pageContext.request.contextPath}/admin/users/new" method="POST">
      <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}" />
      <div class="field">
        <label for="username">Identifiant *</label>
        <input type="text" id="username" name="username" required minlength="3" maxlength="50" placeholder="ex. sophie.admin" />
      </div>
      <div class="field">
        <label for="fullName">Nom complet *</label>
        <input type="text" id="fullName" name="fullName" required maxlength="255" placeholder="ex. Sophie Mercier" />
      </div>
      <div class="field">
        <label for="password">Mot de passe *</label>
        <input type="password" id="password" name="password" required minlength="6" placeholder="6 car. min." />
      </div>
      <div class="field">
        <label for="role">Rôle *</label>
        <select id="role" name="role">
          <option value="USER">Utilisateur standard</option>
          <option value="ADMIN">Administrateur</option>
        </select>
      </div>
      <button type="submit" class="btn">Créer</button>
    </form>
  </div>

  <div class="table-wrap">
    <table class="student-table">
      <thead>
        <tr>
          <th>Identifiant</th>
          <th>Nom complet</th>
          <th>Rôle</th>
          <th>État</th>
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
                ${u.active ? 'Actif' : 'Désactivé'}
              </span>
            </td>
            <td>
              <div class="table-actions">
                <form class="inline-form" action="${pageContext.request.contextPath}/admin/users/role" method="POST">
                  <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}" />
                  <input type="hidden" name="userId" value="${u.id}" />
                  <input type="hidden" name="role" value="${u.admin ? 'USER' : 'ADMIN'}" />
                  <button type="submit" class="btn btn-secondary btn-sm">
                    ${u.admin ? 'Passer Utilisateur' : 'Promouvoir Admin'}
                  </button>
                </form>
                <form class="inline-form" action="${pageContext.request.contextPath}/admin/users/toggle" method="POST">
                  <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}" />
                  <input type="hidden" name="userId" value="${u.id}" />
                  <input type="hidden" name="active" value="${u.active ? 'false' : 'true'}" />
                  <button type="submit" class="btn btn-secondary btn-sm">
                    ${u.active ? 'Désactiver' : 'Activer'}
                  </button>
                </form>
                <c:if test="${u.id != sessionScope.currentUser.id}">
                  <details class="confirm-box">
                    <summary class="btn btn-outline-danger btn-sm">Supprimer</summary>
                    <div class="confirm-popover">
                      <p>Supprimer le compte <strong><c:out value="${u.username}" /></strong> ?</p>
                      <form action="${pageContext.request.contextPath}/admin/users/delete" method="POST">
                        <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}" />
                        <input type="hidden" name="userId" value="${u.id}" />
                        <button type="submit" class="btn btn-danger btn-sm">Confirmer</button>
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
<%@ include file="/WEB-INF/footer.jsp" %>
</body>
</html>
