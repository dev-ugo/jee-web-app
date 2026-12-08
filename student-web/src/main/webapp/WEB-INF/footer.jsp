<%@ page pageEncoding="UTF-8" %>
<footer class="site-footer">
  <div class="footer-inner">
    <div>
      <strong>École · Gestion Scolarité JEE</strong>
      <c:if test="${not empty sessionScope.loginTime}">
        · Connecté depuis le <c:out value="${sessionScope.loginTime}" />
      </c:if>
      <c:if test="${not empty lastVisit}">
        · Dernière visite : <c:out value="${lastVisit}" />
      </c:if>
      · Profil : <code><c:out value="${applicationScope.appProfile}" /></code>
    </div>
    <c:if test="${not empty sessionScope.currentUser}">
      <form class="inline-form" action="${pageContext.request.contextPath}/preferences" method="POST">
        <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}" />
        <input type="hidden" name="returnTo" value="${pageContext.request.servletPath}" />
        <label for="density-cookie" class="muted">Affichage (cookie) :</label>
        <select id="density-cookie" name="density" class="compact-select">
          <option value="standard" ${viewDensity != 'compact' ? 'selected' : ''}>Standard</option>
          <option value="compact" ${viewDensity == 'compact' ? 'selected' : ''}>Compact</option>
        </select>
        <button type="submit" class="btn btn-secondary btn-sm">Appliquer</button>
      </form>
    </c:if>
  </div>
</footer>
