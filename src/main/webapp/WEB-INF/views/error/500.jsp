<%@ page contentType="text/html;charset=UTF-8" isErrorPage="true" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Server Error" scope="request"/>
<jsp:include page="/WEB-INF/views/common/header.jsp"/>

<div class="card form-card" style="text-align:center;">
    <h1>500 &mdash; Something Went Wrong</h1>
    <p class="subtitle" style="margin: 0.75rem 0 1.25rem;">
        An unexpected error occurred while processing your request. Please try again or contact the campus administrator.
    </p>
    <a class="btn btn-primary" href="${pageContext.request.contextPath}/home">Return Home</a>
</div>

<jsp:include page="/WEB-INF/views/common/footer.jsp"/>
