<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="History & Audit Log" scope="request"/>
<jsp:include page="/WEB-INF/views/common/header.jsp"/>

<div class="page-header">
    <div>
        <h1>Item History &amp; Audit Log</h1>
        <p class="subtitle">
            <c:choose>
                <c:when test="${sessionScope.currentUser.admin}">
                    Complete campus archive of RETURNED and UNCLAIMED items plus all claim actions.
                </c:when>
                <c:otherwise>
                    Your returned/unclaimed item history and claim activity log.
                </c:otherwise>
            </c:choose>
        </p>
    </div>
</div>

<div class="card">
    <form method="get" action="${pageContext.request.contextPath}/history" class="filter-bar">
        <div class="form-group">
            <label for="status">Status</label>
            <select class="form-control" id="status" name="status">
                <option value="">RETURNED &amp; UNCLAIMED</option>
                <option value="RETURNED" ${status == 'RETURNED' ? 'selected' : ''}>RETURNED</option>
                <option value="UNCLAIMED" ${status == 'UNCLAIMED' ? 'selected' : ''}>UNCLAIMED</option>
            </select>
        </div>
        <div class="form-group">
            <label for="category">Category</label>
            <select class="form-control" id="category" name="category">
                <option value="">All Categories</option>
                <c:forEach var="cat" items="${categories}">
                    <option value="<c:out value='${cat}'/>" ${category == cat ? 'selected' : ''}>
                        <c:out value="${cat}"/>
                    </option>
                </c:forEach>
            </select>
        </div>
        <div class="form-group">
            <label for="fromDate">From Date</label>
            <input class="form-control" type="date" id="fromDate" name="fromDate" value="<c:out value='${fromDate}'/>">
        </div>
        <div class="form-group">
            <label for="toDate">To Date</label>
            <input class="form-control" type="date" id="toDate" name="toDate" value="<c:out value='${toDate}'/>">
        </div>
        <div class="form-group">
            <label for="search">Search</label>
            <input class="form-control" type="text" id="search" name="search"
                   value="<c:out value='${search}'/>" placeholder="Title, location, action...">
        </div>
        <button type="submit" class="btn btn-primary">Apply Filters</button>
        <a class="btn btn-secondary" href="${pageContext.request.contextPath}/history">Reset</a>
    </form>

    <h2 class="card-title">Archived Items (Returned &amp; Unclaimed)</h2>
    <c:choose>
        <c:when test="${empty historyItems}">
            <p class="subtitle">No archived items match the selected filters.</p>
        </c:when>
        <c:otherwise>
            <div class="table-wrap">
                <table>
                    <thead>
                    <tr>
                        <th>Item</th>
                        <th>Category</th>
                        <th>Location</th>
                        <th>Found Date</th>
                        <th>Status</th>
                        <th>Handover Details</th>
                    </tr>
                    </thead>
                    <tbody>
                    <c:forEach var="hi" items="${historyItems}">
                        <tr>
                            <td>
                                <a href="${pageContext.request.contextPath}/item-details?id=${hi.id}">
                                    <strong><c:out value="${hi.title}"/></strong>
                                </a>
                            </td>
                            <td><c:out value="${hi.category}"/></td>
                            <td><c:out value="${hi.location}"/></td>
                            <td><c:out value="${hi.itemDate}"/></td>
                            <td><span class="badge badge-${hi.status}"><c:out value="${hi.status}"/></span></td>
                            <td>
                                <c:choose>
                                    <c:when test="${not empty hi.handedOverTo}">
                                        Handed to <strong><c:out value="${hi.handedOverTo}"/></strong>
                                    </c:when>
                                    <c:otherwise>
                                        <span class="form-hint">&mdash;</span>
                                    </c:otherwise>
                                </c:choose>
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
    <h2 class="card-title">Claim &amp; Item Audit Log</h2>
    <c:choose>
        <c:when test="${empty auditLogs}">
            <p class="subtitle">No audit log entries match the selected filters.</p>
        </c:when>
        <c:otherwise>
            <div class="table-wrap">
                <table>
                    <thead>
                    <tr>
                        <th>When</th>
                        <th>Action</th>
                        <th>Item</th>
                        <th>Actor</th>
                        <th>Details</th>
                    </tr>
                    </thead>
                    <tbody>
                    <c:forEach var="log" items="${auditLogs}">
                        <tr>
                            <td><c:out value="${log.createdAt}"/></td>
                            <td><strong><c:out value="${log.action}"/></strong></td>
                            <td>
                                <c:choose>
                                    <c:when test="${not empty log.itemTitle}">
                                        <c:out value="${log.itemTitle}"/>
                                    </c:when>
                                    <c:otherwise>&mdash;</c:otherwise>
                                </c:choose>
                            </td>
                            <td><c:out value="${log.actorName != null ? log.actorName : 'System'}"/></td>
                            <td><c:out value="${log.details}"/></td>
                        </tr>
                    </c:forEach>
                    </tbody>
                </table>
            </div>
        </c:otherwise>
    </c:choose>
</div>

<jsp:include page="/WEB-INF/views/common/footer.jsp"/>
