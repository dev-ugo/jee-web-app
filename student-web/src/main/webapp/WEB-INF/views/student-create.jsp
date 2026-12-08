<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html lang="fr">
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1">
<link rel="stylesheet" href="${pageContext.request.contextPath}/resources/style.css">
<title>Ajouter un élève · École</title>
</head>
<body class="density-${viewDensity}">
<%@ include file="/WEB-INF/menu.jsp" %>
<main class="page-content">
  <div class="panel panel-narrow">
    <p class="eyebrow">ÉLÈVES · CRÉATION</p>
    <h1>Ajouter un élève</h1>

    <c:if test="${not empty txterro}">
      <div class="alert alert-error"><c:out value="${txterro}" /></div>
    </c:if>

    <form action="${pageContext.request.contextPath}/students/new" method="POST">
      <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}" />

      <div class="form-grid">
        <div class="field">
          <label for="numelev">Numéro d'élève *</label>
          <input type="text" id="numelev" name="numelev" required maxlength="255"
                 placeholder="ex. E005" value="<c:out value='${formNum}' />" />
        </div>

        <div class="field">
          <label for="nomelev">Nom complet *</label>
          <input type="text" id="nomelev" name="nomelev" required maxlength="255"
                 placeholder="ex. Nadia Benali" value="<c:out value='${formName}' />" />
        </div>

        <div class="field">
          <label for="agelev">Âge *</label>
          <input type="number" id="agelev" name="agelev" required min="5" max="120"
                 placeholder="ex. 21" value="<c:out value='${formAge}' />" />
        </div>

        <div class="field">
          <label for="roomNo">Chambre (facultatif)</label>
          <select id="roomNo" name="roomNo">
            <option value="">Aucune chambre</option>
            <c:forEach items="${chambres}" var="ch">
              <option value="${ch.no}" ${formRoomNo == ch.no.toString() ? 'selected' : ''} ${ch.full ? 'disabled' : ''}>
                Chambre n° <c:out value="${ch.no}" /> — <c:out value="${ch.batiment}" />
                (<c:out value="${ch.occupantsCount}" />/<c:out value="${ch.capacite}" /> places${ch.full ? ' · Complète' : ''})
              </option>
            </c:forEach>
          </select>
        </div>
      </div>

      <div class="field">
        <label for="adresselev">Adresse postale</label>
        <input type="text" id="adresselev" name="adresselev" maxlength="1000"
               placeholder="ex. 15 Rue de la République, 75011 Paris" value="<c:out value='${formAddress}' />" />
      </div>

      <div class="page-actions">
        <button type="submit" class="btn">Enregistrer l'élève</button>
        <a class="btn btn-secondary" href="${pageContext.request.contextPath}/students">Annuler</a>
      </div>
    </form>
  </div>
</main>
<%@ include file="/WEB-INF/footer.jsp" %>
</body>
</html>
