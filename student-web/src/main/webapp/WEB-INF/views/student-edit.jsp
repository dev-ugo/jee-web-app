<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html lang="fr">
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1">
<link rel="stylesheet" href="${pageContext.request.contextPath}/resources/style.css">
<title>Modifier un élève · École</title>
</head>
<body class="density-${viewDensity}">
<%@ include file="/WEB-INF/menu.jsp" %>
<main class="page-content">
  <div class="panel panel-narrow">
    <p class="eyebrow">ÉLÈVES · MODIFICATION &amp; CASCADE</p>
    <h1>Modifier l'élève <c:out value="${originalNumber}" /></h1>

    <div class="alert alert-info">
      <strong>Mode cascade actif :</strong> modifier le numéro d'élève propage automatiquement la mise à jour vers ses livres empruntés et toutes ses inscriptions aux UV (<code>ON UPDATE CASCADE</code>).
    </div>

    <c:if test="${not empty txterro}">
      <div class="alert alert-error"><c:out value="${txterro}" /></div>
    </c:if>

    <form action="${pageContext.request.contextPath}/students/update" method="POST">
      <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}" />
      <input type="hidden" name="originalNumber" value="<c:out value='${originalNumber}' />" />

      <div class="form-grid">
        <div class="field">
          <label for="numelev">Numéro d'élève (clé primaire) *</label>
          <input type="text" id="numelev" name="numelev" required maxlength="255"
                 value="<c:out value='${student.number}' />" />
          <span class="field-hint">Modifiable : répercuté en cascade sur les entités liées.</span>
        </div>

        <div class="field">
          <label for="nomelev">Nom complet *</label>
          <input type="text" id="nomelev" name="nomelev" required maxlength="255"
                 value="<c:out value='${student.name}' />" />
        </div>

        <div class="field">
          <label for="agelev">Âge *</label>
          <input type="number" id="agelev" name="agelev" required min="5" max="120"
                 value="<c:out value='${not empty formAge ? formAge : student.age}' />" />
        </div>

        <div class="field">
          <label for="roomNo">Chambre affectée</label>
          <c:set var="currentRoom" value="${not empty formRoomNo ? formRoomNo : (student.roomNumber > 0 ? student.roomNumber.toString() : '')}" />
          <select id="roomNo" name="roomNo">
            <option value="">Aucune chambre (libérer)</option>
            <c:forEach items="${chambres}" var="ch">
              <c:set var="isCurrent" value="${currentRoom == ch.no.toString()}" />
              <option value="${ch.no}" ${isCurrent ? 'selected' : ''} ${ch.full and not isCurrent ? 'disabled' : ''}>
                Chambre n° <c:out value="${ch.no}" /> — <c:out value="${ch.batiment}" />
                (<c:out value="${ch.occupantsCount}" />/<c:out value="${ch.capacite}" />${ch.full and not isCurrent ? ' · Complète' : ''})
              </option>
            </c:forEach>
          </select>
        </div>
      </div>

      <div class="field">
        <label for="adresselev">Adresse postale</label>
        <input type="text" id="adresselev" name="adresselev" maxlength="1000"
               value="<c:out value='${student.address}' />" />
      </div>

      <div class="page-actions">
        <button type="submit" class="btn">Enregistrer les modifications</button>
        <c:url var="backUrl" value="/students/detail"><c:param name="num" value="${originalNumber}" /></c:url>
        <a class="btn btn-secondary" href="${backUrl}">Annuler</a>
      </div>
    </form>
  </div>
</main>
<%@ include file="/WEB-INF/footer.jsp" %>
</body>
</html>
