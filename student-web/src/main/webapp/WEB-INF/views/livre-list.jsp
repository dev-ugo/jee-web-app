<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html lang="fr">
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1">
<link rel="stylesheet" href="${pageContext.request.contextPath}/resources/style.css">
<title>Bibliothèque · Livres · École</title>
</head>
<body class="density-${viewDensity}">
<%@ include file="/WEB-INF/menu.jsp" %>
<main class="page-content">
  <%@ include file="/WEB-INF/flash.jsp" %>

  <div class="page-header">
    <div>
      <p class="eyebrow">BIBLIOTHÈQUE</p>
      <h1>Catalogue des livres (<c:out value="${fn:length(livres)}" />)</h1>
    </div>
    <c:if test="${sessionScope.currentUser.admin}">
      <div class="page-actions">
        <a class="btn" href="${pageContext.request.contextPath}/livres/new">+ Ajouter un livre</a>
      </div>
    </c:if>
  </div>

  <form class="filter-bar" action="${pageContext.request.contextPath}/livres" method="GET">
    <div class="field">
      <label for="q">Rechercher</label>
      <input type="search" id="q" name="q" placeholder="Cote, titre, auteur ou emprunteur..." value="<c:out value='${q}' />" />
    </div>
    <div class="field">
      <label for="status">Disponibilité</label>
      <select id="status" name="status">
        <option value="">Tous les statuts</option>
        <option value="available" ${status == 'available' ? 'selected' : ''}>Disponibles uniquement</option>
        <option value="borrowed" ${status == 'borrowed' ? 'selected' : ''}>Empruntés uniquement</option>
      </select>
    </div>
    <button type="submit" class="btn">Filtrer</button>
    <a class="btn btn-secondary" href="${pageContext.request.contextPath}/livres">Réinitialiser</a>
  </form>

  <div class="table-wrap">
    <table class="student-table">
      <thead>
        <tr>
          <th>Cote</th>
          <th>Titre</th>
          <th>Auteur</th>
          <th>Statut</th>
          <th>Emprunteur &amp; date</th>
          <th>Actions</th>
        </tr>
      </thead>
      <tbody>
        <c:forEach items="${livres}" var="book">
          <tr>
            <td><strong><c:out value="${book.cote}" /></strong></td>
            <td><c:out value="${book.titre}" /></td>
            <td><c:out value="${not empty book.auteur ? book.auteur : '—'}" /></td>
            <td>
              <c:choose>
                <c:when test="${book.disponible}">
                  <span class="badge badge-success">Disponible</span>
                </c:when>
                <c:otherwise>
                  <span class="badge badge-warn">Emprunté</span>
                </c:otherwise>
              </c:choose>
            </td>
            <td>
              <c:choose>
                <c:when test="${not book.disponible}">
                  <c:url var="stUrl" value="/students/detail"><c:param name="num" value="${book.studentNumber}" /></c:url>
                  <a href="${stUrl}"><c:out value="${not empty book.borrowerName ? book.borrowerName : book.studentNumber}" /></a>
                  <span class="muted"> (<c:out value="${book.datepret}" />)</span>
                </c:when>
                <c:otherwise><span class="muted">—</span></c:otherwise>
              </c:choose>
            </td>
            <td>
              <div class="table-actions">
                <c:url var="detailUrl" value="/livres/detail"><c:param name="cote" value="${book.cote}" /></c:url>
                <a class="btn btn-secondary btn-sm" href="${detailUrl}">Détail / Prêt</a>
                <c:if test="${not book.disponible}">
                  <form action="${pageContext.request.contextPath}/livres/return" method="POST">
                    <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}" />
                    <input type="hidden" name="cote" value="<c:out value='${book.cote}' />" />
                    <button type="submit" class="btn btn-sm">Retourner</button>
                  </form>
                </c:if>
                <c:if test="${sessionScope.currentUser.admin}">
                  <c:url var="editUrl" value="/livres/edit"><c:param name="cote" value="${book.cote}" /></c:url>
                  <a class="btn btn-secondary btn-sm" href="${editUrl}">Modifier</a>
                  <details class="confirm-box">
                    <summary class="btn btn-outline-danger btn-sm">Supprimer</summary>
                    <div class="confirm-popover">
                      <p>Supprimer le livre <strong><c:out value="${book.cote}" /></strong> ainsi que son historique d'emprunts en cascade ?</p>
                      <form action="${pageContext.request.contextPath}/livres/delete" method="POST">
                        <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}" />
                        <input type="hidden" name="cote" value="<c:out value='${book.cote}' />" />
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
