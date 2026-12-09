<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title><c:out value="${pageTitle != null ? pageTitle : 'Smart Lost & Found'}"/> - Campus Portal</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
<header class="navbar">
    <div class="nav-inner">
        <a class="brand" href="${pageContext.request.contextPath}/home">Campus Lost &amp; Found</a>
        <button type="button" id="navToggle" class="nav-toggle">Menu</button>
        <nav id="navLinks" class="nav-links">
            <c:choose>
                <c:when test="${not empty sessionScope.currentUser}">
                    <c:choose>
                        <c:when test="${sessionScope.currentUser.admin}">
                            <a href="${pageContext.request.contextPath}/admin/dashboard">Admin Dashboard</a>
                            <a href="${pageContext.request.contextPath}/admin/disputed-claims">Disputed Claims</a>
                            <a href="${pageContext.request.contextPath}/history">History</a>
                        </c:when>
                        <c:otherwise>
                            <a href="${pageContext.request.contextPath}/dashboard">Dashboard</a>
                            <a href="${pageContext.request.contextPath}/report-lost">Report Lost</a>
                            <a href="${pageContext.request.contextPath}/report-found">Report Found</a>
                            <a href="${pageContext.request.contextPath}/my-reports">My Reports</a>
                            <a href="${pageContext.request.contextPath}/my-claims">My Claims</a>
                            <a href="${pageContext.request.contextPath}/history">History</a>
                        </c:otherwise>
                    </c:choose>
                    <span class="nav-user">
                        <c:out value="${sessionScope.currentUser.name}"/>
                        (<c:out value="${sessionScope.currentUser.role}"/>)
                    </span>
                    <form method="post" action="${pageContext.request.contextPath}/logout" style="display:inline;">
                        <input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                        <button type="submit" class="btn-link">Logout</button>
                    </form>
                </c:when>
                <c:otherwise>
                    <a href="${pageContext.request.contextPath}/home">Home</a>
                    <a href="${pageContext.request.contextPath}/login">Login</a>
                    <a href="${pageContext.request.contextPath}/register">Register</a>
                </c:otherwise>
            </c:choose>
        </nav>
    </div>
</header>
<main class="container">
