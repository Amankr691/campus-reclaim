<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="My Reports" scope="request"/>
<jsp:include page="/WEB-INF/views/common/header.jsp"/>

<div class="page-header">
    <div>
        <h1>My Reports</h1>
        <p class="subtitle">Track, inspect matches, edit, or close your submitted lost and found reports.</p>
    </div>
    <div class="btn-group">
        <a class="btn btn-primary" href="${pageContext.request.contextPath}/report-lost">+ Report Lost</a>
        <a class="btn btn-accent" href="${pageContext.request.contextPath}/report-found">+ Report Found</a>
    </div>
</div>

<c:if test="${param.foundCreated == '1'}">
    <div class="alert alert-success">Found item report submitted with hidden verification questions.</div>
</c:if>
<c:if test="${param.deleted == '1'}">
    <div class="alert alert-info">Report deleted.</div>
</c:if>
<c:if test="${param.closed == '1'}">
    <div class="alert alert-info">Lost report marked as closed.</div>
</c:if>

<div class="card">
    <c:choose>
        <c:when test="${empty items}">
            <p class="subtitle">You have not submitted any lost or found reports yet.</p>
        </c:when>
        <c:otherwise>
            <div class="table-wrap">
                <table>
                    <thead>
                    <tr>
                        <th>Type</th>
                        <th>Title</th>
                        <th>Category</th>
                        <th>Location</th>
                        <th>Date</th>
                        <th>Status</th>
                        <th>Actions</th>
                    </tr>
                    </thead>
                    <tbody>
                    <c:forEach var="item" items="${items}">
                        <tr>
                            <td><span class="badge badge-${item.type}"><c:out value="${item.type}"/></span></td>
                            <td>
                                <a href="${pageContext.request.contextPath}/item-details?id=${item.id}">
                                    <strong><c:out value="${item.title}"/></strong>
                                </a>
                            </td>
                            <td><c:out value="${item.category}"/></td>
                            <td><c:out value="${item.location}"/></td>
                            <td><c:out value="${item.itemDate}"/></td>
                            <td><span class="badge badge-${item.status}"><c:out value="${item.status}"/></span></td>
                            <td>
                                <div class="btn-group">
                                    <c:if test="${item.lost}">
                                        <a class="btn btn-sm btn-primary"
                                           href="${pageContext.request.contextPath}/matches?lostId=${item.id}">
                                            Matches
                                        </a>
                                    </c:if>
                                    <a class="btn btn-sm btn-secondary"
                                       href="${pageContext.request.contextPath}/item-details?id=${item.id}&edit=1">
                                        Edit
                                    </a>
                                    <c:if test="${item.lost && item.status != 'CLOSED'}">
                                        <form method="post" action="${pageContext.request.contextPath}/my-reports" style="display:inline;">
                                            <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                                            <input type="hidden" name="action" value="close">
                                            <input type="hidden" name="itemId" value="${item.id}">
                                            <button type="submit" class="btn btn-sm btn-secondary">Close</button>
                                        </form>
                                    </c:if>
                                    <form method="post" action="${pageContext.request.contextPath}/my-reports" style="display:inline;">
                                        <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                                        <input type="hidden" name="action" value="delete">
                                        <input type="hidden" name="itemId" value="${item.id}">
                                        <button type="submit" class="btn btn-sm btn-danger"
                                                onclick="return confirm('Delete this report?');">Delete</button>
                                    </form>
                                </div>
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
