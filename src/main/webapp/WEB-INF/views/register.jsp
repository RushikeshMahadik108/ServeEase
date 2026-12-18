<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8"
	isELIgnored="false"%>
<%@ taglib prefix="c" uri="jakarta.tags.core"%>
<c:set var="pageTitle" value="Create account" />
<c:set var="bodyClass" value="page-register" />
<%@ include file="fragments/head.jspf"%>

<main class="auth">
	<section class="auth-side">
		<a class="logo" href="${ctx}/"><span class="logo-mark">&#10022;</span>ServeEase</a>
		<div>
			<h1>Create your ServeEase account.</h1>
			<p>It takes under a minute. Save your addresses once and book any service whenever you need it.</p>
			<ul class="auth-points">
				<li><span>&#127968;</span>Save home, office and other addresses</li>
				<li><span>&#128203;</span>Track every booking in one place</li>
				<li><span>&#128176;</span>No online payment needed, pay in cash</li>
			</ul>
		</div>
		<small>&copy; ServeEase</small>
	</section>

	<section class="auth-main">
		<div class="auth-box">
			<c:choose>
				<c:when test="${not empty successMessage}">
					<div class="success-state">
						<div class="big">&#127881;</div>
						<h2>Account created!</h2>
						<p class="muted">Your account is ready. Log in to start booking services.</p>
						<a class="btn btn-primary btn-block" href="${ctx}/login">Continue to login</a>
					</div>
				</c:when>
				<c:otherwise>
					<h2>Create your account</h2>
					<p class="muted">Fill in your details to get started.</p>

					<form action="${ctx}/register" method="post">
						<div class="form-group">
							<label for="fullName">Full name</label>
							<input type="text" id="fullName" name="fullName" minlength="2" maxlength="100" autocomplete="name"
								placeholder="e.g. Priya Sharma" value="<c:out value='${param.fullName}'/>" required autofocus>
						</div>
						<div class="form-group">
							<label for="email">Email</label>
							<input type="email" id="email" name="email" maxlength="150" autocomplete="email"
								placeholder="you@example.com" value="<c:out value='${param.email}'/>" required>
						</div>
						<div class="form-group">
							<label for="phone">Mobile number</label>
							<input type="tel" id="phone" name="phone" pattern="[6-9][0-9]{9}" maxlength="10" inputmode="numeric"
								autocomplete="tel" placeholder="10-digit mobile number" title="Enter a valid 10-digit mobile number starting with 6-9"
								value="<c:out value='${param.phone}'/>" required>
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
						<button type="submit" class="btn btn-primary btn-block">Create account</button>
					</form>

					<p class="auth-foot">
						Already have an account? <a href="${ctx}/login">Log in</a>
					</p>
					<p class="auth-foot" style="margin-top:.25rem">
						Want to provide services? <a href="${ctx}/professional-register">Become a professional</a>
					</p>
				</c:otherwise>
			</c:choose>
		</div>
	</section>
</main>

<%@ include file="fragments/scripts.jspf"%>
