<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Student Registration" scope="request"/>
<jsp:include page="/WEB-INF/views/common/header.jsp"/>

<div class="card form-card">
    <h1>Student Registration</h1>
    <p class="subtitle" style="margin-bottom: 1.2rem;">Register with your campus email and roll number.</p>

    <c:if test="${not empty errors}">
        <div class="alert alert-error">
            <ul style="margin-left: 1.2rem;">
                <c:forEach var="err" items="${errors}">
                    <li><c:out value="${err}"/></li>
                </c:forEach>
            </ul>
        </div>
    </c:if>

    <form method="post" action="${pageContext.request.contextPath}/register" data-validate="true">
        <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">

        <div class="form-group">
            <label for="name">Full Name</label>
            <input class="form-control" type="text" id="name" name="name" required
                   value="<c:out value='${name}'/>" placeholder="e.g. Aarav Mehta">
        </div>

        <div class="form-group">
            <label for="email">College Email</label>
            <input class="form-control" type="email" id="email" name="email" required
                   value="<c:out value='${email}'/>" placeholder="name@campus.edu">
        </div>

        <div class="grid-2">
            <div class="form-group">
                <label for="rollNo">Roll Number</label>
                <input class="form-control" type="text" id="rollNo" name="rollNo" required
                       value="<c:out value='${rollNo}'/>" placeholder="e.g. CS2023001">
            </div>
            <div class="form-group">
                <label for="phone">Phone Number</label>
                <input class="form-control" type="text" id="phone" name="phone" required
                       value="<c:out value='${phone}'/>" placeholder="e.g. 9876543210">
            </div>
        </div>

        <div class="grid-2">
            <div class="form-group">
                <label for="password">Password</label>
                <input class="form-control" type="password" id="password" name="password" required minlength="6">
                <div class="form-hint">Minimum 6 characters.</div>
            </div>
            <div class="form-group">
                <label for="confirmPassword">Confirm Password</label>
                <input class="form-control" type="password" id="confirmPassword" name="confirmPassword" required minlength="6">
            </div>
        </div>

        <button type="submit" class="btn btn-primary">Create Account</button>
        <a class="btn btn-secondary" href="${pageContext.request.contextPath}/login">Already have an account?</a>
    </form>
</div>

<jsp:include page="/WEB-INF/views/common/footer.jsp"/>
