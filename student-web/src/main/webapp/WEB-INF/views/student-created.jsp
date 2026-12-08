<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html lang="fr">
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1">
<link rel="stylesheet" href="${pageContext.request.contextPath}/resources/style.css">
<title>Confirmation · École</title>
</head>
<body class="density-${viewDensity}">
<%@ include file="/WEB-INF/menu.jsp" %>
<main class="page-content">
  <div class="panel panel-narrow">
    <p class="eyebrow">SCOLARITÉ</p>
    <h1>Opération confirmée</h1>
    <div class="alert alert-success"><c:out value="${txtconfirmationadd}" /></div>
    <div class="page-actions">
      <a class="btn" href="${pageContext.request.contextPath}/students">Retour aux élèves</a>
      <a class="btn btn-secondary" href="${pageContext.request.contextPath}/">Accueil</a>
    </div>
  </div>
</main>
<%@ include file="/WEB-INF/footer.jsp" %>
</body>
</html>
