<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Home" scope="request"/>
<jsp:include page="/WEB-INF/views/common/header.jsp"/>

<section class="hero">
    <h1>Smart Lost and Found System for Campus</h1>
    <p>
        Report lost or found belongings across campus, get instant explainable match suggestions,
        and verify true ownership with private finder verification questions.
    </p>
    <div class="btn-group">
        <c:choose>
            <c:when test="${not empty sessionScope.currentUser}">
                <a class="btn btn-primary" href="${pageContext.request.contextPath}/report-lost">Report Lost Item</a>
                <a class="btn btn-accent" href="${pageContext.request.contextPath}/report-found">Report Found Item</a>
                <a class="btn btn-secondary" href="${pageContext.request.contextPath}/dashboard">Go to Dashboard</a>
            </c:when>
            <c:otherwise>
                <a class="btn btn-primary" href="${pageContext.request.contextPath}/login">Student / Admin Login</a>
                <a class="btn btn-secondary" href="${pageContext.request.contextPath}/register">Create Student Account</a>
            </c:otherwise>
        </c:choose>
    </div>
</section>

<div class="grid-4" style="margin-bottom: 1.5rem;">
    <div class="stat-card">
        <div class="stat-value"><c:out value="${counts.lost != null ? counts.lost : 0}"/></div>
        <div class="stat-label">Lost Reports</div>
    </div>
    <div class="stat-card">
        <div class="stat-value"><c:out value="${counts.found != null ? counts.found : 0}"/></div>
        <div class="stat-label">Found Reports</div>
    </div>
    <div class="stat-card">
        <div class="stat-value"><c:out value="${counts.available != null ? counts.available : 0}"/></div>
        <div class="stat-label">Available Found Items</div>
    </div>
    <div class="stat-card">
        <div class="stat-value"><c:out value="${counts.returned != null ? counts.returned : 0}"/></div>
        <div class="stat-label">Returned to Owners</div>
    </div>
</div>

<div class="grid-3">
    <div class="card">
        <h3 class="card-title">1. Report Lost or Found</h3>
        <p class="subtitle">
            Submit structured item details with campus location and optional photo. Found item reports
            include 2&ndash;3 private verification questions only the real owner can answer.
        </p>
    </div>
    <div class="card">
        <h3 class="card-title">2. Explainable Smart Matching</h3>
        <p class="subtitle">
            Our rule-based scorer evaluates category (30), campus zone proximity (25), keywords &amp; text
            similarity (30), and date proximity (15) to surface top matches &ge; 40%.
        </p>
    </div>
    <div class="card">
        <h3 class="card-title">3. Safe Ownership Verification</h3>
        <p class="subtitle">
            Claimants answer hidden questions (max 2 attempts). Exact or typo-tolerant matches are
            approved for pickup; conflicts or mismatches go to the Admin dispute queue.
        </p>
    </div>
</div>

<jsp:include page="/WEB-INF/views/common/footer.jsp"/>
