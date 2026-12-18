<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8"
	isELIgnored="false" isErrorPage="true"%>
<%@ taglib prefix="c" uri="jakarta.tags.core"%>
<c:set var="code" value="${requestScope['jakarta.servlet.error.status_code']}" />
<c:set var="detail" value="${requestScope['jakarta.servlet.error.message']}" />
<c:choose>
	<c:when test="${code == 403}"><c:set var="heading" value="You can't access this page" /><c:set var="text" value="Your account doesn't have permission to view this page." /></c:when>
	<c:when test="${code == 404}"><c:set var="heading" value="Page not found" /><c:set var="text" value="The page or service you're looking for doesn't exist or is no longer available." /></c:when>
	<c:when test="${code == 400}"><c:set var="heading" value="That request didn't look right" /><c:set var="text" value="Something was missing or invalid in the request. Please go back and try again." /></c:when>
	<c:otherwise><c:set var="heading" value="Something went wrong" /><c:set var="text" value="We hit an unexpected problem. Please try again in a moment." /></c:otherwise>
</c:choose>
<c:set var="pageTitle" value="${heading}" />
<%@ include file="fragments/head.jspf"%>
<%@ include file="fragments/navbar.jspf"%>

<main class="container">
	<div class="error-page">
		<div>
			<div class="error-code"><c:out value="${empty code ? 'Oops' : code}" /></div>
			<h1 style="margin-top:.5rem"><c:out value="${heading}" /></h1>
			<p class="muted"><c:out value="${text}" /></p>
			<c:if test="${not empty detail and code != 500}"><p><em><c:out value="${detail}" /></em></p></c:if>
			<div class="hero-actions" style="justify-content:center">
				<c:choose>
					<c:when test="${sessionScope.role eq 'PROFESSIONAL'}">
						<a class="btn btn-primary" href="${ctx}/professional-dashboard">Go to Professional Dashboard</a>
						<a class="btn btn-ghost" href="${ctx}/profile">My Profile &amp; Services</a>
					</c:when>
					<c:when test="${sessionScope.role eq 'ADMIN'}">
						<a class="btn btn-primary" href="${ctx}/admin-dashboard">Go to Admin Dashboard</a>
					</c:when>
					<c:otherwise>
						<a class="btn btn-primary" href="${ctx}/">Go to home</a>
						<a class="btn btn-ghost" href="${ctx}/services">Browse services</a>
					</c:otherwise>
				</c:choose>
			</div>
		</div>
	</div>
</main>

<%@ include file="fragments/footer.jspf"%>
