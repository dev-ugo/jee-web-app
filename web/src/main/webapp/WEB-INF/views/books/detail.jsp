<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html lang="en">
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1">
<link rel="stylesheet" href="${pageContext.request.contextPath}/assets/style.css">
<title><c:out value="${book.title}" /> · Library</title>
</head>
<body class="density-${viewDensity}">
<%@ include file="/WEB-INF/fragments/header.jsp" %>
<main class="page-content">
  <%@ include file="/WEB-INF/fragments/flash.jsp" %>

  <div class="page-header">
    <div>
      <p class="eyebrow">LIBRARY · <c:out value="${book.callNumber}" /></p>
      <h1><c:out value="${book.title}" /></h1>
    </div>
    <div class="page-actions">
      <a class="btn btn-secondary" href="${pageContext.request.contextPath}/books">← Catalog</a>
      <c:if test="${sessionScope.currentUser.admin}">
        <c:url var="editUrl" value="/books/edit"><c:param name="callNumber" value="${book.callNumber}" /></c:url>
        <a class="btn" href="${editUrl}">Edit (Cascade)</a>
      </c:if>
    </div>
  </div>

  <div class="two-col">
    <div class="panel">
      <h2>Book Details</h2>
      <dl class="detail-list">
        <div><dt>Call Number</dt><dd><c:out value="${book.callNumber}" /></dd></div>
        <div><dt>Author</dt><dd><c:out value="${not empty book.author ? book.author : 'Not specified'}" /></dd></div>
        <div>
          <dt>Availability</dt>
          <dd>
            <span class="badge ${book.available ? 'badge-success' : 'badge-warn'}">
              ${book.available ? 'Available' : 'Borrowed'}
            </span>
          </dd>
        </div>
        <c:if test="${not book.available}">
          <div>
            <dt>Borrowed By</dt>
            <dd>
              <c:url var="stUrl" value="/students/detail"><c:param name="number" value="${book.borrowerNumber}" /></c:url>
              <a href="${stUrl}"><c:out value="${not empty book.borrowerName ? book.borrowerName : book.borrowerNumber}" /></a>
            </dd>
          </div>
          <div><dt>Loan Date</dt><dd><c:out value="${book.loanDate}" /></dd></div>
        </c:if>
      </dl>
    </div>

    <div class="panel">
      <h2>Borrow / Return</h2>
      <c:choose>
        <c:when test="${book.available}">
          <p class="muted">This book is available. Assign it to a student (atomic anti-double-borrow protection active).</p>
          <form action="${pageContext.request.contextPath}/books/borrow" method="POST">
            <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}" />
            <input type="hidden" name="callNumber" value="<c:out value='${book.callNumber}' />" />
            <div class="field">
              <label for="studentNumber">Borrowing Student *</label>
              <select id="studentNumber" name="studentNumber" required>
                <option value="">Select a student...</option>
                <c:forEach items="${students}" var="st">
                  <option value="<c:out value='${st.number}' />">
                    <c:out value="${st.number}" /> — <c:out value="${st.name}" />
                  </option>
                </c:forEach>
              </select>
            </div>
            <div class="field">
              <label for="loanDate">Loan Date</label>
              <input type="date" id="loanDate" name="loanDate" value="<c:out value='${today}' />" />
            </div>
            <button type="submit" class="btn">Record Loan</button>
          </form>
        </c:when>
        <c:otherwise>
          <div class="alert alert-warn">
            This book is currently checked out and cannot be borrowed by another student until it is returned.
          </div>
          <form action="${pageContext.request.contextPath}/books/return" method="POST">
            <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}" />
            <input type="hidden" name="callNumber" value="<c:out value='${book.callNumber}' />" />
            <button type="submit" class="btn">Record Return</button>
          </form>
        </c:otherwise>
      </c:choose>
    </div>
  </div>

  <div class="panel">
    <h2>Loan History (<c:out value="${fn:length(history)}" />)</h2>
    <c:choose>
      <c:when test="${empty history}">
        <p class="muted mb-0">No loan history recorded for this book yet.</p>
      </c:when>
      <c:otherwise>
        <div class="table-wrap mb-0">
          <table class="data-table">
            <thead><tr><th>Student</th><th>Borrowed At</th><th>Returned At</th><th>Status</th></tr></thead>
            <tbody>
              <c:forEach items="${history}" var="h">
                <tr>
                  <td>
                    <c:choose>
                      <c:when test="${not empty h.studentNumber}">
                        <c:url var="stUrl" value="/students/detail"><c:param name="number" value="${h.studentNumber}" /></c:url>
                        <a href="${stUrl}"><c:out value="${not empty h.studentNameSnapshot ? h.studentNameSnapshot : h.studentNumber}" /></a>
                        (<c:out value="${h.studentNumber}" />)
                      </c:when>
                      <c:otherwise>
                        <c:out value="${h.studentNameSnapshot}" /> <span class="muted">(deleted student)</span>
                      </c:otherwise>
                    </c:choose>
                  </td>
                  <td><c:out value="${h.borrowedAt}" /></td>
                  <td><c:out value="${not empty h.returnedAt ? h.returnedAt : '—'}" /></td>
                  <td>
                    <span class="badge ${h.active ? 'badge-warn' : 'badge-success'}">
                      ${h.active ? 'Active' : 'Returned'}
                    </span>
                  </td>
                </tr>
              </c:forEach>
            </tbody>
          </table>
        </div>
      </c:otherwise>
    </c:choose>
  </div>
</main>
<%@ include file="/WEB-INF/fragments/footer.jsp" %>
</body>
</html>
