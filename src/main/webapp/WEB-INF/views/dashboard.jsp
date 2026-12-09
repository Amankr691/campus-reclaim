<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Student Dashboard" scope="request"/>
<jsp:include page="/WEB-INF/views/common/header.jsp"/>

<div class="page-header">
    <div>
        <h1>Welcome, <c:out value="${sessionScope.currentUser.name}"/></h1>
        <p class="subtitle">Roll No: <c:out value="${sessionScope.currentUser.rollNo}"/></p>
    </div>
    <div class="btn-group">
        <a class="btn btn-primary" href="${pageContext.request.contextPath}/report-lost">+ Report Lost Item</a>
        <a class="btn btn-accent" href="${pageContext.request.contextPath}/report-found">+ Report Found Item</a>
    </div>
</div>

<div class="grid-4" style="margin-bottom: 1.5rem;">
    <div class="stat-card">
        <div class="stat-value"><c:out value="${lostCount}"/></div>
        <div class="stat-label">My Lost Reports</div>
    </div>
    <div class="stat-card">
        <div class="stat-value"><c:out value="${foundCount}"/></div>
        <div class="stat-label">My Found Reports</div>
    </div>
    <div class="stat-card">
        <div class="stat-value"><c:out value="${matchedCount}"/></div>
        <div class="stat-label">Matched Lost Items</div>
    </div>
    <div class="stat-card">
        <div class="stat-value"><c:out value="${claimsCount}"/></div>
        <div class="stat-label">My Claims</div>
    </div>
</div>

<div class="grid-2">
    <div class="card">
        <div class="page-header" style="margin-bottom: 0.8rem;">
            <h2 class="card-title" style="margin-bottom: 0;">Recent Reports</h2>
            <a href="${pageContext.request.contextPath}/my-reports">View All</a>
        </div>
        <c:choose>
            <c:when test="${empty myItems}">
                <p class="subtitle">You have not submitted any reports yet.</p>
            </c:when>
            <c:otherwise>
                <div class="table-wrap">
                    <table>
                        <thead>
                        <tr>
                            <th>Type</th>
                            <th>Item</th>
                            <th>Status</th>
                            <th>Action</th>
                        </tr>
                        </thead>
                        <tbody>
                        <c:forEach var="item" items="${myItems}" end="4">
                            <tr>
                                <td><span class="badge badge-${item.type}"><c:out value="${item.type}"/></span></td>
                                <td>
                                    <a href="${pageContext.request.contextPath}/item-details?id=${item.id}">
                                        <c:out value="${item.title}"/>
                                    </a>
                                </td>
                                <td><span class="badge badge-${item.status}"><c:out value="${item.status}"/></span></td>
                                <td>
                                    <c:if test="${item.lost}">
                                        <a class="btn btn-sm btn-primary"
                                           href="${pageContext.request.contextPath}/matches?lostId=${item.id}">
                                            Matches
                                        </a>
                                    </c:if>
                                </td>
                            </tr>
                        </c:forEach>
                        </tbody>
                    </table>
                </div>
            </c:otherwise>
        </c:choose>
    </div>

    <div class="card">
        <div class="page-header" style="margin-bottom: 0.8rem;">
            <h2 class="card-title" style="margin-bottom: 0;">Recent Claims</h2>
            <a href="${pageContext.request.contextPath}/my-claims">View All</a>
        </div>
        <c:choose>
            <c:when test="${empty myClaims}">
                <p class="subtitle">You have not submitted any ownership claims yet.</p>
            </c:when>
            <c:otherwise>
                <div class="table-wrap">
                    <table>
                        <thead>
                        <tr>
                            <th>Found Item</th>
                            <th>Attempt</th>
                            <th>Status</th>
                        </tr>
                        </thead>
                        <tbody>
                        <c:forEach var="cl" items="${myClaims}" end="4">
                            <tr>
                                <td>
                                    <a href="${pageContext.request.contextPath}/item-details?id=${cl.foundItemId}">
                                        <c:out value="${cl.foundItemTitle}"/>
                                    </a>
                                </td>
                                <td>#<c:out value="${cl.attemptNumber}"/></td>
                                <td><span class="badge badge-${cl.status}"><c:out value="${cl.status}"/></span></td>
                            </tr>
                        </c:forEach>
                        </tbody>
                    </table>
                </div>
            </c:otherwise>
        </c:choose>
    </div>
</div>

<jsp:include page="/WEB-INF/views/common/footer.jsp"/>
