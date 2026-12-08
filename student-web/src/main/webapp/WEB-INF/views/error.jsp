<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" isErrorPage="true" %>
<c:set var="resolvedCode" value="${not empty errorCode ? errorCode : requestScope['javax.servlet.error.status_code']}" />
<c:if test="${empty resolvedCode}">
  <c:set var="resolvedCode" value="500" />
</c:if>
<!DOCTYPE html>
<html lang="fr">
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1">
<link rel="stylesheet" href="${pageContext.request.contextPath}/resources/style.css">
<title>Erreur <c:out value="${resolvedCode}" /> · École</title>
</head>
<body class="density-${viewDensity}">
<%@ include file="/WEB-INF/menu.jsp" %>
<main class="page-content">
  <div class="panel panel-narrow">
    <p class="eyebrow">GESTION DES ERREURS · HTTP <c:out value="${resolvedCode}" /></p>
    <h1>
      <c:choose>
        <c:when test="${not empty errorTitle}"><c:out value="${errorTitle}" /></c:when>
        <c:when test="${resolvedCode == 403}">Accès interdit</c:when>
        <c:when test="${resolvedCode == 404}">Page introuvable</c:when>
        <c:when test="${resolvedCode == 400}">Requête invalide</c:when>
        <c:otherwise>Une erreur est survenue</c:otherwise>
      </c:choose>
    </h1>

    <div class="alert alert-error">
      <c:choose>
        <c:when test="${not empty errorMessage}"><c:out value="${errorMessage}" /></c:when>
        <c:when test="${resolvedCode == 403}">Vous ne disposez pas des droits nécessaires pour accéder à cette ressource.</c:when>
        <c:when test="${resolvedCode == 404}">La page ou la ressource demandée n'existe pas ou a été déplacée.</c:when>
        <c:when test="${resolvedCode == 400}">Les paramètres transmis ne permettent pas de traiter la demande.</c:when>
        <c:otherwise>Le serveur n'a pas pu traiter la demande. Vérifiez la connexion à la base de données ou réessayez.</c:otherwise>
      </c:choose>
    </div>

    <div class="page-actions">
      <a class="btn" href="${pageContext.request.contextPath}/">Retour à l'accueil</a>
      <c:if test="${not empty sessionScope.currentUser}">
        <a class="btn btn-secondary" href="${pageContext.request.contextPath}/students">Liste des élèves</a>
      </c:if>
      <c:if test="${empty sessionScope.currentUser}">
        <a class="btn btn-secondary" href="${pageContext.request.contextPath}/login">Se connecter</a>
      </c:if>
    </div>
  </div>
</main>
<%@ include file="/WEB-INF/footer.jsp" %>
</body>
</html>
