<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html lang="fr">
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1">
<link rel="stylesheet" href="${pageContext.request.contextPath}/resources/style.css">
<title>École · Accueil</title>
</head>
<body class="density-${viewDensity}">
<%@ include file="/WEB-INF/menu.jsp" %>
<main class="page-content">
  <%@ include file="/WEB-INF/flash.jsp" %>

  <section class="welcome">
    <div class="welcome-copy">
      <p class="eyebrow">ESPACE SCOLARITÉ · PROJET JEE</p>
      <h1>La vie scolaire,<br>centralisée et fiable.</h1>
      <p>Gérez les élèves, les chambres de résidence, la bibliothèque, les Unités de Valeur, les inscriptions et l'intégrité référentielle dans une interface sécurisée par rôles.</p>
      <div class="page-actions mt-md">
        <c:choose>
          <c:when test="${not empty sessionScope.currentUser}">
            <a class="btn" href="${pageContext.request.contextPath}/students">Accéder aux élèves</a>
            <c:if test="${sessionScope.currentUser.admin}">
              <a class="btn btn-secondary" href="${pageContext.request.contextPath}/admin">Tableau de bord Admin</a>
            </c:if>
          </c:when>
          <c:otherwise>
            <a class="btn" href="${pageContext.request.contextPath}/login">Se connecter</a>
            <a class="btn btn-secondary" href="${pageContext.request.contextPath}/register">Créer un compte</a>
          </c:otherwise>
        </c:choose>
      </div>
    </div>
    <img src="${pageContext.request.contextPath}/resources/campus.jpg" alt="Campus de l'établissement" class="campus-image">
  </section>

  <div class="section-heading">
    <p class="eyebrow">MODULES DE GESTION</p>
    <h2>Toutes les entités de l'établissement</h2>
  </div>

  <div class="action-grid">
    <a class="action-card" href="${pageContext.request.contextPath}/students">
      <span class="card-number">01 · ÉLÈVES</span>
      <h3>Dossiers élèves</h3>
      <p>CRUD complet, recherche, tri, fiche complète avec chambre, livres empruntés et moyenne des UV.</p>
      <span class="card-link">Ouvrir la liste <span aria-hidden="true">↗</span></span>
    </a>
    <a class="action-card" href="${pageContext.request.contextPath}/chambres">
      <span class="card-number">02 · RÉSIDENCE</span>
      <h3>Chambres &amp; capacité</h3>
      <p>Suivi de l'occupation, affectation, transfert et libération sans dépassement de capacité.</p>
      <span class="card-link">Gérer les chambres <span aria-hidden="true">↗</span></span>
    </a>
    <a class="action-card" href="${pageContext.request.contextPath}/livres">
      <span class="card-number">03 · BIBLIOTHÈQUE</span>
      <h3>Livres &amp; emprunts</h3>
      <p>Catalogue, disponibilité en temps réel, emprunt exclusif, retour et historique complet des prêts.</p>
      <span class="card-link">Consulter le catalogue <span aria-hidden="true">↗</span></span>
    </a>
    <a class="action-card" href="${pageContext.request.contextPath}/uvs">
      <span class="card-number">04 · PÉDAGOGIE</span>
      <h3>Unités de Valeur (UV)</h3>
      <p>Code, intitulé, volume horaire, crédits ECTS, capacité, responsable et liste des inscrits.</p>
      <span class="card-link">Voir les UV <span aria-hidden="true">↗</span></span>
    </a>
    <a class="action-card" href="${pageContext.request.contextPath}/inscrits">
      <span class="card-number">05 · INSCRIPTIONS</span>
      <h3>Inscriptions &amp; notes</h3>
      <p>Inscription élève-UV sans doublon, saisie des notes /20, validation et filtres combinés.</p>
      <span class="card-link">Gérer les inscrits <span aria-hidden="true">↗</span></span>
    </a>
    <c:choose>
      <c:when test="${not empty sessionScope.currentUser and sessionScope.currentUser.admin}">
        <a class="action-card" href="${pageContext.request.contextPath}/admin">
          <span class="card-number">06 · ADMINISTRATION</span>
          <h3>Dashboard, Cascades &amp; Droits</h3>
          <p>Statistiques globales, gestion des comptes, audit d'intégrité référentielle et exports CSV.</p>
          <span class="card-link">Ouvrir l'administration <span aria-hidden="true">↗</span></span>
        </a>
      </c:when>
      <c:otherwise>
        <a class="action-card" href="${pageContext.request.contextPath}/login">
          <span class="card-number">06 · AUTHENTIFICATION</span>
          <h3>Accès sécurisé par rôle</h3>
          <p>Connectez-vous en tant qu'utilisateur standard ou administrateur pour gérer l'établissement.</p>
          <span class="card-link">Page de connexion <span aria-hidden="true">↗</span></span>
        </a>
      </c:otherwise>
    </c:choose>
  </div>
</main>
<%@ include file="/WEB-INF/footer.jsp" %>
</body>
</html>
