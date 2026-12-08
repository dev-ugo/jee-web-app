<%@ page pageEncoding="UTF-8" %>
<footer class="site-footer">
  <div class="footer-inner">
    <div>
      <strong>School · Java EE Management</strong>
      <c:if test="${not empty sessionScope.loginTime}">
        · Signed in since <c:out value="${sessionScope.loginTime}" />
      </c:if>
      <c:if test="${not empty lastVisit}">
        · Last visit: <c:out value="${lastVisit}" />
      </c:if>
      · Profile: <code><c:out value="${applicationScope.appProfile}" /></code>
      · <a href="${pageContext.request.contextPath}/docs">Docs</a>
      · <a href="${pageContext.request.contextPath}/javadoc/index.html" target="_blank" rel="noopener">Javadoc</a>
    </div>
    <c:if test="${not empty sessionScope.currentUser}">
      <form class="inline-form" action="${pageContext.request.contextPath}/preferences" method="POST">
        <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}" />
        <input type="hidden" name="returnTo" value="${pageContext.request.servletPath}" />
        <label for="density-cookie" class="muted">Density (cookie):</label>
        <select id="density-cookie" name="density" class="compact-select">
          <option value="standard" ${viewDensity != 'compact' ? 'selected' : ''}>Standard</option>
          <option value="compact" ${viewDensity == 'compact' ? 'selected' : ''}>Compact</option>
        </select>
        <button type="submit" class="btn btn-secondary btn-sm">Apply</button>
      </form>
    </c:if>
  </div>
</footer>
