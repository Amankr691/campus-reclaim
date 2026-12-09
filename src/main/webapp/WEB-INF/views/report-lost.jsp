<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Report Lost Item" scope="request"/>
<jsp:include page="/WEB-INF/views/common/header.jsp"/>

<div class="card form-card">
    <h1>Report a Lost Item</h1>
    <p class="subtitle" style="margin-bottom: 1.2rem;">
        Provide accurate details so our smart matcher can find matching found reports.
    </p>

    <c:if test="${not empty errors}">
        <div class="alert alert-error">
            <ul style="margin-left: 1.2rem;">
                <c:forEach var="err" items="${errors}">
                    <li><c:out value="${err}"/></li>
                </c:forEach>
            </ul>
        </div>
    </c:if>

    <form method="post" action="${pageContext.request.contextPath}/report-lost"
          enctype="multipart/form-data" data-validate="true">
        <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">

        <div class="form-group">
            <label for="title">Item Title</label>
            <input class="form-control" type="text" id="title" name="title" required maxlength="150"
                   value="<c:out value='${title}'/>" placeholder="e.g. Black boAt Airdopes 141 Earphones">
        </div>

        <div class="grid-2">
            <div class="form-group">
                <label for="category">Category</label>
                <select class="form-control" id="category" name="category" required>
                    <option value="">-- Select Category --</option>
                    <c:forEach var="cat" items="${categories}">
                        <option value="<c:out value='${cat}'/>" ${category == cat ? 'selected' : ''}>
                            <c:out value="${cat}"/>
                        </option>
                    </c:forEach>
                </select>
            </div>
            <div class="form-group">
                <label for="location">Location Lost</label>
                <select class="form-control" id="location" name="location" required>
                    <option value="">-- Select Campus Location --</option>
                    <c:forEach var="loc" items="${locations}">
                        <option value="<c:out value='${loc}'/>" ${location == loc ? 'selected' : ''}>
                            <c:out value="${loc}"/>
                        </option>
                    </c:forEach>
                </select>
            </div>
        </div>

        <div class="grid-2">
            <div class="form-group">
                <label for="itemDate">Date Lost</label>
                <input class="form-control" type="date" id="itemDate" name="itemDate" required
                       value="<c:out value='${itemDate}'/>">
            </div>
            <div class="form-group">
                <label for="image">Optional Image (JPG/PNG/WEBP, max 2 MB)</label>
                <input class="form-control" type="file" id="image" name="image" accept=".jpg,.jpeg,.png,.webp">
            </div>
        </div>

        <div class="form-group">
            <label for="description">Description</label>
            <textarea class="form-control" id="description" name="description" required minlength="10"
                      placeholder="Include color, brand, scratches, stickers, or identifying marks..."><c:out value="${description}"/></textarea>
        </div>

        <div class="btn-group">
            <button type="submit" class="btn btn-primary">Submit Lost Report &amp; Find Matches</button>
            <a class="btn btn-secondary" href="${pageContext.request.contextPath}/dashboard">Cancel</a>
        </div>
    </form>
</div>

<jsp:include page="/WEB-INF/views/common/footer.jsp"/>
