<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html lang="fr">
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1">
<link rel="stylesheet" href="${pageContext.request.contextPath}/resources/style.css">
<title>Inscription · École</title>
</head>
<body class="density-${viewDensity}">
<%@ include file="/WEB-INF/menu.jsp" %>
<main class="page-content">
  <div class="panel panel-auth">
    <p class="eyebrow">CRÉATION DE COMPTE</p>
    <h1>Inscription utilisateur</h1>
    <p class="muted">Créez un compte standard pour consulter les dossiers et gérer vos emprunts de bibliothèque.</p>

    <c:if test="${not empty errorMessage}">
      <div class="alert alert-error"><c:out value="${errorMessage}" /></div>
    </c:if>

    <form action="${pageContext.request.contextPath}/register" method="POST">
      <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}" />

      <div class="field">
        <label for="fullName">Nom complet</label>
        <input type="text" id="fullName" name="fullName" required maxlength="255"
               placeholder="ex. Camille Laurent" value="<c:out value='${formFullName}' />" />
      </div>

      <div class="field">
        <label for="username">Identifiant</label>
        <input type="text" id="username" name="username" required minlength="3" maxlength="50"
               placeholder="3 à 50 caractères (lettres, chiffres, ., _, -)" value="<c:out value='${formUsername}' />" />
      </div>

      <div class="field">
        <label for="password">Mot de passe</label>
        <input type="password" id="password" name="password" required minlength="6"
               placeholder="6 caractères minimum" />
      </div>

      <div class="field">
        <label for="confirmPassword">Confirmer le mot de passe</label>
        <input type="password" id="confirmPassword" name="confirmPassword" required minlength="6" />
      </div>

      <div class="page-actions">
        <button type="submit" class="btn">Créer le compte</button>
        <a class="btn btn-secondary" href="${pageContext.request.contextPath}/login">Déjà inscrit ? Connexion</a>
      </div>
    </form>
  </div>
</main>
<%@ include file="/WEB-INF/footer.jsp" %>
</body>
</html>
