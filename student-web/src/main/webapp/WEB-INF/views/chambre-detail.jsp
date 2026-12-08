<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html lang="fr">
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1">
<link rel="stylesheet" href="${pageContext.request.contextPath}/resources/style.css">
<title>Chambre n° <c:out value="${chambre.no}" /> · École</title>
</head>
<body class="density-${viewDensity}">
<%@ include file="/WEB-INF/menu.jsp" %>
<main class="page-content">
  <%@ include file="/WEB-INF/flash.jsp" %>

  <div class="page-header">
    <div>
      <p class="eyebrow">RÉSIDENCE · DÉTAIL CHAMBRE</p>
      <h1>Chambre n° <c:out value="${chambre.no}" /></h1>
    </div>
    <div class="page-actions">
      <a class="btn btn-secondary" href="${pageContext.request.contextPath}/chambres">← Toutes les chambres</a>
      <c:if test="${sessionScope.currentUser.admin}">
        <a class="btn" href="${pageContext.request.contextPath}/chambres/edit?no=${chambre.no}">Modifier (cascade)</a>
      </c:if>
    </div>
  </div>

  <div class="panel">
    <dl class="detail-list">
      <div><dt>Numéro</dt><dd><c:out value="${chambre.no}" /></dd></div>
      <div><dt>Bâtiment</dt><dd><c:out value="${not empty chambre.batiment ? chambre.batiment : 'Non renseigné'}" /></dd></div>
      <div><dt>Loyer mensuel</dt><dd><c:out value="${chambre.prix}" /> €</dd></div>
      <div>
        <dt>Occupation</dt>
        <dd>
          <c:out value="${chambre.occupantsCount}" /> / <c:out value="${chambre.capacite}" />
          <span class="badge ${chambre.full ? 'badge-danger' : 'badge-success'}">
            ${chambre.full ? 'Complète' : 'Disponible'}
          </span>
        </dd>
      </div>
    </dl>
  </div>

  <div class="panel">
    <h2>Occupants actuels (<c:out value="${fn:length(occupants)}" />)</h2>
    <c:choose>
      <c:when test="${empty occupants}">
        <p class="muted">Aucun élève n'occupe actuellement cette chambre.</p>
      </c:when>
      <c:otherwise>
        <div class="table-wrap">
          <table class="student-table">
            <thead><tr><th>Numéro</th><th>Nom</th><th>Âge</th><th>Actions</th></tr></thead>
            <tbody>
              <c:forEach items="${occupants}" var="occ">
                <tr>
                  <td><strong><c:out value="${occ.number}" /></strong></td>
                  <td><c:out value="${occ.name}" /></td>
                  <td><c:out value="${occ.age}" /> ans</td>
                  <td>
                    <div class="table-actions">
                      <c:url var="stUrl" value="/students/detail"><c:param name="num" value="${occ.number}" /></c:url>
                      <a class="btn btn-secondary btn-sm" href="${stUrl}">Fiche élève</a>
                      <c:if test="${sessionScope.currentUser.admin}">
                        <form action="${pageContext.request.contextPath}/chambres/release" method="POST">
                          <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}" />
                          <input type="hidden" name="studentNumber" value="<c:out value='${occ.number}' />" />
                          <input type="hidden" name="roomNo" value="${chambre.no}" />
                          <button type="submit" class="btn btn-outline-danger btn-sm">Libérer</button>
                        </form>
                      </c:if>
                    </div>
                  </td>
                </tr>
              </c:forEach>
            </tbody>
          </table>
        </div>
      </c:otherwise>
    </c:choose>

    <c:if test="${sessionScope.currentUser.admin}">
      <c:choose>
        <c:when test="${chambre.full}">
          <div class="alert alert-warn mt-md mb-0">
            Capacité maximale atteinte (<c:out value="${chambre.occupantsCount}" />/<c:out value="${chambre.capacite}" />). Libérez un occupant ou augmentez la capacité pour affecter un nouvel élève.
          </div>
        </c:when>
        <c:otherwise>
          <form class="filter-bar mt-md mb-0" action="${pageContext.request.contextPath}/chambres/assign" method="POST">
            <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}" />
            <input type="hidden" name="roomNo" value="${chambre.no}" />
            <div class="field">
              <label for="studentNumber">Affecter ou transférer un élève dans cette chambre</label>
              <select id="studentNumber" name="studentNumber" required>
                <option value="">Sélectionner un élève...</option>
                <c:forEach items="${allStudents}" var="st">
                  <c:if test="${st.roomNumber != chambre.no}">
                    <option value="<c:out value='${st.number}' />">
                      <c:out value="${st.number}" /> — <c:out value="${st.name}" />
                      <c:choose>
                        <c:when test="${st.roomNumber > 0}"> (actuellement chambre <c:out value="${st.roomNumber}" />)</c:when>
                        <c:otherwise> (non logé)</c:otherwise>
                      </c:choose>
                    </option>
                  </c:if>
                </c:forEach>
              </select>
            </div>
            <button type="submit" class="btn">Affecter</button>
          </form>
        </c:otherwise>
      </c:choose>
    </c:if>
  </div>
</main>
<%@ include file="/WEB-INF/footer.jsp" %>
</body>
</html>
