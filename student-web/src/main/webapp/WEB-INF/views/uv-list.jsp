<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html lang="fr">
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1">
<link rel="stylesheet" href="${pageContext.request.contextPath}/resources/style.css">
<title>Unités de Valeur (UV) · École</title>
</head>
<body class="density-${viewDensity}">
<%@ include file="/WEB-INF/menu.jsp" %>
<main class="page-content">
  <%@ include file="/WEB-INF/flash.jsp" %>

  <div class="page-header">
    <div>
      <p class="eyebrow">PÉDAGOGIE</p>
      <h1>Unités de Valeur (<c:out value="${fn:length(uvs)}" />)</h1>
    </div>
    <c:if test="${sessionScope.currentUser.admin}">
      <div class="page-actions">
        <a class="btn" href="${pageContext.request.contextPath}/uvs/new">+ Ajouter une UV</a>
      </div>
    </c:if>
  </div>

  <div class="table-wrap">
    <table class="student-table">
      <thead>
        <tr>
          <th>Code</th>
          <th>Intitulé</th>
          <th>Heures</th>
          <th>Crédits</th>
          <th>Responsable</th>
          <th>Inscrits / Capacité</th>
          <th>Actions</th>
        </tr>
      </thead>
      <tbody>
        <c:forEach items="${uvs}" var="uv">
          <tr>
            <td><strong><c:out value="${uv.code}" /></strong></td>
            <td><c:out value="${uv.intitule}" /></td>
            <td><c:out value="${uv.nbh}" /> h</td>
            <td><span class="badge badge-info"><c:out value="${uv.credits}" /> ECTS</span></td>
            <td><c:out value="${uv.coord}" /></td>
            <td>
              <c:out value="${uv.enrolledCount}" /> / <c:out value="${uv.capacite}" />
              <progress class="progress-bar ${uv.full ? 'full' : ''}" max="${uv.capacite}" value="${uv.enrolledCount}"></progress>
            </td>
            <td>
              <div class="table-actions">
                <c:url var="detailUrl" value="/uvs/detail"><c:param name="code" value="${uv.code}" /></c:url>
                <a class="btn btn-secondary btn-sm" href="${detailUrl}">Inscrits</a>
                <c:if test="${sessionScope.currentUser.admin}">
                  <c:url var="editUrl" value="/uvs/edit"><c:param name="code" value="${uv.code}" /></c:url>
                  <a class="btn btn-secondary btn-sm" href="${editUrl}">Modifier</a>
                  <details class="confirm-box">
                    <summary class="btn btn-outline-danger btn-sm">Supprimer</summary>
                    <div class="confirm-popover">
                      <p>Supprimer l'UV <strong><c:out value="${uv.code}" /></strong> ? Toutes ses inscriptions (<c:out value="${uv.enrolledCount}" />) seront supprimées en cascade.</p>
                      <form action="${pageContext.request.contextPath}/uvs/delete" method="POST">
                        <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}" />
                        <input type="hidden" name="code" value="<c:out value='${uv.code}' />" />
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
