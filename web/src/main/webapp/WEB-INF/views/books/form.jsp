<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html lang="en">
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1">
<link rel="stylesheet" href="${pageContext.request.contextPath}/assets/style.css">
<title>${editMode ? 'Edit Book' : 'Add Book'} · School</title>
</head>
<body class="density-${viewDensity}">
<%@ include file="/WEB-INF/fragments/header.jsp" %>
<main class="page-content">
  <div class="panel panel-narrow">
    <p class="eyebrow">LIBRARY · ${editMode ? 'EDIT & CASCADE' : 'CREATE'}</p>
    <h1>${editMode ? 'Edit Book ' : 'Add Book'}<c:if test="${editMode}"><c:out value="${originalCallNumber}" /></c:if></h1>

    <c:if test="${editMode}">
      <div class="alert alert-info">
        <strong>Cascade active:</strong> changing the book call number automatically updates its entire loan history (<code>ON UPDATE CASCADE</code>).
      </div>
    </c:if>

    <c:if test="${not empty errorMessage}">
      <div class="alert alert-error"><c:out value="${errorMessage}" /></div>
    </c:if>

    <form action="${pageContext.request.contextPath}${editMode ? '/books/edit' : '/books/new'}" method="POST">
      <input type="hidden" name="csrfToken" value="${sessionScope.csrfToken}" />
      <c:if test="${editMode}">
        <input type="hidden" name="originalCallNumber" value="<c:out value='${originalCallNumber}' />" />
      </c:if>

      <div class="field">
        <label for="callNumber">Call Number *</label>
        <input type="text" id="callNumber" name="callNumber" required maxlength="100"
               placeholder="e.g. CS-003" value="<c:out value='${not empty formCallNumber ? formCallNumber : book.callNumber}' />" />
      </div>

      <div class="field">
        <label for="title">Title *</label>
        <input type="text" id="title" name="title" required maxlength="255"
               placeholder="e.g. Effective Java" value="<c:out value='${not empty formTitle ? formTitle : book.title}' />" />
      </div>

      <div class="field">
        <label for="author">Author</label>
        <input type="text" id="author" name="author" maxlength="255"
               placeholder="e.g. Joshua Bloch" value="<c:out value='${not empty formAuthor ? formAuthor : book.author}' />" />
      </div>

      <div class="page-actions">
        <button type="submit" class="btn">${editMode ? 'Save Changes' : 'Add to Catalog'}</button>
        <a class="btn btn-secondary" href="${pageContext.request.contextPath}/books">Cancel</a>
      </div>
    </form>
  </div>
</main>
<%@ include file="/WEB-INF/fragments/footer.jsp" %>
</body>
</html>
