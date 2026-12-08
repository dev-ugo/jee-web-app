<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html lang="fr">
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1">
<link rel="stylesheet" href="${pageContext.request.contextPath}/resources/style.css">
<title>Inscriptions aux UV · École</title>
</head>
<body class="density-${viewDensity}">
<%@ include file="/WEB-INF/menu.jsp" %>
<main class="page-content">
  <%@ include file="/WEB-INF/flash.jsp" %>

  <div class="page-header">
    <div>
      <p class="eyebrow">INSCRIPTIONS PÉDAGOGIQUES</p>
      <h1>Inscrits aux UV (<c:out value="${fn:length(inscrits)}" />)</h1>
    </div>
    <c:if test="${sessionScope.currentUser.admin}">
      <div class="page-actions">
        <a class="btn" href="${pageContext.request.contextPath}/inscrits/new">+ Nouvelle inscription</a>
      </div>
    </c:if>
  </div>

  <form class="filter-bar" action="${pageContext.request.contextPath}/inscrits" method="GET">
    <div class="field">
      <label for="uv">Unité de Valeur</label>
      <select id="uv" name="uv">
        <option value="">Toutes les UV</option>
        <c:forEach items="${uvs}" var="u">
          <option value="<c:out value='${u.code}' />" ${selectedUv == u.code ? 'selected' : ''}>
            <c:out value="${u.code}" /> — <c:out value="${u.intitule}" />
          </option>
        </c:forEach>
      </select>
    </div>
    <div class="field">
      <label for="student">Élève</label>
      <select id="student" name="student">
        <option value="">Tous les élèves</option>
        <c:forEach items="${students}" var="s">
          <option value="<c:out value='${s.number}' />" ${selectedStudent == s.number ? 'selected' : ''}>
            <c:out value="${s.number}" /> — <c:out value="${s.name}" />
          </option>
        </c:forEach>
      </select>
    </div>
    <div class="field">
      <label for="statut">Statut</label>
      <select id="statut" name="statut">
        <option value="">Tous les statuts</option>
        <option value="INSCRIT" ${selectedStatut == 'INSCRIT' ? 'selected' : ''}>INSCRIT</option>
        <option value="VALIDE" ${selectedStatut == 'VALIDE' ? 'selected' : ''}>VALIDE</option>
        <option value="AJOURNE" ${selectedStatut == 'AJOURNE' ? 'selected' : ''}>AJOURNE</option>
        <option value="ANNULE" ${selectedStatut == 'ANNULE' ? 'selected' : ''}>ANNULE</option>
      </select>
    </div>
    <button type="submit" class="btn">Filtrer</button>
    <a class="btn btn-secondary" href="${pageContext.request.contextPath}/inscrits">Réinitialiser</a>
  </form>

  <c:choose>
    <c:when test="${empty inscrits}">
      <div class="panel"><p class="mb-0">Aucune inscription trouvée avec ces filtres.</p></div>
    </c:when>
    <c:otherwise>
      <div class="table-wrap">
        <table class="student-table">
          <thead>
            <tr>
              <th>UV</th>
              <th>Élève</th>
              <th>Date</th>
              <th>Note /20</th>
              <th>Statut</th>
              <c:if test="${sessionScope.currentUser.admin}"><th>Actions</th></c:if>
            </tr>
          </thead>
          <tbody>
            <c:forEach items="${inscrits}" var="ins">
              <tr>
                <td>
                  <c:url var="uvUrl" value="/uvs/detail"><c:param name="code" value="${ins.code}" /></c:url>
                  <a href="${uvUrl}"><strong><c:out value="${ins.code}" /></strong></a>
                  <div class="muted"><c:out value="${ins.uvIntitule}" /></div>
                </td>
                <td>
                  <c:url var="stUrl" value="/students/detail"><c:param name="num" value="${ins.studentNumber}" /></c:url>
                  <a href="${stUrl}"><c:out value="${ins.studentName}" /></a>
                  <span class="muted"> (<c:out value="${ins.studentNumber}" />)</span>
                </td>
                <td><c:out value="${ins.dateInscription}" /></td>
                <td><strong><c:out value="${not empty ins.note ? ins.note : '—'}" /></strong></td>
                <td>
                  <span class="badge ${ins.statut == 'VALIDE' ? 'badge-success' : (ins.statut == 'AJOURNE' ? 'badge-danger' : (ins.statut == 'ANNULE' ? 'badge-muted' : 'badge-info'))}">
                    <c:out value="${ins.statut}" />
                  </span>
                </td>
                <c:if test="${sessionScope.currentUser.admin}">
                  <td>
                    <div class="table-actions">
                      <c:url var="editUrl" value="/inscrits/edit">
                        <c:param name="code" value="${ins.code}" />
                        <c:param name="num" value="${ins.studentNumber}" />
                      </c:url>
                      <a class="btn btn-secondary btn-sm" href="${editUrl}">Modifier</a>
                      <details class="confirm-box">
                        <summary class="btn btn-outline-danger btn-sm">Annuler</summary>
                        <div class="confirm-popover">
                          <p>Supprimer l'inscription de <strong><c:out value="${ins.studentName}" /></strong> à <strong><c:out value="${ins.code}" /></strong> ?</p>
                          <form action="${pageContext.request.contextPath}/inscrits/delete" method="POST">
                            <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}" />
                            <input type="hidden" name="code" value="<c:out value='${ins.code}' />" />
                            <input type="hidden" name="studentNumber" value="<c:out value='${ins.studentNumber}' />" />
                            <button type="submit" class="btn btn-danger btn-sm">Confirmer</button>
                          </form>
                        </div>
                      </details>
                    </div>
                  </td>
                </c:if>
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
