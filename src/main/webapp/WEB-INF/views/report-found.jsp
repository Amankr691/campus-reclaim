<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Report Found Item" scope="request"/>
<jsp:include page="/WEB-INF/views/common/header.jsp"/>

<div class="card form-card">
    <h1>Report a Found Item</h1>
    <p class="subtitle" style="margin-bottom: 1.2rem;">
        Add 2&ndash;3 hidden verification questions so only the rightful owner can claim this item.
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

    <form method="post" action="${pageContext.request.contextPath}/report-found"
          enctype="multipart/form-data" data-validate="true">
        <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">

        <div class="form-group">
            <label for="title">Item Title</label>
            <input class="form-control" type="text" id="title" name="title" required maxlength="150"
                   value="<c:out value='${title}'/>" placeholder="e.g. Blue Casio Scientific Calculator">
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
                <label for="location">Location Found</label>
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
                <label for="itemDate">Date Found</label>
                <input class="form-control" type="date" id="itemDate" name="itemDate" required
                       value="<c:out value='${itemDate}'/>">
            </div>
            <div class="form-group">
                <label for="keptAt">Currently Kept At</label>
                <input class="form-control" type="text" id="keptAt" name="keptAt" required maxlength="150"
                       value="<c:out value='${keptAt}'/>" placeholder="e.g. Security Desk / Library Counter">
            </div>
        </div>

        <div class="form-group">
            <label for="image">Optional Image (JPG/PNG/WEBP, max 2 MB)</label>
            <input class="form-control" type="file" id="image" name="image" accept=".jpg,.jpeg,.png,.webp">
        </div>

        <div class="form-group">
            <label for="description">Description</label>
            <textarea class="form-control" id="description" name="description" required minlength="10"
                      placeholder="Describe visible traits without giving away your secret verification answers..."><c:out value="${description}"/></textarea>
        </div>

        <h3 style="margin: 1.25rem 0 0.5rem;">Hidden Verification Questions (2&ndash;3 required)</h3>
        <p class="form-hint" style="margin-bottom: 0.8rem;">
            Answers are normalized and kept completely private from claimants.
        </p>

        <div class="question-box">
            <div class="form-group">
                <label for="question1">Question 1 *</label>
                <input class="form-control" type="text" id="question1" name="question1" required
                       value="<c:out value='${question1}'/>" placeholder="e.g. What sticker is on the back?">
            </div>
            <div class="form-group" style="margin-bottom:0;">
                <label for="answer1">Expected Answer 1 *</label>
                <input class="form-control" type="text" id="answer1" name="answer1" required
                       placeholder="e.g. batman">
            </div>
        </div>

        <div class="question-box">
            <div class="form-group">
                <label for="question2">Question 2 *</label>
                <input class="form-control" type="text" id="question2" name="question2" required
                       value="<c:out value='${question2}'/>" placeholder="e.g. What is the wallpaper or lock screen color?">
            </div>
            <div class="form-group" style="margin-bottom:0;">
                <label for="answer2">Expected Answer 2 *</label>
                <input class="form-control" type="text" id="answer2" name="answer2" required
                       placeholder="e.g. blue galaxy">
            </div>
        </div>

        <div style="margin-bottom: 0.9rem;">
            <button type="button" id="toggleQ3Btn" class="btn btn-sm btn-secondary">
                + Add Optional 3rd Verification Question
            </button>
        </div>

        <div id="q3Container" class="question-box ${not empty question3 ? '' : 'hidden'}">
            <div class="form-group">
                <label for="question3">Question 3 (Optional)</label>
                <input class="form-control" type="text" id="question3" name="question3"
                       value="<c:out value='${question3}'/>" placeholder="e.g. What initials are written inside?">
            </div>
            <div class="form-group" style="margin-bottom:0;">
                <label for="answer3">Expected Answer 3</label>
                <input class="form-control" type="text" id="answer3" name="answer3"
                       placeholder="e.g. pn">
            </div>
        </div>

        <div class="btn-group">
            <button type="submit" class="btn btn-accent">Submit Found Report</button>
            <a class="btn btn-secondary" href="${pageContext.request.contextPath}/dashboard">Cancel</a>
        </div>
    </form>
</div>

<jsp:include page="/WEB-INF/views/common/footer.jsp"/>
