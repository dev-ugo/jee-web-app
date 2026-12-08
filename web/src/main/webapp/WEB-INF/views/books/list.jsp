<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html lang="en">
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1">
<link rel="stylesheet" href="${pageContext.request.contextPath}/assets/style.css">
<title>Library · Books · School</title>
</head>
<body class="density-${viewDensity}">
<%@ include file="/WEB-INF/fragments/header.jsp" %>
<main class="page-content">
  <%@ include file="/WEB-INF/fragments/flash.jsp" %>

  <div class="page-header">
    <div>
      <p class="eyebrow">LIBRARY</p>
      <h1>Book Catalog (<c:out value="${fn:length(books)}" />)</h1>
    </div>
    <c:if test="${sessionScope.currentUser.admin}">
      <div class="page-actions">
        <a class="btn" href="${pageContext.request.contextPath}/books/new">+ Add Book</a>
      </div>
    </c:if>
  </div>

  <form class="filter-bar" action="${pageContext.request.contextPath}/books" method="GET">
    <div class="field">
      <label for="q">Search</label>
      <input type="search" id="q" name="q" placeholder="Call number, title, author, or borrower..." value="<c:out value='${q}' />" />
    </div>
    <div class="field">
      <label for="status">Availability</label>
      <select id="status" name="status">
        <option value="">All statuses</option>
        <option value="available" ${status == 'available' ? 'selected' : ''}>Available only</option>
        <option value="borrowed" ${status == 'borrowed' ? 'selected' : ''}>Borrowed only</option>
      </select>
    </div>
    <button type="submit" class="btn">Filter</button>
    <a class="btn btn-secondary" href="${pageContext.request.contextPath}/books">Reset</a>
  </form>

  <div class="table-wrap">
    <table class="data-table">
      <thead>
        <tr>
          <th>Call Number</th>
          <th>Title</th>
          <th>Author</th>
          <th>Status</th>
          <th>Borrower &amp; Date</th>
          <th>Actions</th>
        </tr>
      </thead>
      <tbody>
        <c:forEach items="${books}" var="b">
          <tr>
            <td><strong><c:out value="${b.callNumber}" /></strong></td>
            <td><c:out value="${b.title}" /></td>
            <td><c:out value="${not empty b.author ? b.author : '—'}" /></td>
            <td>
              <c:choose>
                <c:when test="${b.available}">
                  <span class="badge badge-success">Available</span>
                </c:when>
                <c:otherwise>
                  <span class="badge badge-warn">Borrowed</span>
                </c:otherwise>
              </c:choose>
            </td>
            <td>
              <c:choose>
                <c:when test="${not b.available}">
                  <c:url var="stUrl" value="/students/detail"><c:param name="number" value="${b.borrowerNumber}" /></c:url>
                  <a href="${stUrl}"><c:out value="${not empty b.borrowerName ? b.borrowerName : b.borrowerNumber}" /></a>
                  <span class="muted"> (<c:out value="${b.loanDate}" />)</span>
                </c:when>
                <c:otherwise><span class="muted">—</span></c:otherwise>
              </c:choose>
            </td>
            <td>
              <div class="table-actions">
                <c:url var="detailUrl" value="/books/detail"><c:param name="callNumber" value="${b.callNumber}" /></c:url>
                <a class="btn btn-secondary btn-sm" href="${detailUrl}">Detail / Loan</a>
                <c:if test="${not b.available}">
                  <form action="${pageContext.request.contextPath}/books/return" method="POST">
                    <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}" />
                    <input type="hidden" name="callNumber" value="<c:out value='${b.callNumber}' />" />
                    <button type="submit" class="btn btn-sm">Return</button>
                  </form>
                </c:if>
                <c:if test="${sessionScope.currentUser.admin}">
                  <c:url var="editUrl" value="/books/edit"><c:param name="callNumber" value="${b.callNumber}" /></c:url>
                  <a class="btn btn-secondary btn-sm" href="${editUrl}">Edit</a>
                  <details class="confirm-box">
                    <summary class="btn btn-outline-danger btn-sm">Delete</summary>
                    <div class="confirm-popover">
                      <p>Delete book <strong><c:out value="${b.callNumber}" /></strong> and its entire loan history in cascade?</p>
                      <form action="${pageContext.request.contextPath}/books/delete" method="POST">
                        <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}" />
                        <input type="hidden" name="callNumber" value="<c:out value='${b.callNumber}' />" />
                        <button type="submit" class="btn btn-danger btn-sm">Confirm</button>
                      </form>
                    </div>
                  </details>
                </c:if>
              </div>
            </td>
          </tr>
        </c:forEach>
      </tbody>
    </table>
  </div>
</main>
<%@ include file="/WEB-INF/fragments/footer.jsp" %>
</body>
</html>
