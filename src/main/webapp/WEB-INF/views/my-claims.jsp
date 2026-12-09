<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="My Claims" scope="request"/>
<jsp:include page="/WEB-INF/views/common/header.jsp"/>

<div class="page-header">
    <div>
        <h1>My Ownership Claims</h1>
        <p class="subtitle">Track verification results, pickup instructions, and admin decisions.</p>
    </div>
    <a class="btn btn-secondary" href="${pageContext.request.contextPath}/dashboard">Back to Dashboard</a>
</div>

<c:if test="${param.submitted == 'APPROVED_PENDING_HANDOVER'}">
    <div class="alert alert-success">
        Verification passed! Your claim is approved for handover. Check the pickup location below.
    </div>
</c:if>
<c:if test="${param.submitted == 'DISPUTED'}">
    <div class="alert alert-warning">
        Your answers did not fully match. Your claim has been routed to the Campus Admin review queue.
    </div>
</c:if>

<c:choose>
    <c:when test="${empty claims}">
        <div class="card">
            <p class="subtitle">You have not submitted any ownership claims yet.</p>
        </div>
    </c:when>
    <c:otherwise>
        <c:forEach var="cl" items="${claims}">
            <div class="card">
                <div class="page-header" style="margin-bottom: 0.45rem;">
                    <div>
                        <h3 style="margin-bottom: 0.25rem;">
                            <a href="${pageContext.request.contextPath}/item-details?id=${cl.foundItemId}">
                                <c:out value="${cl.foundItemTitle}"/>
                            </a>
                        </h3>
                        <p class="subtitle">
                            Category: <c:out value="${cl.foundItemCategory}"/> |
                            Found at: <c:out value="${cl.foundItemLocation}"/> |
                            Attempt #<c:out value="${cl.attemptNumber}"/> |
                            Score: <c:out value="${cl.correctCount}"/>/<c:out value="${cl.totalQuestions}"/>
                            (<c:out value="${cl.verificationScore}"/>%)
                        </p>
                    </div>
                    <span class="badge badge-${cl.status}"><c:out value="${cl.status}"/></span>
                </div>

                <c:if test="${cl.status == 'APPROVED_PENDING_HANDOVER' || cl.status == 'APPROVED'}">
                    <div class="alert alert-success" style="margin-top: 0.75rem; margin-bottom: 0;">
                        <strong>Pickup Location:</strong> <c:out value="${cl.foundItemKeptAt}"/>.
                        Please bring your student ID card for physical handover verification.
                    </div>
                </c:if>

                <c:if test="${cl.status == 'DISPUTED'}">
                    <div class="alert alert-warning" style="margin-top: 0.75rem; margin-bottom: 0;">
                        Pending Administrator review.
                        <c:if test="${cl.attemptNumber < 2}">
                            You still have 1 remaining attempt if needed:
                            <a href="${pageContext.request.contextPath}/claim?itemId=${cl.foundItemId}">Try Again</a>
                        </c:if>
                    </div>
                </c:if>

                <c:if test="${not empty cl.adminRemark}">
                    <p style="margin-top: 0.65rem;">
                        <strong>Admin Remark:</strong> <c:out value="${cl.adminRemark}"/>
                    </p>
                </c:if>
            </div>
        </c:forEach>
    </c:otherwise>
</c:choose>

<jsp:include page="/WEB-INF/views/common/footer.jsp"/>
