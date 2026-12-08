<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html lang="fr">
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1">
<link rel="stylesheet" href="${pageContext.request.contextPath}/resources/style.css">
<title>Cascade &amp; Intégrité Référentielle · Administration</title>
</head>
<body class="density-${viewDensity}">
<%@ include file="/WEB-INF/menu.jsp" %>
<main class="page-content">
  <%@ include file="/WEB-INF/flash.jsp" %>

  <div class="page-header">
    <div>
      <p class="eyebrow">ADMINISTRATION · MODE CASCADE &amp; INTÉGRITÉ</p>
      <h1>Cascade des mises à jour &amp; Intégrité référentielle</h1>
    </div>
    <div class="page-actions">
      <a class="btn btn-secondary" href="${pageContext.request.contextPath}/admin">← Tableau de bord</a>
    </div>
  </div>

  <div class="alert ${audit.healthy ? 'alert-success' : 'alert-error'}">
    <strong>État de la base en temps réel :</strong>
    <c:choose>
      <c:when test="${audit.healthy}">
        Intégrité référentielle parfaitement respectée — 0 enregistrement orphelin, 0 dépassement de capacité.
      </c:when>
      <c:otherwise>
        Des incohérences référentielles ont été détectées. Vérifiez les compteurs ci-dessous.
      </c:otherwise>
    </c:choose>
  </div>

  <div class="kpi-grid">
    <div class="kpi-card">
      <div class="kpi-label">Élèves → Chambre invalide</div>
      <div class="kpi-value"><c:out value="${audit.orphanStudentRooms}" /></div>
      <div class="kpi-sub">Contrainte <code>fk_eleve_chambre</code></div>
    </div>
    <div class="kpi-card">
      <div class="kpi-label">Livres → Élève invalide</div>
      <div class="kpi-value"><c:out value="${audit.orphanBookBorrowers}" /></div>
      <div class="kpi-sub">Contrainte <code>fk_livre_eleve</code></div>
    </div>
    <div class="kpi-card">
      <div class="kpi-label">Inscrits → Élève orphelin</div>
      <div class="kpi-value"><c:out value="${audit.orphanEnrollmentStudents}" /></div>
      <div class="kpi-sub">Contrainte <code>fk_inscrit_eleve</code></div>
    </div>
    <div class="kpi-card">
      <div class="kpi-label">Inscrits → UV orpheline</div>
      <div class="kpi-value"><c:out value="${audit.orphanEnrollmentUvs}" /></div>
      <div class="kpi-sub">Contrainte <code>fk_inscrit_uv</code></div>
    </div>
    <div class="kpi-card">
      <div class="kpi-label">Chambres en surcapacité</div>
      <div class="kpi-value"><c:out value="${audit.overCapacityRooms}" /></div>
      <div class="kpi-sub">Contrôle métier actif</div>
    </div>
    <div class="kpi-card">
      <div class="kpi-label">UV en surcapacité</div>
      <div class="kpi-value"><c:out value="${audit.overCapacityUvs}" /></div>
      <div class="kpi-sub">Contrôle métier actif</div>
    </div>
  </div>

  <div class="panel">
    <h2>Règles de cascade configurées (SQL InnoDB + Couche métier)</h2>
    <div class="table-wrap mb-0">
      <table class="student-table">
        <thead>
          <tr>
            <th>Entité parente</th>
            <th>Entité liée</th>
            <th>Clé étrangère</th>
            <th>ON UPDATE</th>
            <th>ON DELETE</th>
            <th>CascadeType</th>
            <th>Effet observable dans l'interface</th>
          </tr>
        </thead>
        <tbody>
          <c:forEach items="${audit.configuredRules}" var="rule">
            <tr>
              <td><strong><c:out value="${rule.parentEntity}" /></strong></td>
              <td><c:out value="${rule.childEntity}" /></td>
              <td><code><c:out value="${rule.foreignKeyName}" /></code></td>
              <td><span class="badge badge-info"><c:out value="${rule.onUpdateAction}" /></span></td>
              <td><span class="badge ${rule.onDeleteAction == 'ON DELETE CASCADE' ? 'badge-danger' : 'badge-warn'}"><c:out value="${rule.onDeleteAction}" /></span></td>
              <td><code><c:out value="${rule.javaCascade}" /></code></td>
              <td><c:out value="${rule.description}" /></td>
            </tr>
          </c:forEach>
        </tbody>
      </table>
    </div>
  </div>

  <div class="panel">
    <h2>Tester la cascade en direct depuis l'interface</h2>
    <p class="muted">Chaque formulaire de modification autorise le renommage de la clé primaire et affiche un rapport précis du nombre d'enregistrements propagés en cascade :</p>
    <div class="page-actions">
      <a class="btn btn-secondary" href="${pageContext.request.contextPath}/chambres">Renommer / supprimer une chambre</a>
      <a class="btn btn-secondary" href="${pageContext.request.contextPath}/students">Renommer / supprimer un élève</a>
      <a class="btn btn-secondary" href="${pageContext.request.contextPath}/uvs">Renommer / supprimer une UV</a>
      <a class="btn btn-secondary" href="${pageContext.request.contextPath}/livres">Renommer / supprimer un livre</a>
    </div>
  </div>
</main>
<%@ include file="/WEB-INF/footer.jsp" %>
</body>
</html>
