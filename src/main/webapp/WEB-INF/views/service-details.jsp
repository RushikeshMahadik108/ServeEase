<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8"
	isELIgnored="false"%>
<%@ taglib prefix="c" uri="jakarta.tags.core"%>
<c:set var="pageTitle" value="${service.serviceName}" />
<c:set var="activeNav" value="services" />
<%@ include file="fragments/head.jspf"%>
<%@ include file="fragments/navbar.jspf"%>

<main class="page">
	<div class="container">
		<nav class="breadcrumb" aria-label="Breadcrumb">
			<a href="${ctx}/services">Services</a> / <c:out value="${service.categoryName}" /> / <c:out value="${service.serviceName}" />
		</nav>

		<div class="split">
			<div style="display:grid;gap:1.5rem">
				<article class="card">
					<div style="display:flex;gap:1rem;align-items:center;margin-bottom:1rem">
						<div class="booking-ico" style="width:72px;height:72px;font-size:2.2rem"
							data-icon-for="<c:out value='${service.categoryName} ${service.serviceName}'/>">&#127968;</div>
						<div>
							<div style="display:flex;flex-wrap:wrap;gap:.45rem;align-items:center">
								<span class="pill"><c:out value="${service.categoryName}" /></span>
								<c:if test="${service.reviewCount > 0}">
									<span class="rating-pill">&#11088; <c:out value="${service.averageRating}" /> (<c:out value="${service.reviewCount}" /> reviews)</span>
								</c:if>
							</div>
							<h1 style="font-size:1.8rem;margin:.3rem 0 0"><c:out value="${service.serviceName}" /></h1>
						</div>
					</div>

					<h3>About this service</h3>
					<p><c:out value="${service.description}" /></p>

					<div class="info-grid">
						<div class="info"><small>Price</small><b>&#8377;<c:out value="${service.basePrice}" /></b></div>
						<div class="info"><small>Estimated duration</small><b><c:out value="${service.durationMinutes}" /> min</b></div>
						<div class="info"><small>Payment</small><b>Cash</b></div>
					</div>

					<h3>Good to know</h3>
					<ul class="checklist">
						<li>Verified professionals matched to your chosen time slot</li>
						<li>Service delivered at any of your saved addresses</li>
						<li>Pay in cash only after the service is completed</li>
						<li>Reschedule or cancel freely while your booking is pending</li>
					</ul>
				</article>

				<section class="card">
					<div style="display:flex;align-items:center;justify-content:space-between;margin-bottom:1rem">
						<h2 style="margin:0">Customer Reviews</h2>
						<c:if test="${service.reviewCount > 0}">
							<span class="rating-pill">&#11088; <c:out value="${service.averageRating}" /> / 5 (<c:out value="${service.reviewCount}" />)</span>
						</c:if>
					</div>
					<c:choose>
						<c:when test="${empty reviews}">
							<p class="muted" style="margin:0">No reviews yet. Be the first to rate this service after booking!</p>
						</c:when>
						<c:otherwise>
							<div style="display:grid;gap:.85rem">
								<c:forEach var="rev" items="${reviews}">
									<div style="padding:.85rem 1rem;background:var(--bg);border-radius:12px">
										<div style="display:flex;justify-content:space-between;align-items:center;gap:.5rem">
											<b><c:out value="${rev.customerName}" /></b>
											<small class="muted"><c:out value="${rev.formattedCreatedAt}" /></small>
										</div>
										<div class="stars-row" style="margin:.2rem 0">
											<c:forEach begin="1" end="5" var="star">
												<span class="${star <= rev.rating ? 'star-on' : 'star-off'}">&#9733;</span>
											</c:forEach>
										</div>
										<c:if test="${not empty rev.comment}">
											<p style="margin:.25rem 0 0;font-size:.92rem"><c:out value="${rev.comment}" /></p>
										</c:if>
									</div>
								</c:forEach>
							</div>
						</c:otherwise>
					</c:choose>
				</section>
			</div>

			<aside class="card sticky">
				<div class="muted" style="font-weight:600">Starting at</div>
				<div class="price" style="font-size:2rem;margin-bottom:1rem"><small>&#8377;</small><c:out value="${service.basePrice}" /></div>
				<a class="btn btn-primary btn-block" href="${ctx}/book-service?serviceId=${service.serviceId}">Book this service</a>
				<a class="btn btn-ghost btn-block" style="margin-top:.6rem" href="${ctx}/services">&larr; Back to services</a>
				<p class="muted" style="font-size:.85rem;margin:1rem 0 0">You will be asked to log in if you haven&rsquo;t already.</p>
			</aside>
		</div>
	</div>
</main>

<%@ include file="fragments/footer.jspf"%>
