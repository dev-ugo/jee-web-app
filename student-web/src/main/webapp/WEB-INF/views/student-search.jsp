<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html lang="fr">
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1">
<link rel="stylesheet" href="${pageContext.request.contextPath}/resources/style.css">
<title>Rechercher un élève · École</title>
</head>
<body class="density-${viewDensity}">
<%@ include file="/WEB-INF/menu.jsp" %>
<main class="page-content">
  <div class="panel panel-narrow">
    <p class="eyebrow">ÉLÈVES · RECHERCHE</p>
    <h1>Rechercher un élève</h1>
    <form action="${pageContext.request.contextPath}/students/search" method="POST">
      <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}" />
      <div class="field">
        <label for="numelev">Numéro, nom ou adresse de l'élève</label>
        <input type="search" id="numelev" name="numelev" placeholder="ex. E001, Alice ou Paris" />
      </div>
      <div class="field">
        <label for="room">Filtrer par chambre (optionnel)</label>
        <select id="room" name="room">
          <option value="">Toutes les chambres</option>
          <option value="none">Sans chambre</option>
          <c:forEach items="${chambres}" var="ch">
            <option value="${ch.no}">Chambre n° <c:out value="${ch.no}" /> — <c:out value="${ch.batiment}" /></option>
          </c:forEach>
        </select>
      </div>
      <div class="page-actions">
        <button type="submit" class="btn">Lancer la recherche</button>
        <a class="btn btn-secondary" href="${pageContext.request.contextPath}/students">Voir toute la liste</a>
      </div>
    </form>
  </div>
</main>
<%@ include file="/WEB-INF/footer.jsp" %>
</body>
</html>
