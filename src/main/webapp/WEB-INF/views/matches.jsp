<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Suggested Matches" scope="request"/>
<jsp:include page="/WEB-INF/views/common/header.jsp"/>

<div class="page-header">
    <div>
        <h1>Suggested Matches</h1>
        <p class="subtitle">Found reports scoring 40/100 or higher, sorted by confidence.</p>
    </div>
    <a class="btn btn-secondary" href="${pageContext.request.contextPath}/my-reports">Back to My Reports</a>
</div>

<c:if test="${param.submitted == '1'}">
    <div class="alert alert-success">
        Lost report submitted! Smart matching ran automatically against all active found reports.
    </div>
</c:if>

<c:choose>
    <c:when test="${noLostItems}">
        <div class="card">
            <p class="subtitle">You have not reported any lost items yet.</p>
            <a class="btn btn-primary" style="margin-top: 0.75rem;"
               href="${pageContext.request.contextPath}/report-lost">Report Lost Item</a>
        </div>
    </c:when>
    <c:otherwise>
        <div class="card">
            <span class="badge badge-LOST">YOUR LOST REPORT</span>
            <h2 style="margin-top: 0.45rem;"><c:out value="${lostItem.title}"/></h2>
            <p class="subtitle">
                Category: <strong><c:out value="${lostItem.category}"/></strong> |
                Location: <strong><c:out value="${lostItem.location}"/></strong> |
                Date Lost: <strong><c:out value="${lostItem.itemDate}"/></strong> |
                Status: <span class="badge badge-${lostItem.status}"><c:out value="${lostItem.status}"/></span>
            </p>
            <p style="margin-top: 0.5rem;"><c:out value="${lostItem.description}"/></p>
        </div>

        <c:choose>
            <c:when test="${empty matches}">
                <div class="card">
                    <p class="subtitle">
                        No found items currently score &ge; 40 against this report. Check back later as new items are logged.
                    </p>
                </div>
            </c:when>
            <c:otherwise>
                <c:forEach var="m" items="${matches}">
                    <div class="card">
                        <div class="page-header" style="margin-bottom: 0.5rem;">
                            <div>
                                <span class="score-pill">Match Score: <c:out value="${m.totalScore}"/> / 100</span>
                                <span class="badge badge-${m.foundItem.status}" style="margin-left: 0.4rem;">
                                    <c:out value="${m.foundItem.status}"/>
                                </span>
                                <h3 style="margin-top: 0.5rem;">
                                    <a href="${pageContext.request.contextPath}/item-details?id=${m.foundItemId}">
                                        <c:out value="${m.foundItem.title}"/>
                                    </a>
                                </h3>
                            </div>
                            <div class="btn-group">
                                <a class="btn btn-sm btn-secondary"
                                   href="${pageContext.request.contextPath}/item-details?id=${m.foundItemId}">
                                    Details
                                </a>
                                <c:if test="${m.foundItem.userId != sessionScope.currentUser.id && !sessionScope.currentUser.admin}">
                                    <a class="btn btn-sm btn-accent"
                                       href="${pageContext.request.contextPath}/claim?itemId=${m.foundItemId}&lostId=${lostItem.id}">
                                        This is Mine
                                    </a>
                                </c:if>
                            </div>
                        </div>

                        <p class="subtitle">
                            Found at <strong><c:out value="${m.foundItem.location}"/></strong> on
                            <strong><c:out value="${m.foundItem.itemDate}"/></strong> |
                            Category: <strong><c:out value="${m.foundItem.category}"/></strong>
                        </p>
                        <p style="margin: 0.5rem 0;"><c:out value="${m.foundItem.description}"/></p>

                        <div class="breakdown-grid">
                            <div class="breakdown-item"><strong>Category:</strong> <c:out value="${m.categoryScore}"/> / 30</div>
                            <div class="breakdown-item"><strong>Location:</strong> <c:out value="${m.locationScore}"/> / 25</div>
                            <div class="breakdown-item"><strong>Text &amp; Keywords:</strong> <c:out value="${m.textScore}"/> / 30</div>
                            <div class="breakdown-item"><strong>Date Proximity:</strong> <c:out value="${m.dateScore}"/> / 15</div>
                        </div>
                        <p class="form-hint"><strong>Why matched:</strong> <c:out value="${m.explanation}"/></p>
                    </div>
                </c:forEach>
            </c:otherwise>
        </c:choose>
    </c:otherwise>
</c:choose>

<jsp:include page="/WEB-INF/views/common/footer.jsp"/>
