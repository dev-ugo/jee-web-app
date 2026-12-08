<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html lang="fr">
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1">
<link rel="stylesheet" href="${pageContext.request.contextPath}/resources/style.css">
<title>${editMode ? 'Modifier une UV' : 'Ajouter une UV'} · École</title>
</head>
<body class="density-${viewDensity}">
<%@ include file="/WEB-INF/menu.jsp" %>
<main class="page-content">
  <div class="panel panel-narrow">
    <p class="eyebrow">UNITÉS DE VALEUR · ${editMode ? 'MODIFICATION & CASCADE' : 'CRÉATION'}</p>
    <h1>${editMode ? 'Modifier l\'UV ' : 'Ajouter une UV'}<c:if test="${editMode}"><c:out value="${originalCode}" /></c:if></h1>

    <c:if test="${editMode}">
      <div class="alert alert-info">
        <strong>Cascade active :</strong> modifier le code de l'UV répercute automatiquement la modification sur toutes les inscriptions liées (<code>ON UPDATE CASCADE</code>).
      </div>
    </c:if>

    <c:if test="${not empty errorMessage}">
      <div class="alert alert-error"><c:out value="${errorMessage}" /></div>
    </c:if>

    <form action="${pageContext.request.contextPath}${editMode ? '/uvs/edit' : '/uvs/new'}" method="POST">
      <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}" />
      <c:if test="${editMode}">
        <input type="hidden" name="originalCode" value="<c:out value='${originalCode}' />" />
      </c:if>

      <div class="form-grid">
        <div class="field">
          <label for="code">Code UV *</label>
          <input type="text" id="code" name="code" required maxlength="50"
                 placeholder="ex. JEE-202" value="<c:out value='${not empty formCode ? formCode : uv.code}' />" />
        </div>
        <div class="field">
          <label for="coord">Responsable / Coordinateur *</label>
          <input type="text" id="coord" name="coord" required maxlength="255"
                 placeholder="ex. Prof. M. Durand" value="<c:out value='${not empty formCoord ? formCoord : uv.coord}' />" />
        </div>
      </div>

      <div class="field">
        <label for="intitule">Intitulé complet *</label>
        <input type="text" id="intitule" name="intitule" required maxlength="255"
               placeholder="ex. Architecture Distribuée & Microservices" value="<c:out value='${not empty formIntitule ? formIntitule : uv.intitule}' />" />
      </div>

      <div class="form-grid">
        <div class="field">
          <label for="nbh">Volume horaire (h) *</label>
          <input type="number" id="nbh" name="nbh" required min="1" max="500"
                 value="<c:out value='${not empty formNbh ? formNbh : (not empty uv ? uv.nbh : 36)}' />" />
        </div>
        <div class="field">
          <label for="credits">Crédits ECTS *</label>
          <input type="number" id="credits" name="credits" required min="1" max="30"
                 value="<c:out value='${not empty formCredits ? formCredits : (not empty uv ? uv.credits : 4)}' />" />
        </div>
        <div class="field">
          <label for="capacite">Capacité maximale *</label>
          <input type="number" id="capacite" name="capacite" required min="1" max="500"
                 value="<c:out value='${not empty formCapacite ? formCapacite : (not empty uv ? uv.capacite : 30)}' />" />
        </div>
      </div>

      <div class="page-actions">
        <button type="submit" class="btn">${editMode ? 'Enregistrer' : 'Créer l\'UV'}</button>
        <a class="btn btn-secondary" href="${pageContext.request.contextPath}/uvs">Annuler</a>
      </div>
    </form>
  </div>
</main>
<%@ include file="/WEB-INF/footer.jsp" %>
</body>
</html>
