<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html lang="fr">
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1">
<link rel="stylesheet" href="${pageContext.request.contextPath}/resources/style.css">
<title>${editMode ? 'Modifier une inscription' : 'Nouvelle inscription'} · École</title>
</head>
<body class="density-${viewDensity}">
<%@ include file="/WEB-INF/menu.jsp" %>
<main class="page-content">
  <div class="panel panel-narrow">
    <p class="eyebrow">INSCRIPTIONS · ${editMode ? 'MODIFICATION' : 'CRÉATION'}</p>
    <h1>${editMode ? 'Modifier l\'inscription' : 'Inscrire un élève à une UV'}</h1>

    <c:if test="${not empty errorMessage}">
      <div class="alert alert-error"><c:out value="${errorMessage}" /></div>
    </c:if>

    <form action="${pageContext.request.contextPath}${editMode ? '/inscrits/edit' : '/inscrits/new'}" method="POST">
      <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}" />

      <c:choose>
        <c:when test="${editMode}">
          <input type="hidden" name="code" value="<c:out value='${inscrit.code}' />" />
          <input type="hidden" name="studentNumber" value="<c:out value='${inscrit.studentNumber}' />" />
          <dl class="detail-list mb-0">
            <div><dt>UV</dt><dd><c:out value="${inscrit.code}" /> — <c:out value="${inscrit.uvIntitule}" /></dd></div>
            <div><dt>Élève</dt><dd><c:out value="${inscrit.studentName}" /> (<c:out value="${inscrit.studentNumber}" />)</dd></div>
          </dl>
        </c:when>
        <c:otherwise>
          <div class="form-grid">
            <div class="field">
              <label for="code">Unité de Valeur *</label>
              <select id="code" name="code" required>
                <option value="">Sélectionner une UV...</option>
                <c:forEach items="${uvs}" var="uv">
                  <option value="<c:out value='${uv.code}' />" ${formUv == uv.code ? 'selected' : ''} ${uv.full ? 'disabled' : ''}>
                    <c:out value="${uv.code}" /> — <c:out value="${uv.intitule}" /> (<c:out value="${uv.enrolledCount}" />/<c:out value="${uv.capacite}" />${uv.full ? ' · Complète' : ''})
                  </option>
                </c:forEach>
              </select>
            </div>
            <div class="field">
              <label for="studentNumber">Élève *</label>
              <select id="studentNumber" name="studentNumber" required>
                <option value="">Sélectionner un élève...</option>
                <c:forEach items="${students}" var="st">
                  <option value="<c:out value='${st.number}' />" ${formStudent == st.number ? 'selected' : ''}>
                    <c:out value="${st.number}" /> — <c:out value="${st.name}" />
                  </option>
                </c:forEach>
              </select>
            </div>
          </div>
        </c:otherwise>
      </c:choose>

      <div class="form-grid mt-md">
        <div class="field">
          <label for="note">Note sur 20 (facultatif)</label>
          <input type="number" id="note" name="note" step="0.25" min="0" max="20"
                 placeholder="ex. 14.50" value="<c:out value='${not empty formNote ? formNote : inscrit.note}' />" />
          <span class="field-hint">Laisser vide si non encore évalué.</span>
        </div>

        <div class="field">
          <label for="statut">Statut pédagogique</label>
          <c:set var="curStat" value="${not empty formStatut ? formStatut : inscrit.statut}" />
          <select id="statut" name="statut">
            <option value="">Automatique selon la note</option>
            <option value="INSCRIT" ${curStat == 'INSCRIT' ? 'selected' : ''}>INSCRIT</option>
            <option value="VALIDE" ${curStat == 'VALIDE' ? 'selected' : ''}>VALIDE</option>
            <option value="AJOURNE" ${curStat == 'AJOURNE' ? 'selected' : ''}>AJOURNE</option>
            <option value="ANNULE" ${curStat == 'ANNULE' ? 'selected' : ''}>ANNULE</option>
          </select>
        </div>
      </div>

      <div class="page-actions">
        <button type="submit" class="btn">${editMode ? 'Mettre à jour' : 'Enregistrer l\'inscription'}</button>
        <a class="btn btn-secondary" href="${pageContext.request.contextPath}/inscrits">Annuler</a>
      </div>
    </form>
  </div>
</main>
<%@ include file="/WEB-INF/footer.jsp" %>
</body>
</html>
