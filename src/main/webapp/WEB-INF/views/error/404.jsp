<%@ page contentType="text/html;charset=UTF-8" isErrorPage="true" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Page Not Found" scope="request"/>
<jsp:include page="/WEB-INF/views/common/header.jsp"/>

<div class="card form-card" style="text-align:center;">
    <h1>404 &mdash; Page Not Found</h1>
    <p class="subtitle" style="margin: 0.75rem 0 1.25rem;">
        The page you requested could not be found on the Campus Lost &amp; Found Portal.
    </p>
    <a class="btn btn-primary" href="${pageContext.request.contextPath}/home">Return Home</a>
</div>

<jsp:include page="/WEB-INF/views/common/footer.jsp"/>
