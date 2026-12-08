<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html lang="fr">
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1">
<link rel="stylesheet" href="${pageContext.request.contextPath}/resources/style.css">
<title>${editMode ? 'Modifier un livre' : 'Ajouter un livre'} · École</title>
</head>
<body class="density-${viewDensity}">
<%@ include file="/WEB-INF/menu.jsp" %>
<main class="page-content">
  <div class="panel panel-narrow">
    <p class="eyebrow">BIBLIOTHÈQUE · ${editMode ? 'MODIFICATION & CASCADE' : 'CRÉATION'}</p>
    <h1>${editMode ? 'Modifier le livre ' : 'Ajouter un livre'}<c:if test="${editMode}"><c:out value="${originalCote}" /></c:if></h1>

    <c:if test="${editMode}">
      <div class="alert alert-info">
        <strong>Cascade active :</strong> modifier la cote du livre met automatiquement à jour tout son historique d'emprunts (<code>ON UPDATE CASCADE</code>).
      </div>
    </c:if>

    <c:if test="${not empty errorMessage}">
      <div class="alert alert-error"><c:out value="${errorMessage}" /></div>
    </c:if>

    <form action="${pageContext.request.contextPath}${editMode ? '/livres/edit' : '/livres/new'}" method="POST">
      <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}" />
      <c:if test="${editMode}">
        <input type="hidden" name="originalCote" value="<c:out value='${originalCote}' />" />
      </c:if>

      <div class="field">
        <label for="cote">Cote unique *</label>
        <input type="text" id="cote" name="cote" required maxlength="100"
               placeholder="ex. INF-003" value="<c:out value='${not empty formCote ? formCote : livre.cote}' />" />
      </div>

      <div class="field">
        <label for="titre">Titre *</label>
        <input type="text" id="titre" name="titre" required maxlength="255"
               placeholder="ex. Conception Orientée Objet en Java" value="<c:out value='${not empty formTitre ? formTitre : livre.titre}' />" />
      </div>

      <div class="field">
        <label for="auteur">Auteur</label>
        <input type="text" id="auteur" name="auteur" maxlength="255"
               placeholder="ex. Joshua Bloch" value="<c:out value='${not empty formAuteur ? formAuteur : livre.auteur}' />" />
      </div>

      <div class="page-actions">
        <button type="submit" class="btn">${editMode ? 'Enregistrer' : 'Ajouter au catalogue'}</button>
        <a class="btn btn-secondary" href="${pageContext.request.contextPath}/livres">Annuler</a>
      </div>
    </form>
  </div>
</main>
<%@ include file="/WEB-INF/footer.jsp" %>
</body>
</html>
