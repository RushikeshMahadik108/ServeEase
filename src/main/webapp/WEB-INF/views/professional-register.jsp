<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8"
	isELIgnored="false"%>
<%@ taglib prefix="c" uri="jakarta.tags.core"%>
<c:set var="pageTitle" value="Become a Professional" />
<c:set var="bodyClass" value="page-register" />
<%@ include file="fragments/head.jspf"%>

<main class="auth">
	<section class="auth-side">
		<a class="logo" href="${ctx}/"><span class="logo-mark">&#10022;</span>ServeEase</a>
		<div>
			<h1>Grow your service business with ServeEase.</h1>
			<p>Join verified professionals earning directly from customers in your city with zero middleman hassle.</p>
			<ul class="auth-points">
				<li><span>&#128188;</span>Pick the services and city you cover</li>
				<li><span>&#128197;</span>Control your availability anytime</li>
				<li><span>&#128181;</span>Get paid directly on completion</li>
			</ul>
		</div>
		<small>&copy; ServeEase Partner Network</small>
	</section>

	<section class="auth-main">
		<div class="auth-box" style="width:min(540px,100%)">
			<h2>Become a ServeEase Partner</h2>
			<p class="muted">Create your professional account. An admin will verify your profile before you go live.</p>

			<form action="${ctx}/professional-register" method="post">
				<div class="form-group">
					<label for="fullName">Full name</label>
					<input type="text" id="fullName" name="fullName" minlength="2" maxlength="100" autocomplete="name"
						placeholder="e.g. Amit Kumar" value="<c:out value='${param.fullName}'/>" required autofocus>
				</div>

				<div class="row-2">
					<div class="form-group">
						<label for="email">Email</label>
						<input type="email" id="email" name="email" maxlength="150" autocomplete="email"
							placeholder="you@example.com" value="<c:out value='${param.email}'/>" required>
					</div>
					<div class="form-group">
						<label for="phone">Mobile number</label>
						<input type="tel" id="phone" name="phone" pattern="[6-9][0-9]{9}" maxlength="10" inputmode="numeric"
							autocomplete="tel" placeholder="10-digit number" value="<c:out value='${param.phone}'/>" required>
					</div>
				</div>

				<div class="row-2">
					<div class="form-group">
						<label for="serviceCity">Service city</label>
						<input type="text" id="serviceCity" name="serviceCity" maxlength="100"
							placeholder="e.g. Pune" value="<c:out value='${param.serviceCity}'/>" required>
					</div>
					<div class="form-group">
						<label for="serviceState">State</label>
						<input type="text" id="serviceState" name="serviceState" maxlength="100"
							placeholder="e.g. Maharashtra" value="<c:out value='${param.serviceState}'/>" required>
					</div>
				</div>

				<div class="form-group">
					<label for="experienceYears">Years of experience</label>
					<input type="number" id="experienceYears" name="experienceYears" min="0" max="60"
						placeholder="e.g. 3" value="<c:out value='${empty param.experienceYears ? 1 : param.experienceYears}'/>" required>
				</div>

				<div class="form-group">
					<label for="bio">Short bio <span class="opt">(optional)</span></label>
					<textarea id="bio" name="bio" rows="2" maxlength="1000" data-counter="#bio-count"
						placeholder="Describe your expertise, tools, or certifications..."><c:out value="${param.bio}" /></textarea>
					<div class="hint"><span></span><span id="bio-count">0 / 1000</span></div>
				</div>

				<div class="form-group">
					<label>Services you offer <span class="opt">(select at least one)</span></label>
					<div class="service-pick-grid">
						<c:forEach var="s" items="${services}">
							<label class="service-pick">
								<input type="checkbox" name="serviceIds" value="${s.serviceId}">
								<span>
									<b><c:out value="${s.serviceName}" /></b>
									<small><c:out value="${s.categoryName}" /> &middot; &#8377;<c:out value="${s.basePrice}" /></small>
								</span>
							</label>
						</c:forEach>
					</div>
				</div>

				<div class="row-2">
					<div class="form-group">
						<label for="password">Password</label>
						<div class="pw-wrap">
							<input type="password" id="password" name="password" minlength="8" maxlength="72"
								autocomplete="new-password" placeholder="Min. 8 characters" required>
							<button type="button" class="pw-toggle" aria-label="Show or hide password">Show</button>
						</div>
						<div class="strength" id="strength"><i></i></div>
						<div class="hint"><span id="strength-label"></span></div>
					</div>
					<div class="form-group">
						<label for="confirmPassword">Confirm password</label>
						<div class="pw-wrap">
							<input type="password" id="confirmPassword" name="confirmPassword" minlength="8" maxlength="72"
								autocomplete="new-password" placeholder="Re-enter password" required>
							<button type="button" class="pw-toggle" aria-label="Show or hide password">Show</button>
						</div>
						<div class="hint" id="match-hint"></div>
					</div>
				</div>

				<button type="submit" class="btn btn-primary btn-block">Submit Partner Application</button>
			</form>

			<p class="auth-foot">
				Already registered? <a href="${ctx}/login">Log in</a>
			</p>
			<p class="auth-foot" style="margin-top:.25rem">
				Looking to book a service? <a href="${ctx}/register">Create a customer account</a>
			</p>
		</div>
	</section>
</main>

<%@ include file="fragments/scripts.jspf"%>
