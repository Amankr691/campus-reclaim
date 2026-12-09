<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Disputed Claims Queue" scope="request"/>
<jsp:include page="/WEB-INF/views/common/header.jsp"/>

<div class="page-header">
    <div>
        <h1>Disputed &amp; Under-Review Claims</h1>
        <p class="subtitle">Review conflicting or partially matched claims side by side against finder answers.</p>
    </div>
    <a class="btn btn-secondary" href="${pageContext.request.contextPath}/admin/dashboard">Back to Admin Dashboard</a>
</div>

<c:if test="${param.reviewed == '1'}">
    <div class="alert alert-success">Claim review decision recorded and logged to history.</div>
</c:if>

<div class="card">
    <c:choose>
        <c:when test="${empty claims}">
            <p class="subtitle">No disputed or conflicting claims currently require attention.</p>
        </c:when>
        <c:otherwise>
            <div class="table-wrap">
                <table>
                    <thead>
                    <tr>
                        <th>Claim ID</th>
                        <th>Found Item</th>
                        <th>Claimant</th>
                        <th>Attempt</th>
                        <th>Auto Score</th>
                        <th>Status</th>
                        <th>Action</th>
                    </tr>
                    </thead>
                    <tbody>
                    <c:forEach var="cl" items="${claims}">
                        <tr>
                            <td>#<c:out value="${cl.id}"/></td>
                            <td>
                                <strong><c:out value="${cl.foundItemTitle}"/></strong><br>
                                <span class="form-hint">
                                    <c:out value="${cl.foundItemCategory}"/> &bull;
                                    Item Status: <c:out value="${cl.foundItemStatus}"/>
                                </span>
                            </td>
                            <td>
                                <c:out value="${cl.claimantName}"/><br>
                                <span class="form-hint"><c:out value="${cl.claimantRollNo}"/></span>
                            </td>
                            <td>#<c:out value="${cl.attemptNumber}"/></td>
                            <td>
                                <c:out value="${cl.correctCount}"/> / <c:out value="${cl.totalQuestions}"/>
                                (<c:out value="${cl.verificationScore}"/>%)
                            </td>
                            <td><span class="badge badge-${cl.status}"><c:out value="${cl.status}"/></span></td>
                            <td>
                                <a class="btn btn-sm btn-primary"
                                   href="${pageContext.request.contextPath}/admin/claim-review?id=${cl.id}">
                                    Review Side-by-Side
                                </a>
                            </td>
                        </tr>
                    </c:forEach>
                    </tbody>
                </table>
            </div>
        </c:otherwise>
    </c:choose>
</div>

<jsp:include page="/WEB-INF/views/common/footer.jsp"/>
