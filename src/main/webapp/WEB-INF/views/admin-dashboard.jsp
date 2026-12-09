<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Admin Dashboard" scope="request"/>
<jsp:include page="/WEB-INF/views/common/header.jsp"/>

<div class="page-header">
    <div>
        <h1>Admin Dashboard</h1>
        <p class="subtitle">Manage campus items, resolve disputed claims, record handovers, and archive stale items.</p>
    </div>
    <div class="btn-group">
        <a class="btn btn-primary" href="${pageContext.request.contextPath}/admin/disputed-claims">
            Disputed Claims Queue (<c:out value="${counts.disputedClaims != null ? counts.disputedClaims : 0}"/>)
        </a>
        <form method="post" action="${pageContext.request.contextPath}/admin/dashboard" style="display:inline;">
            <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
            <input type="hidden" name="action" value="archiveStale">
            <button type="submit" class="btn btn-secondary"
                    onclick="return confirm('Archive all AVAILABLE found items older than 30 days as UNCLAIMED?');">
                Archive Stale Items (&gt;30d)
            </button>
        </form>
    </div>
</div>

<c:if test="${param.returned == '1'}">
    <div class="alert alert-success">Item marked as RETURNED and recorded in history.</div>
</c:if>
<c:if test="${not empty param.archived}">
    <div class="alert alert-info">Archived <c:out value="${param.archived}"/> stale found item(s) as UNCLAIMED.</div>
</c:if>
<c:if test="${param.deleted == '1'}">
    <div class="alert alert-info">Item report removed by admin.</div>
</c:if>
<c:if test="${param.error == 'handover'}">
    <div class="alert alert-error">Please enter the recipient name/roll number when marking an item returned.</div>
</c:if>

<div class="grid-3" style="margin-bottom: 1.5rem;">
    <div class="stat-card">
        <div class="stat-value"><c:out value="${counts.lost != null ? counts.lost : 0}"/></div>
        <div class="stat-label">Lost Reports</div>
    </div>
    <div class="stat-card">
        <div class="stat-value"><c:out value="${counts.found != null ? counts.found : 0}"/></div>
        <div class="stat-label">Found Reports</div>
    </div>
    <div class="stat-card">
        <div class="stat-value"><c:out value="${counts.pendingClaims != null ? counts.pendingClaims : 0}"/></div>
        <div class="stat-label">Pending Handover Claims</div>
    </div>
    <div class="stat-card">
        <div class="stat-value"><c:out value="${counts.disputedClaims != null ? counts.disputedClaims : 0}"/></div>
        <div class="stat-label">Disputed Claims</div>
    </div>
    <div class="stat-card">
        <div class="stat-value"><c:out value="${counts.returned != null ? counts.returned : 0}"/></div>
        <div class="stat-label">Returned Items</div>
    </div>
    <div class="stat-card">
        <div class="stat-value"><c:out value="${counts.unclaimed != null ? counts.unclaimed : 0}"/></div>
        <div class="stat-label">Unclaimed Items</div>
    </div>
</div>

<div class="card">
    <form method="get" action="${pageContext.request.contextPath}/admin/dashboard" class="filter-bar">
        <div class="form-group">
            <label for="type">Type</label>
            <select class="form-control" id="type" name="type">
                <option value="">All Types</option>
                <option value="LOST" ${typeFilter == 'LOST' ? 'selected' : ''}>LOST</option>
                <option value="FOUND" ${typeFilter == 'FOUND' ? 'selected' : ''}>FOUND</option>
            </select>
        </div>
        <div class="form-group">
            <label for="status">Status</label>
            <select class="form-control" id="status" name="status">
                <option value="">All Statuses</option>
                <option value="OPEN" ${statusFilter == 'OPEN' ? 'selected' : ''}>OPEN</option>
                <option value="MATCHED" ${statusFilter == 'MATCHED' ? 'selected' : ''}>MATCHED</option>
                <option value="AVAILABLE" ${statusFilter == 'AVAILABLE' ? 'selected' : ''}>AVAILABLE</option>
                <option value="CLAIM_PENDING" ${statusFilter == 'CLAIM_PENDING' ? 'selected' : ''}>CLAIM_PENDING</option>
                <option value="UNDER_REVIEW" ${statusFilter == 'UNDER_REVIEW' ? 'selected' : ''}>UNDER_REVIEW</option>
                <option value="RETURNED" ${statusFilter == 'RETURNED' ? 'selected' : ''}>RETURNED</option>
                <option value="UNCLAIMED" ${statusFilter == 'UNCLAIMED' ? 'selected' : ''}>UNCLAIMED</option>
            </select>
        </div>
        <button type="submit" class="btn btn-primary">Filter</button>
        <a class="btn btn-secondary" href="${pageContext.request.contextPath}/admin/dashboard">Reset</a>
    </form>

    <div class="table-wrap">
        <table>
            <thead>
            <tr>
                <th>ID</th>
                <th>Type</th>
                <th>Title &amp; Reporter</th>
                <th>Location &amp; Date</th>
                <th>Status</th>
                <th>Admin Actions</th>
            </tr>
            </thead>
            <tbody>
            <c:forEach var="item" items="${items}">
                <tr>
                    <td>#<c:out value="${item.id}"/></td>
                    <td><span class="badge badge-${item.type}"><c:out value="${item.type}"/></span></td>
                    <td>
                        <a href="${pageContext.request.contextPath}/item-details?id=${item.id}">
                            <strong><c:out value="${item.title}"/></strong>
                        </a><br>
                        <span class="form-hint">
                            <c:out value="${item.category}"/> &bull;
                            By <c:out value="${item.reporterName}"/> (<c:out value="${item.reporterRollNo}"/>)
                        </span>
                    </td>
                    <td>
                        <c:out value="${item.location}"/><br>
                        <span class="form-hint"><c:out value="${item.itemDate}"/></span>
                    </td>
                    <td><span class="badge badge-${item.status}"><c:out value="${item.status}"/></span></td>
                    <td>
                        <c:if test="${item.found && item.status != 'RETURNED' && item.status != 'UNCLAIMED'}">
                            <form method="post" action="${pageContext.request.contextPath}/admin/dashboard"
                                  style="display:flex; gap:0.35rem; margin-bottom:0.4rem; flex-wrap:wrap;">
                                <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                                <input type="hidden" name="action" value="markReturned">
                                <input type="hidden" name="itemId" value="${item.id}">
                                <input class="form-control" style="max-width:165px; padding:0.28rem 0.5rem;"
                                       type="text" name="handedOverTo" required placeholder="Handed over to...">
                                <button type="submit" class="btn btn-sm btn-accent">Mark Returned</button>
                            </form>
                        </c:if>
                        <form method="post" action="${pageContext.request.contextPath}/admin/dashboard" style="display:inline;">
                            <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                            <input type="hidden" name="action" value="deleteItem">
                            <input type="hidden" name="itemId" value="${item.id}">
                            <button type="submit" class="btn btn-sm btn-danger"
                                    onclick="return confirm('Delete item #${item.id}?');">Delete</button>
                        </form>
                    </td>
                </tr>
            </c:forEach>
            </tbody>
        </table>
    </div>
</div>

<jsp:include page="/WEB-INF/views/common/footer.jsp"/>
