<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8"
	isELIgnored="false"%>
<%@ taglib prefix="c" uri="jakarta.tags.core"%>
<%@ taglib prefix="fn" uri="jakarta.tags.functions"%>
<c:set var="pageTitle" value="Home Services" />
<c:set var="activeNav" value="services" />
<%@ include file="fragments/head.jspf"%>
<%@ include file="fragments/navbar.jspf"%>

<main class="page">
	<div class="container">
		<section class="hero">
			<h1>Home services, at your doorstep</h1>
			<p>Browse by category, compare prices and book in minutes.</p>
			<div class="search">
				<span aria-hidden="true">&#128269;</span>
				<input type="search" id="service-search" value="<c:out value='${param.q}'/>" placeholder="Search services, e.g. cleaning, repair..." aria-label="Search services" autocomplete="off">
			</div>
		</section>

		<c:choose>
			<c:when test="${empty services}">
				<div class="card empty" style="margin-top:1.5rem">
					<div class="ico">&#128736;&#65039;</div>
					<h3>No services available right now</h3>
					<p>Please check back in a little while.</p>
				</div>
			</c:when>
			<c:otherwise>
				<div class="section-title" style="margin-bottom:.5rem">
					<h2>Categories</h2>
					<span class="muted" id="result-count"></span>
				</div>
				<div class="chips" id="category-chips" role="toolbar" aria-label="Service categories"></div>

				<div class="grid grid-3" style="margin-top:.75rem">
					<c:forEach var="service" items="${services}">
						<article class="card svc" data-category="<c:out value='${service.categoryName}'/>"
							data-search="<c:out value='${fn:toLowerCase(service.serviceName)} ${fn:toLowerCase(service.categoryName)} ${fn:toLowerCase(service.description)}'/>">
							<div class="svc-top">
								<span class="svc-cat"><c:out value="${service.categoryName}" /></span>
								<span data-icon-for="<c:out value='${service.categoryName} ${service.serviceName}'/>">&#127968;</span>
							</div>
							<div class="svc-body">
								<h3><c:out value="${service.serviceName}" /></h3>
								<p class="clamp"><c:out value="${service.description}" /></p>
								<div class="svc-meta">
									<span class="price"><small>&#8377;</small><c:out value="${service.basePrice}" /></span>
									<c:if test="${service.reviewCount > 0}">
										<span class="rating-pill">&#11088; <c:out value="${service.averageRating}" /> (<c:out value="${service.reviewCount}" />)</span>
									</c:if>
									<span class="dur">&#128337; <c:out value="${service.durationMinutes}" /> min</span>
								</div>
								<div class="svc-actions">
									<a class="btn btn-ghost btn-sm" href="${ctx}/service-details?id=${service.serviceId}">View details</a>
									<a class="btn btn-primary btn-sm" href="${ctx}/book-service?serviceId=${service.serviceId}">Book now</a>
								</div>
							</div>
						</article>
					</c:forEach>
				</div>

				<div class="card empty" id="no-results" hidden>
					<div class="ico">&#128533;</div>
					<h3>No matching services</h3>
					<p>Try a different word or pick another category.</p>
				</div>
			</c:otherwise>
		</c:choose>
	</div>
</main>

<%@ include file="fragments/footer.jspf"%>
