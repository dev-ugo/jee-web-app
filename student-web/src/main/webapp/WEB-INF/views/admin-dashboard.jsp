<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html lang="fr">
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1">
<link rel="stylesheet" href="${pageContext.request.contextPath}/resources/style.css">
<title>Tableau de bord Administrateur · École</title>
</head>
<body class="density-${viewDensity}">
<%@ include file="/WEB-INF/menu.jsp" %>
<main class="page-content">
  <%@ include file="/WEB-INF/flash.jsp" %>

  <div class="page-header">
    <div>
      <p class="eyebrow">INTERFACE ADMINISTRATEUR · VUE GÉNÉRALISÉE</p>
      <h1>Tableau de bord global</h1>
    </div>
    <div class="page-actions">
      <a class="btn btn-secondary" href="${pageContext.request.contextPath}/admin/users">Comptes &amp; droits (<c:out value="${stats.totalUsers}" />)</a>
      <a class="btn btn-secondary" href="${pageContext.request.contextPath}/admin/cascade">Intégrité &amp; Cascades</a>
    </div>
  </div>

  <div class="kpi-grid">
    <div class="kpi-card">
      <div class="kpi-label">Élèves</div>
      <div class="kpi-value"><c:out value="${stats.totalStudents}" /></div>
      <div class="kpi-sub"><c:out value="${stats.housedStudents}" /> logé(s) en résidence</div>
    </div>
    <div class="kpi-card">
      <div class="kpi-label">Chambres</div>
      <div class="kpi-value"><c:out value="${stats.totalRooms}" /></div>
      <div class="kpi-sub">Occupation : <c:out value="${stats.roomOccupancyPercent}" />% (<c:out value="${stats.housedStudents}" />/<c:out value="${stats.totalRoomCapacity}" />)</div>
    </div>
    <div class="kpi-card">
      <div class="kpi-label">Bibliothèque</div>
      <div class="kpi-value"><c:out value="${stats.totalBooks}" /></div>
      <div class="kpi-sub"><c:out value="${stats.availableBooks}" /> dispo · <c:out value="${stats.borrowedBooks}" /> emprunté(s)</div>
    </div>
    <div class="kpi-card">
      <div class="kpi-label">Unités de Valeur</div>
      <div class="kpi-value"><c:out value="${stats.totalUvs}" /></div>
      <div class="kpi-sub"><c:out value="${stats.totalEnrollments}" /> inscription(s) · <c:out value="${stats.validatedEnrollments}" /> validée(s)</div>
    </div>
    <div class="kpi-card">
      <div class="kpi-label">Moyenne globale</div>
      <div class="kpi-value">
        <c:choose>
          <c:when test="${not empty stats.averageGrade}"><c:out value="${stats.averageGrade}" />/20</c:when>
          <c:otherwise>—</c:otherwise>
        </c:choose>
      </div>
      <div class="kpi-sub">Toutes UV notées confondues</div>
    </div>
    <div class="kpi-card">
      <div class="kpi-label">Intégrité BDD</div>
      <div class="kpi-value">
        <span class="badge ${audit.healthy ? 'badge-success' : 'badge-danger'}">
          ${audit.healthy ? 'Conforme (0 orphelin)' : 'Anomalie détectée'}
        </span>
      </div>
      <div class="kpi-sub"><c:out value="${stats.adminUsers}" /> admin(s) / <c:out value="${stats.totalUsers}" /> compte(s)</div>
    </div>
  </div>

  <!-- Gestion rapide globale + Exports CSV -->
  <div class="panel">
    <h2>Gestion globale CRUD &amp; Exports CSV</h2>
    <div class="page-actions">
      <a class="btn btn-sm" href="${pageContext.request.contextPath}/students/new">+ Élève</a>
      <a class="btn btn-sm" href="${pageContext.request.contextPath}/chambres/new">+ Chambre</a>
      <a class="btn btn-sm" href="${pageContext.request.contextPath}/livres/new">+ Livre</a>
      <a class="btn btn-sm" href="${pageContext.request.contextPath}/uvs/new">+ UV</a>
      <a class="btn btn-sm" href="${pageContext.request.contextPath}/inscrits/new">+ Inscription</a>
      <a class="btn btn-secondary btn-sm" href="${pageContext.request.contextPath}/admin/export?entity=students">CSV Élèves</a>
      <a class="btn btn-secondary btn-sm" href="${pageContext.request.contextPath}/admin/export?entity=chambres">CSV Chambres</a>
      <a class="btn btn-secondary btn-sm" href="${pageContext.request.contextPath}/admin/export?entity=livres">CSV Livres</a>
      <a class="btn btn-secondary btn-sm" href="${pageContext.request.contextPath}/admin/export?entity=uvs">CSV UV</a>
      <a class="btn btn-secondary btn-sm" href="${pageContext.request.contextPath}/admin/export?entity=inscrits">CSV Inscrits</a>
    </div>
  </div>

  <div class="two-col">
    <div class="panel">
      <h2>Occupation des chambres</h2>
      <div class="table-wrap mb-0">
        <table class="student-table">
          <thead><tr><th>Chambre</th><th>Bâtiment</th><th>Occupation</th></tr></thead>
          <tbody>
            <c:forEach items="${chambres}" var="ch">
              <tr>
                <td><a href="${pageContext.request.contextPath}/chambres/detail?no=${ch.no}"><strong>n° <c:out value="${ch.no}" /></strong></a></td>
                <td><c:out value="${ch.batiment}" /></td>
                <td>
                  <c:out value="${ch.occupantsCount}" />/<c:out value="${ch.capacite}" />
                  <progress class="progress-bar ${ch.full ? 'full' : ''}" max="${ch.capacite}" value="${ch.occupantsCount}"></progress>
                </td>
              </tr>
            </c:forEach>
          </tbody>
        </table>
      </div>
    </div>

    <div class="panel">
      <h2>Remplissage des UV</h2>
      <div class="table-wrap mb-0">
        <table class="student-table">
          <thead><tr><th>UV</th><th>Responsable</th><th>Inscrits</th></tr></thead>
          <tbody>
            <c:forEach items="${uvs}" var="uv">
              <tr>
                <td>
                  <c:url var="uvUrl" value="/uvs/detail"><c:param name="code" value="${uv.code}" /></c:url>
                  <a href="${uvUrl}"><strong><c:out value="${uv.code}" /></strong></a>
                </td>
                <td><c:out value="${uv.coord}" /></td>
                <td>
                  <c:out value="${uv.enrolledCount}" />/<c:out value="${uv.capacite}" />
                  <progress class="progress-bar ${uv.full ? 'full' : ''}" max="${uv.capacite}" value="${uv.enrolledCount}"></progress>
                </td>
              </tr>
            </c:forEach>
          </tbody>
        </table>
      </div>
    </div>
  </div>

  <div class="panel">
    <h2>Derniers mouvements de la bibliothèque</h2>
    <c:choose>
      <c:when test="${empty recentLoans}">
        <p class="muted mb-0">Aucun mouvement enregistré.</p>
      </c:when>
      <c:otherwise>
        <div class="table-wrap mb-0">
          <table class="student-table">
            <thead><tr><th>Livre</th><th>Élève</th><th>Emprunt</th><th>Retour</th><th>État</th></tr></thead>
            <tbody>
              <c:forEach items="${recentLoans}" var="loan">
                <tr>
                  <td>
                    <c:url var="bookUrl" value="/livres/detail"><c:param name="cote" value="${loan.cote}" /></c:url>
                    <a href="${bookUrl}"><strong><c:out value="${loan.cote}" /></strong></a> — <c:out value="${loan.livreTitre}" />
                  </td>
                  <td><c:out value="${loan.studentNameSnapshot}" /></td>
                  <td><c:out value="${loan.dateEmprunt}" /></td>
                  <td><c:out value="${not empty loan.dateRetour ? loan.dateRetour : '—'}" /></td>
                  <td>
                    <span class="badge ${loan.enCours ? 'badge-warn' : 'badge-success'}">
                      ${loan.enCours ? 'En cours' : 'Restitué'}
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
