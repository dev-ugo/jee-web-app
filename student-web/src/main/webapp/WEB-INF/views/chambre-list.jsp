<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html lang="fr">
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1">
<link rel="stylesheet" href="${pageContext.request.contextPath}/resources/style.css">
<title>Chambres · École</title>
</head>
<body class="density-${viewDensity}">
<%@ include file="/WEB-INF/menu.jsp" %>
<main class="page-content">
  <%@ include file="/WEB-INF/flash.jsp" %>

  <div class="page-header">
    <div>
      <p class="eyebrow">RÉSIDENCE UNIVERSITAIRE</p>
      <h1>Chambres (<c:out value="${fn:length(chambres)}" />)</h1>
    </div>
    <c:if test="${sessionScope.currentUser.admin}">
      <div class="page-actions">
        <a class="btn" href="${pageContext.request.contextPath}/chambres/new">+ Ajouter une chambre</a>
      </div>
    </c:if>
  </div>

  <div class="table-wrap">
    <table class="student-table">
      <thead>
        <tr>
          <th>Numéro</th>
          <th>Bâtiment</th>
          <th>Loyer / mois</th>
          <th>Occupation</th>
          <th>Statut</th>
          <th>Actions</th>
        </tr>
      </thead>
      <tbody>
        <c:forEach items="${chambres}" var="ch">
          <tr>
            <td><strong>Chambre n° <c:out value="${ch.no}" /></strong></td>
            <td><c:out value="${not empty ch.batiment ? ch.batiment : '—'}" /></td>
            <td><c:out value="${ch.prix}" /> €</td>
            <td>
              <c:out value="${ch.occupantsCount}" /> / <c:out value="${ch.capacite}" /> place(s)
              <progress class="progress-bar ${ch.full ? 'full' : ''}" max="${ch.capacite}" value="${ch.occupantsCount}"></progress>
            </td>
            <td>
              <c:choose>
                <c:when test="${ch.full}"><span class="badge badge-danger">Complète</span></c:when>
                <c:when test="${ch.occupantsCount == 0}"><span class="badge badge-success">Libre</span></c:when>
                <c:otherwise><span class="badge badge-info"><c:out value="${ch.availablePlaces}" /> place(s) libre(s)</span></c:otherwise>
              </c:choose>
            </td>
            <td>
              <div class="table-actions">
                <a class="btn btn-secondary btn-sm" href="${pageContext.request.contextPath}/chambres/detail?no=${ch.no}">Détail</a>
                <c:if test="${sessionScope.currentUser.admin}">
                  <a class="btn btn-secondary btn-sm" href="${pageContext.request.contextPath}/chambres/edit?no=${ch.no}">Modifier</a>
                  <details class="confirm-box">
                    <summary class="btn btn-outline-danger btn-sm">Supprimer</summary>
                    <div class="confirm-popover">
                      <p>Supprimer la chambre n° <strong><c:out value="${ch.no}" /></strong> ? Les <c:out value="${ch.occupantsCount}" /> occupant(s) seront libérés en cascade (<code>SET NULL</code>).</p>
                      <form action="${pageContext.request.contextPath}/chambres/delete" method="POST">
                        <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}" />
                        <input type="hidden" name="no" value="${ch.no}" />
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
