<%@ page pageEncoding="UTF-8" %>
<header class="site-header">
  <div class="header-inner">
    <a class="brand" href="${pageContext.request.contextPath}/">
      <span class="brand-mark" aria-hidden="true">É</span>
      <span>École<span class="brand-caption">GESTION SCOLARITÉ · JEE</span></span>
    </a>

    <nav aria-label="Navigation principale">
      <a href="${pageContext.request.contextPath}/" class="${activeNav == 'home' ? 'active' : ''}">Accueil</a>
      <c:if test="${not empty sessionScope.currentUser}">
        <a href="${pageContext.request.contextPath}/students" class="${activeNav == 'students' ? 'active' : ''}">Élèves</a>
        <a href="${pageContext.request.contextPath}/chambres" class="${activeNav == 'chambres' ? 'active' : ''}">Chambres</a>
        <a href="${pageContext.request.contextPath}/livres" class="${activeNav == 'livres' ? 'active' : ''}">Livres</a>
        <a href="${pageContext.request.contextPath}/uvs" class="${activeNav == 'uvs' ? 'active' : ''}">UV</a>
        <a href="${pageContext.request.contextPath}/inscrits" class="${activeNav == 'inscrits' ? 'active' : ''}">Inscriptions</a>
        <c:if test="${sessionScope.currentUser.admin}">
          <a href="${pageContext.request.contextPath}/admin" class="nav-admin ${activeNav == 'admin' ? 'active' : ''}">Administration</a>
        </c:if>
      </c:if>
    </nav>

    <div class="user-area">
      <c:choose>
        <c:when test="${not empty sessionScope.currentUser}">
          <span class="user-chip">
            <c:out value="${sessionScope.currentUser.fullName}" />
            <span class="badge ${sessionScope.currentUser.admin ? 'badge-success' : 'badge-info'}">
              <c:out value="${sessionScope.currentUser.role.label}" />
            </span>
          </span>
          <form class="inline-form" action="${pageContext.request.contextPath}/logout" method="POST">
            <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}" />
            <button type="submit" class="btn btn-secondary btn-sm">Déconnexion</button>
          </form>
        </c:when>
        <c:otherwise>
          <a href="${pageContext.request.contextPath}/login" class="btn btn-sm">Connexion</a>
          <a href="${pageContext.request.contextPath}/register" class="btn btn-secondary btn-sm">Inscription</a>
        </c:otherwise>
      </c:choose>
    </div>
  </div>
</header>
