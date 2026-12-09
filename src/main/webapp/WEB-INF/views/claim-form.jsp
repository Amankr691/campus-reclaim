<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Verify Ownership" scope="request"/>
<jsp:include page="/WEB-INF/views/common/header.jsp"/>

<div class="card form-card">
    <h1>Verify Ownership</h1>
    <p class="subtitle" style="margin-bottom: 1rem;">
        Answer the finder's private verification questions to claim
        <strong><c:out value="${foundItem.title}"/></strong>.
    </p>

    <div class="alert alert-info">
        Attempts used: <strong><c:out value="${attemptsUsed}"/> / 2</strong>
        (Remaining: <strong><c:out value="${attemptsRemaining}"/></strong>).
        Pickup location is revealed only after verification succeeds.
    </div>

    <c:if test="${not empty error}">
        <div class="alert alert-error"><c:out value="${error}"/></div>
    </c:if>

    <c:choose>
        <c:when test="${not empty blockedReason}">
            <div class="alert alert-warning"><c:out value="${blockedReason}"/></div>
            <a class="btn btn-secondary" href="${pageContext.request.contextPath}/my-claims">View My Claims</a>
        </c:when>
        <c:otherwise>
            <form method="post" action="${pageContext.request.contextPath}/claim">
                <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                <input type="hidden" name="foundItemId" value="${foundItem.id}">

                <c:if test="${not empty myLostItems}">
                    <div class="form-group">
                        <label for="lostItemId">Link to Your Lost Report (Optional)</label>
                        <select class="form-control" id="lostItemId" name="lostItemId">
                            <option value="">-- Optional: Select Lost Report --</option>
                            <c:forEach var="li" items="${myLostItems}">
                                <option value="${li.id}" ${lostId == li.id ? 'selected' : ''}>
                                    <c:out value="${li.title}"/> (<c:out value="${li.location}"/>, <c:out value="${li.itemDate}"/>)
                                </option>
                            </c:forEach>
                        </select>
                    </div>
                </c:if>

                <c:forEach var="q" items="${questions}" varStatus="st">
                    <div class="question-box">
                        <div class="form-group" style="margin-bottom: 0;">
                            <label for="answer_${q.id}">
                                Q<c:out value="${st.count}"/>: <c:out value="${q.questionText}"/>
                            </label>
                            <input class="form-control" type="text" id="answer_${q.id}"
                                   name="answer_${q.id}" required autocomplete="off"
                                   placeholder="Enter your answer...">
                        </div>
                    </div>
                </c:forEach>

                <div class="btn-group">
                    <button type="submit" class="btn btn-accent">Submit Ownership Claim</button>
                    <a class="btn btn-secondary" href="${pageContext.request.contextPath}/item-details?id=${foundItem.id}">Cancel</a>
                </div>
            </form>
        </c:otherwise>
    </c:choose>
</div>

<jsp:include page="/WEB-INF/views/common/footer.jsp"/>
