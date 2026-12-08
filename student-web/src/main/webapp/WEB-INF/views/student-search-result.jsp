<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html lang="fr">
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1">
<link rel="stylesheet" href="${pageContext.request.contextPath}/resources/style.css">
<title>Résultat de recherche · École</title>
</head>
<body class="density-${viewDensity}">
<%@ include file="/WEB-INF/menu.jsp" %>
<main class="page-content">
  <div class="page-header">
    <div>
      <p class="eyebrow">SCOLARITÉ · RECHERCHE</p>
      <h1><c:out value="${txtresult}" /></h1>
    </div>
    <div class="page-actions">
      <a class="btn btn-secondary" href="${pageContext.request.contextPath}/students/search">Nouvelle recherche</a>
      <a class="btn" href="${pageContext.request.contextPath}/students">Liste complète</a>
    </div>
  </div>

  <c:choose>
    <c:when test="${empty results}">
      <div class="panel">
        <p class="mb-0">Aucun dossier ne correspond à votre recherche.</p>
      </div>
    </c:when>
    <c:otherwise>
      <div class="table-wrap">
        <table class="student-table">
          <thead><tr><th>Numéro</th><th>Nom</th><th>Âge</th><th>Chambre</th><th>Adresse</th><th>Action</th></tr></thead>
          <tbody>
            <c:forEach items="${results}" var="ele">
              <tr>
                <td><strong><c:out value="${ele.number}" /></strong></td>
                <td><c:out value="${ele.name}" /></td>
                <td><c:out value="${ele.age}" /> ans</td>
                <td><c:out value="${ele.roomNumber > 0 ? ele.roomNumber : 'Non logé'}" /></td>
                <td><c:out value="${ele.address}" /></td>
                <td>
                  <c:url var="detailUrl" value="/students/detail"><c:param name="num" value="${ele.number}" /></c:url>
                  <a class="btn btn-secondary btn-sm" href="${detailUrl}">Ouvrir la fiche</a>
                </td>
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
