<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Item Details" scope="request"/>
<jsp:include page="/WEB-INF/views/common/header.jsp"/>

<div class="page-header">
    <div>
        <h1><c:out value="${item.title}"/></h1>
        <div style="margin-top: 0.35rem;">
            <span class="badge badge-${item.type}"><c:out value="${item.type}"/></span>
            <span class="badge badge-${item.status}"><c:out value="${item.status}"/></span>
        </div>
    </div>
    <div class="btn-group">
        <c:if test="${item.lost && canManage}">
            <a class="btn btn-primary" href="${pageContext.request.contextPath}/matches?lostId=${item.id}">
                View Suggested Matches
            </a>
        </c:if>
        <c:if test="${item.found && item.userId != sessionScope.currentUser.id && !sessionScope.currentUser.admin && item.status != 'RETURNED' && item.status != 'UNCLAIMED'}">
            <a class="btn btn-accent" href="${pageContext.request.contextPath}/claim?itemId=${item.id}">
                This is Mine (Claim Item)
            </a>
        </c:if>
        <c:if test="${canManage && !editMode}">
            <a class="btn btn-secondary" href="${pageContext.request.contextPath}/item-details?id=${item.id}&edit=1">
                Edit Report
            </a>
        </c:if>
    </div>
</div>

<c:if test="${param.updated == '1'}">
    <div class="alert alert-success">Report updated and matches refreshed.</div>
</c:if>

<c:if test="${not empty errors}">
    <div class="alert alert-error">
        <ul style="margin-left: 1.2rem;">
            <c:forEach var="err" items="${errors}">
                <li><c:out value="${err}"/></li>
            </c:forEach>
        </ul>
    </div>
</c:if>

<c:choose>
    <c:when test="${editMode}">
        <div class="card form-card">
            <h2 class="card-title">Edit Report</h2>
            <form method="post" action="${pageContext.request.contextPath}/item-details">
                <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                <input type="hidden" name="id" value="${item.id}">

                <div class="form-group">
                    <label for="title">Title</label>
                    <input class="form-control" type="text" id="title" name="title" required
                           value="<c:out value='${item.title}'/>">
                </div>

                <div class="grid-2">
                    <div class="form-group">
                        <label for="category">Category</label>
                        <select class="form-control" id="category" name="category" required>
                            <c:forEach var="cat" items="${categories}">
                                <option value="<c:out value='${cat}'/>" ${item.category == cat ? 'selected' : ''}>
                                    <c:out value="${cat}"/>
                                </option>
                            </c:forEach>
                        </select>
                    </div>
                    <div class="form-group">
                        <label for="location">Location</label>
                        <select class="form-control" id="location" name="location" required>
                            <c:forEach var="loc" items="${locations}">
                                <option value="<c:out value='${loc}'/>" ${item.location == loc ? 'selected' : ''}>
                                    <c:out value="${loc}"/>
                                </option>
                            </c:forEach>
                        </select>
                    </div>
                </div>

                <div class="grid-2">
                    <div class="form-group">
                        <label for="itemDate">Date</label>
                        <input class="form-control" type="date" id="itemDate" name="itemDate" required
                               value="<c:out value='${item.itemDate}'/>">
                    </div>
                    <c:if test="${item.found}">
                        <div class="form-group">
                            <label for="keptAt">Currently Kept At</label>
                            <input class="form-control" type="text" id="keptAt" name="keptAt" required
                                   value="<c:out value='${item.keptAt}'/>">
                        </div>
                    </c:if>
                </div>

                <div class="form-group">
                    <label for="description">Description</label>
                    <textarea class="form-control" id="description" name="description" required><c:out value="${item.description}"/></textarea>
                </div>

                <div class="btn-group">
                    <button type="submit" class="btn btn-primary">Save Changes</button>
                    <a class="btn btn-secondary" href="${pageContext.request.contextPath}/item-details?id=${item.id}">Cancel</a>
                </div>
            </form>
        </div>
    </c:when>
    <c:otherwise>
        <div class="card">
            <div class="grid-2">
                <div>
                    <p><strong>Category:</strong> <c:out value="${item.category}"/></p>
                    <p><strong>Location:</strong> <c:out value="${item.location}"/></p>
                    <p><strong>Date:</strong> <c:out value="${item.itemDate}"/></p>
                    <c:if test="${item.found && canManage}">
                        <p><strong>Currently Kept At:</strong> <c:out value="${item.keptAt}"/></p>
                    </c:if>
                    <p><strong>Reported By:</strong> <c:out value="${item.reporterName}"/> (<c:out value="${item.reporterRollNo}"/>)</p>
                    <c:if test="${not empty item.handedOverTo}">
                        <p><strong>Handed Over To:</strong> <c:out value="${item.handedOverTo}"/></p>
                    </c:if>
                </div>
                <div>
                    <p><strong>Description:</strong></p>
                    <p style="margin-top: 0.35rem;"><c:out value="${item.description}"/></p>
                    <c:if test="${not empty item.imagePath}">
                        <img class="item-thumb" src="${pageContext.request.contextPath}/${item.imagePath}" alt="Item photo">
                    </c:if>
                </div>
            </div>
        </div>

        <c:if test="${item.found && not empty questions}">
            <div class="card">
                <h2 class="card-title">Verification Questions Required for Claim</h2>
                <p class="subtitle" style="margin-bottom: 0.75rem;">
                    Answers are strictly hidden. Claimants must answer these questions to verify ownership.
                </p>
                <ol style="margin-left: 1.3rem;">
                    <c:forEach var="q" items="${questions}">
                        <li style="margin-bottom: 0.4rem;"><c:out value="${q.questionText}"/></li>
                    </c:forEach>
                </ol>
            </div>
        </c:if>
    </c:otherwise>
</c:choose>

<jsp:include page="/WEB-INF/views/common/footer.jsp"/>
