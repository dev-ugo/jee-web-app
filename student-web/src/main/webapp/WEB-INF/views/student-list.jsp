<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html lang="fr">
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1">
<link rel="stylesheet" href="${pageContext.request.contextPath}/resources/style.css">
<title>Élèves · École</title>
</head>
<body class="density-${viewDensity}">
<%@ include file="/WEB-INF/menu.jsp" %>
<main class="page-content">
  <%@ include file="/WEB-INF/flash.jsp" %>

  <div class="page-header">
    <div>
      <p class="eyebrow">SCOLARITÉ</p>
      <h1>Liste des élèves (<c:out value="${fn:length(allelevs)}" />)</h1>
    </div>
    <div class="page-actions">
      <a class="btn btn-secondary" href="${pageContext.request.contextPath}/students/search">Recherche avancée</a>
      <c:if test="${sessionScope.currentUser.admin}">
        <a class="btn" href="${pageContext.request.contextPath}/students/new">+ Ajouter un élève</a>
      </c:if>
    </div>
  </div>

  <form class="filter-bar" action="${pageContext.request.contextPath}/students" method="GET">
    <div class="field">
      <label for="q">Rechercher</label>
      <input type="search" id="q" name="q" placeholder="Numéro, nom ou adresse..." value="<c:out value='${q}' />" />
    </div>
    <div class="field">
      <label for="room">Chambre</label>
      <select id="room" name="room">
        <option value="">Toutes les chambres</option>
        <option value="none" ${selectedRoom == 'none' ? 'selected' : ''}>Sans chambre</option>
        <c:forEach items="${chambres}" var="ch">
          <option value="${ch.no}" ${selectedRoom == ch.no.toString() ? 'selected' : ''}>
            Chambre n° <c:out value="${ch.no}" /> (<c:out value="${ch.occupantsCount}" />/<c:out value="${ch.capacite}" />)
          </option>
        </c:forEach>
      </select>
    </div>
    <div class="field">
      <label for="sort">Trier par</label>
      <select id="sort" name="sort">
        <option value="num" ${sortBy == 'num' ? 'selected' : ''}>Numéro</option>
        <option value="nom" ${sortBy == 'nom' ? 'selected' : ''}>Nom</option>
        <option value="age" ${sortBy == 'age' ? 'selected' : ''}>Âge</option>
        <option value="no" ${sortBy == 'no' ? 'selected' : ''}>Chambre</option>
      </select>
    </div>
    <div class="field">
      <label for="dir">Ordre</label>
      <select id="dir" name="dir">
        <option value="asc" ${sortDir != 'desc' ? 'selected' : ''}>Croissant</option>
        <option value="desc" ${sortDir == 'desc' ? 'selected' : ''}>Décroissant</option>
      </select>
    </div>
    <button type="submit" class="btn">Filtrer</button>
    <a class="btn btn-secondary" href="${pageContext.request.contextPath}/students">Réinitialiser</a>
  </form>

  <c:choose>
    <c:when test="${empty allelevs}">
      <div class="panel">
        <p class="mb-0">Aucun élève ne correspond aux critères sélectionnés.</p>
      </div>
    </c:when>
    <c:otherwise>
      <div class="table-wrap">
        <table class="student-table">
          <thead>
            <tr>
              <th>Numéro</th>
              <th>Nom</th>
              <th>Âge</th>
              <th>Chambre</th>
              <th>Adresse</th>
              <th>Actions</th>
            </tr>
          </thead>
          <tbody>
            <c:forEach items="${allelevs}" var="ele">
              <tr>
                <td><strong><c:out value="${ele.number}" /></strong></td>
                <td><c:out value="${ele.name}" /></td>
                <td><c:out value="${ele.age}" /> ans</td>
                <td>
                  <c:choose>
                    <c:when test="${ele.roomNumber > 0}">
                      <a class="badge badge-success" href="${pageContext.request.contextPath}/chambres/detail?no=${ele.roomNumber}">
                        Chambre <c:out value="${ele.roomNumber}" />
                      </a>
                    </c:when>
                    <c:otherwise>
                      <span class="badge badge-muted">Non logé</span>
                    </c:otherwise>
                  </c:choose>
                </td>
                <td><c:out value="${ele.address}" /></td>
                <td>
                  <div class="table-actions">
                    <c:url var="detailUrl" value="/students/detail"><c:param name="num" value="${ele.number}" /></c:url>
                    <a class="btn btn-secondary btn-sm" href="${detailUrl}">Fiche</a>
                    <c:if test="${sessionScope.currentUser.admin}">
                      <c:url var="editUrl" value="/students/edit"><c:param name="num" value="${ele.number}" /></c:url>
                      <a class="btn btn-secondary btn-sm" href="${editUrl}">Modifier</a>
                      <details class="confirm-box">
                        <summary class="btn btn-outline-danger btn-sm">Supprimer</summary>
                        <div class="confirm-popover">
                          <p>Supprimer <strong><c:out value="${ele.name}" /></strong> ? En cascade : sa chambre sera libérée, ses livres restitués et ses inscriptions UV supprimées.</p>
                          <form action="${pageContext.request.contextPath}/students/delete" method="POST">
                            <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}" />
                            <input type="hidden" name="num" value="<c:out value='${ele.number}' />" />
                            <button type="submit" class="btn btn-danger btn-sm">Confirmer la suppression</button>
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
    </c:otherwise>
  </c:choose>
</main>
<%@ include file="/WEB-INF/footer.jsp" %>
</body>
</html>
