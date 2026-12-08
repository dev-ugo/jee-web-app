<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html lang="fr">
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1">
<link rel="stylesheet" href="${pageContext.request.contextPath}/resources/style.css">
<title>${editMode ? 'Modifier une chambre' : 'Ajouter une chambre'} · École</title>
</head>
<body class="density-${viewDensity}">
<%@ include file="/WEB-INF/menu.jsp" %>
<main class="page-content">
  <div class="panel panel-narrow">
    <p class="eyebrow">CHAMBRES · ${editMode ? 'MODIFICATION & CASCADE' : 'CRÉATION'}</p>
    <h1>${editMode ? 'Modifier la chambre n° ' : 'Ajouter une chambre'}<c:if test="${editMode}"><c:out value="${originalNo}" /></c:if></h1>

    <c:if test="${editMode}">
      <div class="alert alert-info">
        <strong>Cascade active :</strong> changer le numéro de chambre met automatiquement à jour tous les élèves affectés à cette chambre (<code>ON UPDATE CASCADE</code>).
      </div>
    </c:if>

    <c:if test="${not empty errorMessage}">
      <div class="alert alert-error"><c:out value="${errorMessage}" /></div>
    </c:if>

    <form action="${pageContext.request.contextPath}${editMode ? '/chambres/edit' : '/chambres/new'}" method="POST">
      <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}" />
      <c:if test="${editMode}">
        <input type="hidden" name="originalNo" value="<c:out value='${originalNo}' />" />
      </c:if>

      <div class="form-grid">
        <div class="field">
          <label for="no">Numéro de chambre *</label>
          <input type="number" id="no" name="no" required min="1"
                 placeholder="ex. 203" value="<c:out value='${not empty formNo ? formNo : chambre.no}' />" />
        </div>
        <div class="field">
          <label for="batiment">Bâtiment</label>
          <input type="text" id="batiment" name="batiment" maxlength="100"
                 placeholder="ex. Bâtiment B" value="<c:out value='${not empty formBatiment ? formBatiment : chambre.batiment}' />" />
        </div>
        <div class="field">
          <label for="prix">Loyer mensuel (€) *</label>
          <input type="number" id="prix" name="prix" required min="0" step="0.01"
                 placeholder="ex. 420.00" value="<c:out value='${not empty formPrix ? formPrix : chambre.prix}' />" />
        </div>
        <div class="field">
          <label for="capacite">Capacité maximale (places) *</label>
          <input type="number" id="capacite" name="capacite" required min="1" max="20"
                 value="<c:out value='${not empty formCapacite ? formCapacite : (not empty chambre ? chambre.capacite : 2)}' />" />
        </div>
      </div>

      <div class="page-actions">
        <button type="submit" class="btn">${editMode ? 'Enregistrer' : 'Créer la chambre'}</button>
        <a class="btn btn-secondary" href="${pageContext.request.contextPath}/chambres">Annuler</a>
      </div>
    </form>
  </div>
</main>
<%@ include file="/WEB-INF/footer.jsp" %>
</body>
</html>
