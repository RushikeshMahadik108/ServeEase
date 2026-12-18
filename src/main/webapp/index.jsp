<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8"
	isELIgnored="false"%>

<%@ taglib prefix="c" uri="jakarta.tags.core"%>
<%@ taglib prefix="fn" uri="jakarta.tags.functions"%>

<c:set var="pageTitle" value="Home services at your doorstep" />
<c:set var="activeNav" value="home" />
<%@ include file="/WEB-INF/views/fragments/head.jspf"%>
<%@ include file="/WEB-INF/views/fragments/navbar.jspf"%>

<main>
	<%-- ================= HERO ================= --%>
	<section class="container landing-hero">
		<div class="hero hero-lg">
			<div class="hero-copy">
				<c:if test="${loggedIn}"><span class="eyebrow">Welcome back, <c:out value="${firstName}" /> &#128075;</span></c:if>
				<c:if test="${not loggedIn}"><span class="eyebrow">&#10024; Home services made easy</span></c:if>
				<h1>Trusted help for your home, booked in a few taps.</h1>
				<p>Choose a service, pick the time that suits you and relax. Pay in cash only after the work is done.</p>
				<form action="${ctx}/services" method="get" class="search" style="margin-bottom:1rem">
					<span aria-hidden="true">&#128269;</span>
					<input type="search" name="q" placeholder="Search for AC servicing, bathroom cleaning, plumbing..." aria-label="Search home services" autocomplete="off">
				</form>
				<div class="hero-actions">
					<c:choose>
						<c:when test="${loggedIn}">
							<a class="btn btn-light" href="${ctx}/services">Browse services</a>
							<a class="btn btn-ghost" href="${ctx}/my-bookings">My bookings</a>
						</c:when>
						<c:otherwise>
							<a class="btn btn-light" href="${ctx}/register">Get started &ndash; it&rsquo;s free</a>
							<a class="btn btn-ghost" href="${ctx}/login">Log in</a>
						</c:otherwise>
					</c:choose>
				</div>
			</div>
			<div class="hero-art" aria-hidden="true">
				<div class="mock mock-1"><span class="mock-ico">&#129529;</span><div><b>Home cleaning</b><small>Tomorrow &middot; 10:00 AM</small></div><span class="badge status-pending">Pending</span></div>
				<div class="mock mock-2"><span class="mock-ico">&#128176;</span><div><b>Pay after service</b><small>Cash on completion</small></div></div>
			</div>
		</div>

		<ul class="trust">
			<li>&#128197; Choose your own time</li>
			<li>&#128176; Pay in cash after service</li>
			<li>&#128205; Save your addresses</li>
			<li>&#128260; Cancel while pending</li>
		</ul>
	</section>

	<%-- ================= CATEGORIES ================= --%>
	<c:set var="seen" value="|" />
	<c:set var="catCount" value="0" />
	<c:forEach var="s" items="${services}">
		<c:set var="token" value="|${s.categoryName}|" />
		<c:if test="${not fn:contains(seen, token)}">
			<c:set var="seen" value="${seen}${s.categoryName}|" />
			<c:set var="catCount" value="${catCount + 1}" />
		</c:if>
	</c:forEach>

	<c:if test="${catCount > 0}">
		<section class="container section" id="categories">
			<div class="section-head">
				<h2>Browse by category</h2>
				<p class="muted">Pick a category to see the services available.</p>
			</div>
			<div class="cat-grid">
				<c:set var="seen" value="|" />
				<c:forEach var="s" items="${services}">
					<c:set var="token" value="|${s.categoryName}|" />
					<c:if test="${not fn:contains(seen, token)}">
						<c:set var="seen" value="${seen}${s.categoryName}|" />
						<a class="cat" href="${ctx}/services" data-cat="<c:out value='${s.categoryName}'/>">
							<span class="cat-ico" data-icon-for="<c:out value='${s.categoryName}'/>">&#127968;</span>
							<b><c:out value="${s.categoryName}" /></b>
						</a>
					</c:if>
				</c:forEach>
			</div>
		</section>
	</c:if>

	<%-- ================= POPULAR SERVICES ================= --%>
	<c:if test="${not empty services}">
		<section class="container section" id="popular">
			<div class="section-head row">
				<div>
					<h2>Popular services</h2>
					<p class="muted">A few of the services you can book today.</p>
				</div>
				<a class="btn btn-ghost btn-sm" href="${ctx}/services">View all ${fn:length(services)} &rarr;</a>
			</div>
			<div class="grid grid-3">
				<c:forEach var="s" items="${services}" begin="0" end="5">
					<article class="card svc">
						<div class="svc-top"><span class="svc-cat"><c:out value="${s.categoryName}" /></span>
							<span data-icon-for="<c:out value='${s.categoryName} ${s.serviceName}'/>">&#127968;</span></div>
						<div class="svc-body">
							<h3><c:out value="${s.serviceName}" /></h3>
							<p class="clamp"><c:out value="${s.description}" /></p>
							<div class="svc-meta">
								<span class="price"><small>&#8377;</small><c:out value="${s.basePrice}" /></span>
								<c:if test="${s.reviewCount > 0}">
									<span class="rating-pill">&#11088; <c:out value="${s.averageRating}" /> (<c:out value="${s.reviewCount}" />)</span>
								</c:if>
								<span class="dur">&#128337; <c:out value="${s.durationMinutes}" /> min</span>
							</div>
							<div class="svc-actions">
								<a class="btn btn-ghost btn-sm" href="${ctx}/service-details?id=${s.serviceId}">Details</a>
								<a class="btn btn-primary btn-sm" href="${ctx}/book-service?serviceId=${s.serviceId}">Book now</a>
							</div>
						</div>
					</article>
				</c:forEach>
			</div>
		</section>
	</c:if>

	<%-- ================= HOW IT WORKS ================= --%>
	<section class="container section" id="how">
		<div class="section-head">
			<h2>How it works</h2>
			<p class="muted">Four simple steps from choosing a service to getting it done.</p>
		</div>
		<ol class="steps">
			<li><span class="step-no">1</span><h3>Choose a service</h3><p>Browse categories and pick the service you need.</p></li>
			<li><span class="step-no">2</span><h3>Set time &amp; place</h3><p>Select a date, time and one of your saved addresses.</p></li>
			<li><span class="step-no">3</span><h3>Confirm booking</h3><p>Track the status of your booking any time from My Bookings.</p></li>
			<li><span class="step-no">4</span><h3>Pay after service</h3><p>Pay in cash once the work has been completed.</p></li>
		</ol>
	</section>

	<%-- ================= WHY ================= --%>
	<section class="container section" id="why">
		<div class="section-head">
			<h2>Why ServeEase</h2>
		</div>
		<div class="grid grid-4">
			<div class="card feature"><span class="ico">&#9200;</span><h3>Your schedule</h3><p>Book for a time that works for you, at least 30 minutes ahead.</p></div>
			<div class="card feature"><span class="ico">&#127968;</span><h3>Saved addresses</h3><p>Add home, office or any other place once and reuse it.</p></div>
			<div class="card feature"><span class="ico">&#128181;</span><h3>Cash on completion</h3><p>No online payment needed. Pay when the service is done.</p></div>
			<div class="card feature"><span class="ico">&#128260;</span><h3>Easy cancellation</h3><p>Change of plan? Cancel a pending booking in one click.</p></div>
		</div>
	</section>

	<%-- ================= CTA ================= --%>
	<section class="container section">
		<div class="cta">
			<c:choose>
				<c:when test="${loggedIn}">
					<div><h2>Ready to book your next service?</h2><p>Everything you need is just a few taps away.</p></div>
					<a class="btn btn-light" href="${ctx}/services">Browse services</a>
				</c:when>
				<c:otherwise>
					<div><h2>Create your free account today</h2><p>Save your addresses and book your first service in minutes.</p></div>
					<div class="hero-actions" style="margin:0">
						<a class="btn btn-light" href="${ctx}/register">Sign up</a>
						<a class="btn btn-ghost" href="${ctx}/login">Log in</a>
					</div>
				</c:otherwise>
			</c:choose>
		</div>
	</section>
</main>

<%@ include file="/WEB-INF/views/fragments/footer.jspf"%>
