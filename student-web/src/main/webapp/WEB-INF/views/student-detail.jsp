<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html lang="fr">
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1">
<link rel="stylesheet" href="${pageContext.request.contextPath}/resources/style.css">
<title><c:out value="${detail.student.name}" /> · Fiche élève</title>
</head>
<body class="density-${viewDensity}">
<%@ include file="/WEB-INF/menu.jsp" %>
<main class="page-content">
  <%@ include file="/WEB-INF/flash.jsp" %>

  <div class="page-header">
    <div>
      <p class="eyebrow">FICHE ÉLÈVE · <c:out value="${detail.student.number}" /></p>
      <h1><c:out value="${detail.student.name}" /></h1>
    </div>
    <div class="page-actions">
      <a class="btn btn-secondary" href="${pageContext.request.contextPath}/students">← Tous les élèves</a>
      <c:if test="${sessionScope.currentUser.admin}">
        <c:url var="editUrl" value="/students/edit"><c:param name="num" value="${detail.student.number}" /></c:url>
        <a class="btn" href="${editUrl}">Modifier (cascade)</a>
        <details class="confirm-box">
          <summary class="btn btn-outline-danger">Supprimer</summary>
          <div class="confirm-popover">
            <p>Confirmer la suppression en cascade de <strong><c:out value="${detail.student.name}" /></strong> ?
              Libère sa chambre, restitue <c:out value="${fn:length(detail.borrowedBooks)}" /> livre(s) et supprime <c:out value="${fn:length(detail.enrollments)}" /> inscription(s).</p>
            <form action="${pageContext.request.contextPath}/students/delete" method="POST">
              <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}" />
              <input type="hidden" name="num" value="<c:out value='${detail.student.number}' />" />
              <button type="submit" class="btn btn-danger btn-sm">Supprimer définitivement</button>
            </form>
          </div>
        </details>
      </c:if>
    </div>
  </div>

  <div class="panel">
    <h2>Informations générales</h2>
    <dl class="detail-list">
      <div><dt>Numéro d'élève</dt><dd><c:out value="${detail.student.number}" /></dd></div>
      <div><dt>Âge</dt><dd><c:out value="${detail.student.age}" /> ans</dd></div>
      <div><dt>Adresse</dt><dd><c:out value="${not empty detail.student.address ? detail.student.address : 'Non renseignée'}" /></dd></div>
      <div>
        <dt>Moyenne générale (UV)</dt>
        <dd>
          <c:choose>
            <c:when test="${not empty detail.averageGrade}">
              <span class="badge ${detail.averageGrade >= 10 ? 'badge-success' : 'badge-danger'}">
                <c:out value="${detail.averageGrade}" /> / 20
              </span>
            </c:when>
            <c:otherwise><span class="muted">Aucune note</span></c:otherwise>
          </c:choose>
        </dd>
      </div>
    </dl>
  </div>

  <div class="two-col">
    <!-- Chambre -->
    <div class="panel">
      <h2>Hébergement (Chambre)</h2>
      <c:choose>
        <c:when test="${not empty detail.chambre}">
          <dl class="detail-list">
            <div><dt>Numéro</dt><dd><a href="${pageContext.request.contextPath}/chambres/detail?no=${detail.chambre.no}">Chambre n° <c:out value="${detail.chambre.no}" /></a></dd></div>
            <div><dt>Bâtiment</dt><dd><c:out value="${detail.chambre.batiment}" /></dd></div>
            <div><dt>Loyer mensuel</dt><dd><c:out value="${detail.chambre.prix}" /> €</dd></div>
            <div><dt>Occupation</dt><dd><c:out value="${detail.chambre.occupantsCount}" /> / <c:out value="${detail.chambre.capacite}" /></dd></div>
          </dl>
          <c:if test="${sessionScope.currentUser.admin}">
            <form class="mt-md" action="${pageContext.request.contextPath}/chambres/release" method="POST">
              <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}" />
              <input type="hidden" name="studentNumber" value="<c:out value='${detail.student.number}' />" />
              <input type="hidden" name="from" value="student" />
              <button type="submit" class="btn btn-outline-danger btn-sm">Libérer la chambre</button>
            </form>
          </c:if>
        </c:when>
        <c:otherwise>
          <p class="muted">Cet élève n'est actuellement affecté à aucune chambre.</p>
        </c:otherwise>
      </c:choose>

      <c:if test="${sessionScope.currentUser.admin}">
        <form class="mt-md" action="${pageContext.request.contextPath}/chambres/assign" method="POST">
          <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}" />
          <input type="hidden" name="studentNumber" value="<c:out value='${detail.student.number}' />" />
          <input type="hidden" name="from" value="student" />
          <div class="field">
            <label for="assignRoom">Affecter ou changer de chambre</label>
            <select id="assignRoom" name="roomNo" required>
              <option value="">Choisir une chambre disponible...</option>
              <c:forEach items="${chambres}" var="ch">
                <c:if test="${not ch.full and ch.no != detail.student.roomNumber}">
                  <option value="${ch.no}">
                    Chambre n° <c:out value="${ch.no}" /> — <c:out value="${ch.batiment}" /> (<c:out value="${ch.availablePlaces}" /> place(s) libre(s))
                  </option>
                </c:if>
              </c:forEach>
            </select>
          </div>
          <button type="submit" class="btn btn-sm">Affecter la chambre</button>
        </form>
      </c:if>
    </div>

    <!-- Livres empruntés -->
    <div class="panel">
      <h2>Livres empruntés (<c:out value="${fn:length(detail.borrowedBooks)}" />)</h2>
      <c:choose>
        <c:when test="${empty detail.borrowedBooks}">
          <p class="muted">Aucun livre actuellement emprunté par cet élève.</p>
        </c:when>
        <c:otherwise>
          <div class="table-wrap">
            <table class="student-table">
              <thead><tr><th>Cote</th><th>Titre</th><th>Date prêt</th><th>Action</th></tr></thead>
              <tbody>
                <c:forEach items="${detail.borrowedBooks}" var="book">
                  <tr>
                    <td>
                      <c:url var="bookUrl" value="/livres/detail"><c:param name="cote" value="${book.cote}" /></c:url>
                      <a href="${bookUrl}"><strong><c:out value="${book.cote}" /></strong></a>
                    </td>
                    <td><c:out value="${book.titre}" /></td>
                    <td><c:out value="${book.datepret}" /></td>
                    <td>
                      <form action="${pageContext.request.contextPath}/livres/return" method="POST">
                        <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}" />
                        <input type="hidden" name="cote" value="<c:out value='${book.cote}' />" />
                        <input type="hidden" name="studentNumber" value="<c:out value='${detail.student.number}' />" />
                        <input type="hidden" name="from" value="student" />
                        <button type="submit" class="btn btn-secondary btn-sm">Retourner</button>
                      </form>
                    </td>
                  </tr>
                </c:forEach>
              </tbody>
            </table>
          </div>
        </c:otherwise>
      </c:choose>
      <a class="btn btn-secondary btn-sm" href="${pageContext.request.contextPath}/livres?status=available">Emprunter un livre</a>
    </div>
  </div>

  <!-- Inscriptions UV -->
  <div class="panel">
    <h2>Unités de Valeur suivies (<c:out value="${fn:length(detail.enrollments)}" />)</h2>
    <c:choose>
      <c:when test="${empty detail.enrollments}">
        <p class="muted">Aucune inscription à une UV pour le moment.</p>
      </c:when>
      <c:otherwise>
        <div class="table-wrap">
          <table class="student-table">
            <thead>
              <tr><th>Code UV</th><th>Intitulé</th><th>Date</th><th>Note /20</th><th>Statut</th><c:if test="${sessionScope.currentUser.admin}"><th>Actions</th></c:if></tr>
            </thead>
            <tbody>
              <c:forEach items="${detail.enrollments}" var="ins">
                <tr>
                  <td>
                    <c:url var="uvUrl" value="/uvs/detail"><c:param name="code" value="${ins.code}" /></c:url>
                    <a href="${uvUrl}"><strong><c:out value="${ins.code}" /></strong></a>
                  </td>
                  <td><c:out value="${ins.uvIntitule}" /></td>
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
                        <a class="btn btn-secondary btn-sm" href="${editInsUrl}">Noter</a>
                        <form action="${pageContext.request.contextPath}/inscrits/delete" method="POST">
                          <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}" />
                          <input type="hidden" name="code" value="<c:out value='${ins.code}' />" />
                          <input type="hidden" name="studentNumber" value="<c:out value='${ins.studentNumber}' />" />
                          <input type="hidden" name="from" value="student" />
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

    <c:if test="${sessionScope.currentUser.admin}">
      <form class="filter-bar mt-md mb-0" action="${pageContext.request.contextPath}/inscrits/new" method="POST">
        <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}" />
        <input type="hidden" name="studentNumber" value="<c:out value='${detail.student.number}' />" />
        <input type="hidden" name="from" value="student" />
        <div class="field">
          <label for="quickUv">Inscrire rapidement à une UV</label>
          <select id="quickUv" name="code" required>
            <option value="">Sélectionner une UV...</option>
            <c:forEach items="${uvs}" var="uv">
              <option value="<c:out value='${uv.code}' />" ${uv.full ? 'disabled' : ''}>
                <c:out value="${uv.code}" /> — <c:out value="${uv.intitule}" /> (<c:out value="${uv.enrolledCount}" />/<c:out value="${uv.capacite}" />)
              </option>
            </c:forEach>
          </select>
        </div>
        <div class="field">
          <label for="quickNote">Note /20 (optionnel)</label>
          <input type="number" id="quickNote" name="note" step="0.25" min="0" max="20" placeholder="ex. 14.5" />
        </div>
        <button type="submit" class="btn">Inscrire</button>
      </form>
    </c:if>
  </div>
</main>
<%@ include file="/WEB-INF/footer.jsp" %>
</body>
</html>
