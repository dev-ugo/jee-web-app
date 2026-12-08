<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html lang="fr">
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1">
<link rel="stylesheet" href="${pageContext.request.contextPath}/resources/style.css">
<title><c:out value="${livre.titre}" /> · Bibliothèque</title>
</head>
<body class="density-${viewDensity}">
<%@ include file="/WEB-INF/menu.jsp" %>
<main class="page-content">
  <%@ include file="/WEB-INF/flash.jsp" %>

  <div class="page-header">
    <div>
      <p class="eyebrow">BIBLIOTHÈQUE · <c:out value="${livre.cote}" /></p>
      <h1><c:out value="${livre.titre}" /></h1>
    </div>
    <div class="page-actions">
      <a class="btn btn-secondary" href="${pageContext.request.contextPath}/livres">← Catalogue</a>
      <c:if test="${sessionScope.currentUser.admin}">
        <c:url var="editUrl" value="/livres/edit"><c:param name="cote" value="${livre.cote}" /></c:url>
        <a class="btn" href="${editUrl}">Modifier (cascade)</a>
      </c:if>
    </div>
  </div>

  <div class="two-col">
    <div class="panel">
      <h2>Fiche du livre</h2>
      <dl class="detail-list">
        <div><dt>Cote</dt><dd><c:out value="${livre.cote}" /></dd></div>
        <div><dt>Auteur</dt><dd><c:out value="${not empty livre.auteur ? livre.auteur : 'Non renseigné'}" /></dd></div>
        <div>
          <dt>Disponibilité</dt>
          <dd>
            <span class="badge ${livre.disponible ? 'badge-success' : 'badge-warn'}">
              ${livre.disponible ? 'Disponible' : 'Emprunté'}
            </span>
          </dd>
        </div>
        <c:if test="${not livre.disponible}">
          <div>
            <dt>Emprunté par</dt>
            <dd>
              <c:url var="stUrl" value="/students/detail"><c:param name="num" value="${livre.studentNumber}" /></c:url>
              <a href="${stUrl}"><c:out value="${not empty livre.borrowerName ? livre.borrowerName : livre.studentNumber}" /></a>
            </dd>
          </div>
          <div><dt>Date d'emprunt</dt><dd><c:out value="${livre.datepret}" /></dd></div>
        </c:if>
      </dl>
    </div>

    <div class="panel">
      <h2>Emprunt / Retour</h2>
      <c:choose>
        <c:when test="${livre.disponible}">
          <p class="muted">Ce livre est disponible. Attribuez-le à un élève (verrouillage anti-double emprunt actif).</p>
          <form action="${pageContext.request.contextPath}/livres/borrow" method="POST">
            <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}" />
            <input type="hidden" name="cote" value="<c:out value='${livre.cote}' />" />
            <div class="field">
              <label for="studentNumber">Élève emprunteur *</label>
              <select id="studentNumber" name="studentNumber" required>
                <option value="">Sélectionner un élève...</option>
                <c:forEach items="${students}" var="st">
                  <option value="<c:out value='${st.number}' />">
                    <c:out value="${st.number}" /> — <c:out value="${st.name}" />
                  </option>
                </c:forEach>
              </select>
            </div>
            <div class="field">
              <label for="datepret">Date d'emprunt</label>
              <input type="date" id="datepret" name="datepret" value="<c:out value='${today}' />" />
            </div>
            <button type="submit" class="btn">Enregistrer l'emprunt</button>
          </form>
        </c:when>
        <c:otherwise>
          <div class="alert alert-warn">
            Ce livre est actuellement emprunté : il ne peut pas être prêté à un autre élève tant qu'il n'est pas restitué.
          </div>
          <form action="${pageContext.request.contextPath}/livres/return" method="POST">
            <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}" />
            <input type="hidden" name="cote" value="<c:out value='${livre.cote}' />" />
            <button type="submit" class="btn">Enregistrer le retour</button>
          </form>
        </c:otherwise>
      </c:choose>
    </div>
  </div>

  <div class="panel">
    <h2>Historique des emprunts (<c:out value="${fn:length(history)}" />)</h2>
    <c:choose>
      <c:when test="${empty history}">
        <p class="muted mb-0">Aucun mouvement d'emprunt enregistré pour ce livre.</p>
      </c:when>
      <c:otherwise>
        <div class="table-wrap mb-0">
          <table class="student-table">
            <thead><tr><th>Élève</th><th>Date d'emprunt</th><th>Date de retour</th><th>État</th></tr></thead>
            <tbody>
              <c:forEach items="${history}" var="h">
                <tr>
                  <td>
                    <c:choose>
                      <c:when test="${not empty h.studentNumber}">
                        <c:url var="stUrl" value="/students/detail"><c:param name="num" value="${h.studentNumber}" /></c:url>
                        <a href="${stUrl}"><c:out value="${not empty h.studentNameSnapshot ? h.studentNameSnapshot : h.studentNumber}" /></a>
                        (<c:out value="${h.studentNumber}" />)
                      </c:when>
                      <c:otherwise>
                        <c:out value="${h.studentNameSnapshot}" /> <span class="muted">(élève supprimé)</span>
                      </c:otherwise>
                    </c:choose>
                  </td>
                  <td><c:out value="${h.dateEmprunt}" /></td>
                  <td><c:out value="${not empty h.dateRetour ? h.dateRetour : '—'}" /></td>
                  <td>
                    <span class="badge ${h.enCours ? 'badge-warn' : 'badge-success'}">
                      ${h.enCours ? 'En cours' : 'Restitué'}
                    </span>
                  </td>
                </tr>
              </c:forEach>
            </tbody>
          </table>
        </div>
      </c:otherwise>
    </c:choose>
  </div>
</main>
<%@ include file="/WEB-INF/footer.jsp" %>
</body>
</html>
