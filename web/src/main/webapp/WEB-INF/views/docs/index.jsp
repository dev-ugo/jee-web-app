<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html lang="en">
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1">
<link rel="stylesheet" href="${pageContext.request.contextPath}/assets/style.css">
<title>School · Documentation</title>
</head>
<body class="density-${viewDensity}">
<%@ include file="/WEB-INF/fragments/header.jsp" %>
<main class="page-content">
  <%@ include file="/WEB-INF/fragments/flash.jsp" %>

  <div class="page-header">
    <div>
      <p class="eyebrow">TECHNICAL DOCUMENTATION · JAVA EE</p>
      <h1>Documentation &amp; Javadoc API</h1>
      <p class="muted">Architecture overview, package reference, route permissions, and generated Javadoc HTML for the School Management application.</p>
    </div>
    <div class="page-actions">
      <c:if test="${javadocAvailable}">
        <a class="btn" href="${pageContext.request.contextPath}/javadoc/index.html" target="_blank" rel="noopener">Open Full Javadoc ↗</a>
        <a class="btn btn-secondary" href="${pageContext.request.contextPath}/javadoc/allclasses-index.html" target="_blank" rel="noopener">All Classes</a>
      </c:if>
    </div>
  </div>

  <div class="section-heading">
    <p class="eyebrow">JAVADOC PACKAGES</p>
    <h2>Browse API by layer</h2>
  </div>

  <div class="action-grid">
    <a class="action-card" href="${pageContext.request.contextPath}/javadoc/com/s4m/jee/school/domain/package-summary.html" target="_blank" rel="noopener">
      <span class="card-number">01 · DOMAIN</span>
      <h3>com.s4m.jee.school.domain</h3>
      <p>Entities, enums, value objects, and reports: Student, Room, Book, BookLoan, Course, Enrollment, User, Role, and CascadeReport.</p>
      <span class="card-link">Open package Javadoc <span aria-hidden="true">↗</span></span>
    </a>
    <a class="action-card" href="${pageContext.request.contextPath}/javadoc/com/s4m/jee/school/service/package-summary.html" target="_blank" rel="noopener">
      <span class="card-number">02 · SERVICE</span>
      <h3>com.s4m.jee.school.service</h3>
      <p>Business service contracts, implementations, validation rules, capacity enforcement, cascade orchestration, and ServiceRegistry.</p>
      <span class="card-link">Open package Javadoc <span aria-hidden="true">↗</span></span>
    </a>
    <a class="action-card" href="${pageContext.request.contextPath}/javadoc/com/s4m/jee/school/persistence/package-summary.html" target="_blank" rel="noopener">
      <span class="card-number">03 · PERSISTENCE</span>
      <h3>com.s4m.jee.school.persistence</h3>
      <p>Repository interfaces, JDBC DAO implementations with PreparedStatement and transactions, schema initialization, and integrity audits.</p>
      <span class="card-link">Open package Javadoc <span aria-hidden="true">↗</span></span>
    </a>
    <a class="action-card" href="${pageContext.request.contextPath}/javadoc/com/s4m/jee/school/web/controller/package-summary.html" target="_blank" rel="noopener">
      <span class="card-number">04 · CONTROLLERS</span>
      <h3>com.s4m.jee.school.web.controller</h3>
      <p>Annotated @WebServlet MVC controllers handling HTTP requests, PRG redirects, CSV exports, and JSP forwarding.</p>
      <span class="card-link">Open package Javadoc <span aria-hidden="true">↗</span></span>
    </a>
    <a class="action-card" href="${pageContext.request.contextPath}/javadoc/com/s4m/jee/school/web/filter/package-summary.html" target="_blank" rel="noopener">
      <span class="card-number">05 · FILTERS</span>
      <h3>com.s4m.jee.school.web.filter</h3>
      <p>Cross-cutting SecurityFilter (CSP, CSRF tokens, cookies) and AuthFilter (HttpSession authentication and ADMIN/USER RBAC).</p>
      <span class="card-link">Open package Javadoc <span aria-hidden="true">↗</span></span>
    </a>
    <a class="action-card" href="${pageContext.request.contextPath}/javadoc/com/s4m/jee/school/security/package-summary.html" target="_blank" rel="noopener">
      <span class="card-number">06 · SECURITY &amp; UTILS</span>
      <h3>security · listener · util</h3>
      <p>PBKDF2-HMAC-SHA256 password hashing (PasswordHasher), application bootstrap listener, and shared servlet helpers.</p>
      <span class="card-link">Open package Javadoc <span aria-hidden="true">↗</span></span>
    </a>
  </div>

  <div class="two-col mt-lg">
    <section class="panel">
      <p class="eyebrow">ARCHITECTURE</p>
      <h2>Layered MVC Design</h2>
      <p class="muted">Strict separation of concerns with zero Java scriptlets in JSP views:</p>
      <ul>
        <li><strong>Filters</strong>: <code>SecurityFilter</code> → <code>AuthFilter</code> (ordered explicitly in <code>web.xml</code>).</li>
        <li><strong>Presentation (web)</strong>: <code>@WebServlet</code> controllers + JSTL/EL JSP views under <code>WEB-INF/views</code> with Post-Redirect-Get (PRG).</li>
        <li><strong>Business (core.service)</strong>: Interface-driven services validating inputs, capacities, and cascade rules.</li>
        <li><strong>Persistence (core.persistence)</strong>: JDBC repositories using parameterized queries against MariaDB 10.11.</li>
      </ul>
    </section>

    <section class="panel">
      <p class="eyebrow">SECURITY</p>
      <h2>Built-in Protections</h2>
      <ul>
        <li><strong>Authentication</strong>: PBKDF2-HMAC-SHA256 salted password hashes and HTTP-only session cookies.</li>
        <li><strong>Authorization (RBAC)</strong>: Distinct <code>USER</code> (read + book loans) and <code>ADMIN</code> (full CRUD, cascades, exports) roles.</li>
        <li><strong>CSRF &amp; XSS</strong>: Per-session CSRF tokens verified on every <code>POST</code>; JSTL <code>&lt;c:out&gt;</code> escaping + strict CSP headers.</li>
        <li><strong>SQL Injection</strong>: 100% <code>PreparedStatement</code> queries and relational foreign keys with cascade rules.</li>
      </ul>
    </section>
  </div>

  <section class="panel mt-lg">
    <p class="eyebrow">ENDPOINTS</p>
    <h2>Main Application Routes</h2>
    <div class="table-wrap">
      <table class="data-table">
        <thead>
          <tr>
            <th>Module</th>
            <th>Routes</th>
            <th>Access</th>
          </tr>
        </thead>
        <tbody>
          <tr>
            <td><strong>Public &amp; Docs</strong></td>
            <td><code>/</code>, <code>/docs</code>, <code>/javadoc/</code>, <code>/login</code>, <code>/register</code></td>
            <td><span class="badge badge-info">Public</span></td>
          </tr>
          <tr>
            <td><strong>Students</strong></td>
            <td><code>/students</code>, <code>/students/detail</code>, <code>/students/search</code> · write: <code>/new</code>, <code>/edit</code>, <code>/delete</code></td>
            <td><span class="badge badge-success">USER / ADMIN</span> <span class="badge badge-warn">Write: ADMIN</span></td>
          </tr>
          <tr>
            <td><strong>Rooms</strong></td>
            <td><code>/rooms</code>, <code>/rooms/detail</code> · write: <code>/new</code>, <code>/edit</code>, <code>/delete</code>, <code>/assign</code>, <code>/release</code></td>
            <td><span class="badge badge-success">USER / ADMIN</span> <span class="badge badge-warn">Write: ADMIN</span></td>
          </tr>
          <tr>
            <td><strong>Books &amp; Loans</strong></td>
            <td><code>/books</code>, <code>/books/detail</code>, <code>/books/borrow</code>, <code>/books/return</code> · catalog: <code>/new</code>, <code>/edit</code>, <code>/delete</code></td>
            <td><span class="badge badge-success">USER / ADMIN</span> <span class="badge badge-warn">Catalog: ADMIN</span></td>
          </tr>
          <tr>
            <td><strong>Courses</strong></td>
            <td><code>/courses</code>, <code>/courses/detail</code> · write: <code>/new</code>, <code>/edit</code>, <code>/delete</code></td>
            <td><span class="badge badge-success">USER / ADMIN</span> <span class="badge badge-warn">Write: ADMIN</span></td>
          </tr>
          <tr>
            <td><strong>Enrollments</strong></td>
            <td><code>/enrollments</code> · write: <code>/new</code>, <code>/edit</code>, <code>/delete</code></td>
            <td><span class="badge badge-success">USER / ADMIN</span> <span class="badge badge-warn">Write: ADMIN</span></td>
          </tr>
          <tr>
            <td><strong>Administration</strong></td>
            <td><code>/admin</code>, <code>/admin/users</code>, <code>/admin/cascade</code>, <code>/admin/export</code></td>
            <td><span class="badge badge-warn">ADMIN only</span></td>
          </tr>
        </tbody>
      </table>
    </div>
  </section>
</main>
<%@ include file="/WEB-INF/fragments/footer.jsp" %>
</body>
</html>
