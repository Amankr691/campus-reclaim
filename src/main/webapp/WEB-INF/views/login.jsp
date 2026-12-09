<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Login" scope="request"/>
<jsp:include page="/WEB-INF/views/common/header.jsp"/>

<div class="card form-card" style="max-width: 460px;">
    <h1>Sign In</h1>
    <p class="subtitle" style="margin-bottom: 1.2rem;">Access your Campus Lost &amp; Found account.</p>

    <c:if test="${param.registered == '1'}">
        <div class="alert alert-success">Registration successful. Please sign in.</div>
    </c:if>
    <c:if test="${param.logout == '1'}">
        <div class="alert alert-info">You have been logged out.</div>
    </c:if>
    <c:if test="${param.auth == 'required'}">
        <div class="alert alert-warning">Please sign in to access that page.</div>
    </c:if>
    <c:if test="${not empty error}">
        <div class="alert alert-error"><c:out value="${error}"/></div>
    </c:if>

    <form method="post" action="${pageContext.request.contextPath}/login">
        <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">

        <div class="form-group">
            <label for="email">College Email</label>
            <input class="form-control" type="email" id="email" name="email" required
                   value="<c:out value='${email}'/>" placeholder="aarav.mehta@campus.edu">
        </div>

        <div class="form-group">
            <label for="password">Password</label>
            <input class="form-control" type="password" id="password" name="password" required>
        </div>

        <div class="btn-group">
            <button type="submit" class="btn btn-primary">Login</button>
            <a class="btn btn-secondary" href="${pageContext.request.contextPath}/register">Register</a>
        </div>
    </form>
</div>

<jsp:include page="/WEB-INF/views/common/footer.jsp"/>
