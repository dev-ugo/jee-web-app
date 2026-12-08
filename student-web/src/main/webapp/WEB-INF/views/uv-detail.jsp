<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html lang="fr">
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1">
<link rel="stylesheet" href="${pageContext.request.contextPath}/resources/style.css">
<title><c:out value="${uv.code}" /> · Unité de Valeur</title>
</head>
<body class="density-${viewDensity}">
<%@ include file="/WEB-INF/menu.jsp" %>
<main class="page-content">
  <%@ include file="/WEB-INF/flash.jsp" %>

  <div class="page-header">
    <div>
      <p class="eyebrow">UNITÉ DE VALEUR · <c:out value="${uv.code}" /></p>
      <h1><c:out value="${uv.intitule}" /></h1>
    </div>
    <div class="page-actions">
      <a class="btn btn-secondary" href="${pageContext.request.contextPath}/uvs">← Toutes les UV</a>
      <c:if test="${sessionScope.currentUser.admin}">
        <c:url var="editUrl" value="/uvs/edit"><c:param name="code" value="${uv.code}" /></c:url>
        <a class="btn" href="${editUrl}">Modifier (cascade)</a>
      </c:if>
    </div>
  </div>

  <div class="panel">
    <dl class="detail-list">
      <div><dt>Code</dt><dd><c:out value="${uv.code}" /></dd></div>
      <div><dt>Responsable</dt><dd><c:out value="${uv.coord}" /></dd></div>
      <div><dt>Volume horaire</dt><dd><c:out value="${uv.nbh}" /> heures</dd></div>
      <div><dt>Crédits ECTS</dt><dd><c:out value="${uv.credits}" /> ECTS</dd></div>
      <div>
        <dt>Remplissage</dt>
        <dd>
          <c:out value="${uv.enrolledCount}" /> / <c:out value="${uv.capacite}" />
          <span class="badge ${uv.full ? 'badge-danger' : 'badge-success'}">${uv.full ? 'Complète' : 'Places ouvertes'}</span>
        </dd>
      </div>
    </dl>
  </div>

  <div class="panel">
    <h2>Élèves inscrits à <c:out value="${uv.code}" /> (<c:out value="${fn:length(enrollments)}" />)</h2>
    <c:choose>
      <c:when test="${empty enrollments}">
        <p class="muted">Aucun élève inscrit à cette UV pour le moment.</p>
      </c:when>
      <c:otherwise>
        <div class="table-wrap">
          <table class="student-table">
            <thead>
              <tr><th>Numéro</th><th>Élève</th><th>Date d'inscription</th><th>Note /20</th><th>Statut</th><c:if test="${sessionScope.currentUser.admin}"><th>Actions</th></c:if></tr>
            </thead>
            <tbody>
              <c:forEach items="${enrollments}" var="ins">
                <tr>
                  <td><strong><c:out value="${ins.studentNumber}" /></strong></td>
                  <td>
                    <c:url var="stUrl" value="/students/detail"><c:param name="num" value="${ins.studentNumber}" /></c:url>
                    <a href="${stUrl}"><c:out value="${ins.studentName}" /></a>
                  </td>
                  <td><c:out value="${ins.dateInscription}" /></td>
                  <td><c:out value="${not empty ins.note ? ins.note : '—'}" /></td>
                  <td>
                    <span class="badge ${ins.statut == 'VALIDE' ? 'badge-success' : (ins.statut == 'AJOURNE' ? 'badge-danger' : (ins.statut == 'ANNULE' ? 'badge-muted' : 'badge-info'))}">
                      <c:out value="${ins.statut}" />
                    </span>
                  </td>
                  <c:if test="${sessionScope.currentUser.admin}">
                    <td>
                      <div class="table-actions">
                        <c:url var="editInsUrl" value="/inscrits/edit">
                          <c:param name="code" value="${ins.code}" />
                          <c:param name="num" value="${ins.studentNumber}" />
                        </c:url>
                        <a class="btn btn-secondary btn-sm" href="${editInsUrl}">Modifier</a>
                        <form action="${pageContext.request.contextPath}/inscrits/delete" method="POST">
                          <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}" />
                          <input type="hidden" name="code" value="<c:out value='${ins.code}' />" />
                          <input type="hidden" name="studentNumber" value="<c:out value='${ins.studentNumber}' />" />
                          <input type="hidden" name="from" value="uv" />
                          <button type="submit" class="btn btn-outline-danger btn-sm">Désinscrire</button>
                        </form>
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

    <c:if test="${sessionScope.currentUser.admin and not uv.full}">
      <form class="filter-bar mt-md mb-0" action="${pageContext.request.contextPath}/inscrits/new" method="POST">
        <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}" />
        <input type="hidden" name="code" value="<c:out value='${uv.code}' />" />
        <input type="hidden" name="from" value="uv" />
        <div class="field">
          <label for="enrollStudent">Inscrire un élève à cette UV</label>
          <select id="enrollStudent" name="studentNumber" required>
            <option value="">Sélectionner un élève...</option>
            <c:forEach items="${allStudents}" var="st">
              <option value="<c:out value='${st.number}' />">
                <c:out value="${st.number}" /> — <c:out value="${st.name}" />
              </option>
            </c:forEach>
          </select>
        </div>
        <div class="field">
          <label for="enrollNote">Note /20 (optionnel)</label>
          <input type="number" id="enrollNote" name="note" step="0.25" min="0" max="20" placeholder="ex. 15.0" />
        </div>
        <button type="submit" class="btn">Inscrire</button>
      </form>
    </c:if>
  </div>
</main>
<%@ include file="/WEB-INF/footer.jsp" %>
</body>
</html>
