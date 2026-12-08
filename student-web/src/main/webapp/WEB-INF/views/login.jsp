<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html lang="fr">
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1">
<link rel="stylesheet" href="${pageContext.request.contextPath}/resources/style.css">
<title>Connexion · École</title>
</head>
<body class="density-${viewDensity}">
<%@ include file="/WEB-INF/menu.jsp" %>
<main class="page-content">
  <div class="panel panel-auth">
    <p class="eyebrow">AUTHENTIFICATION · SESSION &amp; COOKIES</p>
    <h1>Connexion</h1>

    <%@ include file="/WEB-INF/flash.jsp" %>

    <c:if test="${not empty infoMessage}">
      <div class="alert alert-info"><c:out value="${infoMessage}" /></div>
    </c:if>
    <c:if test="${not empty errorMessage}">
      <div class="alert alert-error"><c:out value="${errorMessage}" /></div>
    </c:if>

    <form action="${pageContext.request.contextPath}/login" method="POST">
      <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}" />

      <div class="field">
        <label for="username">Identifiant</label>
        <input type="text" id="username" name="username" required autocomplete="username"
               placeholder="ex. admin ou user" value="<c:out value='${rememberedUsername}' />" />
      </div>

      <div class="field">
        <label for="password">Mot de passe</label>
        <input type="password" id="password" name="password" required autocomplete="current-password"
               placeholder="Votre mot de passe" />
      </div>

      <label class="checkbox-row">
        <input type="checkbox" name="rememberMe" ${rememberChecked ? 'checked' : ''} />
        <span>Se souvenir de mon identifiant pendant 7 jours (cookie sécurisé)</span>
      </label>

      <div class="page-actions">
        <button type="submit" class="btn">Se connecter</button>
        <a class="btn btn-secondary" href="${pageContext.request.contextPath}/register">Créer un compte</a>
      </div>
    </form>

    <c:if test="${applicationScope.appProfile != 'prod'}">
      <div class="demo-box">
        <strong>Comptes de démonstration (environnement local) :</strong><br>
        Administrateur : <code>admin</code> / <code>Admin123!</code><br>
        Utilisateur standard : <code>user</code> / <code>User123!</code>
      </div>
    </c:if>
  </div>
</main>
<%@ include file="/WEB-INF/footer.jsp" %>
</body>
</html>
