<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Review Claim" scope="request"/>
<jsp:include page="/WEB-INF/views/common/header.jsp"/>

<div class="page-header">
    <div>
        <h1>Claim Review #<c:out value="${claim.id}"/></h1>
        <p class="subtitle">Side-by-side comparison of finder's expected answers vs claimant's submitted answers.</p>
    </div>
    <a class="btn btn-secondary" href="${pageContext.request.contextPath}/admin/disputed-claims">Back to Queue</a>
</div>

<div class="grid-2">
    <div class="card">
        <h2 class="card-title">Claimant Details</h2>
        <p><strong>Name:</strong> <c:out value="${claim.claimantName}"/></p>
        <p><strong>Roll No:</strong> <c:out value="${claim.claimantRollNo}"/></p>
        <p><strong>Email:</strong> <c:out value="${claim.claimantEmail}"/></p>
        <p><strong>Phone:</strong> <c:out value="${claim.claimantPhone}"/></p>
        <p><strong>Attempt:</strong> #<c:out value="${claim.attemptNumber}"/></p>
        <p><strong>Claim Status:</strong> <span class="badge badge-${claim.status}"><c:out value="${claim.status}"/></span></p>
    </div>

    <div class="card">
        <h2 class="card-title">Found Item Details</h2>
        <p><strong>Title:</strong> <c:out value="${foundItem.title}"/></p>
        <p><strong>Category:</strong> <c:out value="${foundItem.category}"/></p>
        <p><strong>Location Found:</strong> <c:out value="${foundItem.location}"/> (<c:out value="${foundItem.itemDate}"/>)</p>
        <p><strong>Currently Kept At:</strong> <c:out value="${foundItem.keptAt}"/></p>
        <p><strong>Item Status:</strong> <span class="badge badge-${foundItem.status}"><c:out value="${foundItem.status}"/></span></p>
        <p style="margin-top: 0.4rem;"><c:out value="${foundItem.description}"/></p>
    </div>
</div>

<div class="card">
    <h2 class="card-title">Answer Comparison</h2>
    <div class="table-wrap">
        <table>
            <thead>
            <tr>
                <th>Verification Question</th>
                <th>Finder's Expected Answer (Normalized)</th>
                <th>Claimant's Submitted Answer</th>
                <th>Evaluation</th>
            </tr>
            </thead>
            <tbody>
            <c:forEach var="ans" items="${claim.answers}">
                <tr>
                    <td><c:out value="${ans.questionText}"/></td>
                    <td><strong><c:out value="${ans.expectedNormalizedAnswer}"/></strong></td>
                    <td>
                        <c:out value="${ans.submittedAnswer}"/><br>
                        <span class="form-hint">Normalized: <c:out value="${ans.normalizedSubmittedAnswer}"/></span>
                    </td>
                    <td>
                        <span class="badge ${ans.correct ? 'badge-AVAILABLE' : 'badge-REJECTED'}">
                            <c:out value="${ans.matchType}"/>
                        </span>
                        <div class="form-hint">Edit distance: <c:out value="${ans.editDistance}"/></div>
                    </td>
                </tr>
            </c:forEach>
            </tbody>
        </table>
    </div>
</div>

<c:if test="${not empty competingClaims}">
    <div class="card">
        <h2 class="card-title">All Claims on This Item (<c:out value="${competingClaims.size()}"/>)</h2>
        <div class="table-wrap">
            <table>
                <thead>
                <tr>
                    <th>Claim</th>
                    <th>Claimant</th>
                    <th>Score</th>
                    <th>Status</th>
                    <th>Action</th>
                </tr>
                </thead>
                <tbody>
                <c:forEach var="cc" items="${competingClaims}">
                    <tr>
                        <td>#<c:out value="${cc.id}"/> (Attempt #<c:out value="${cc.attemptNumber}"/>)</td>
                        <td><c:out value="${cc.claimantName}"/> (<c:out value="${cc.claimantRollNo}"/>)</td>
                        <td><c:out value="${cc.correctCount}"/>/<c:out value="${cc.totalQuestions}"/></td>
                        <td><span class="badge badge-${cc.status}"><c:out value="${cc.status}"/></span></td>
                        <td>
                            <c:if test="${cc.id != claim.id}">
                                <a class="btn btn-sm btn-secondary"
                                   href="${pageContext.request.contextPath}/admin/claim-review?id=${cc.id}">
                                    Inspect
                                </a>
                            </c:if>
                        </td>
                    </tr>
                </c:forEach>
                </tbody>
            </table>
        </div>
    </div>
</c:if>

<div class="card">
    <h2 class="card-title">Admin Decision</h2>
    <form method="post" action="${pageContext.request.contextPath}/admin/claim-review">
        <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
        <input type="hidden" name="claimId" value="${claim.id}">

        <div class="form-group">
            <label for="remark">Admin Remark</label>
            <textarea class="form-control" id="remark" name="remark" required
                      placeholder="Explain reason for approving or rejecting this claim..."><c:out value="${claim.adminRemark}"/></textarea>
        </div>

        <div class="btn-group">
            <button type="submit" name="decision" value="APPROVE" class="btn btn-accent">Approve Claim</button>
            <button type="submit" name="decision" value="REJECT" class="btn btn-danger">Reject Claim</button>
        </div>
    </form>
</div>

<jsp:include page="/WEB-INF/views/common/footer.jsp"/>
