<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8"
	isELIgnored="false"%>
<%@ taglib prefix="c" uri="jakarta.tags.core"%>
<c:set var="pageTitle" value="Login" />
<c:set var="bodyClass" value="page-login" />
<%@ include file="fragments/head.jspf"%>

<main class="auth">
	<section class="auth-side">
		<a class="logo" href="${ctx}/"><span class="logo-mark">&#10022;</span>ServeEase</a>
		<div>
			<h1>Home services, booked in a few taps.</h1>
			<p>Cleaning, repairs and more at your doorstep, at a time that
				suits you.</p>
			<ul class="auth-points">
				<li><span>&#128197;</span>Pick your own date and time</li>
				<li><span>&#128176;</span>Pay by cash after the service</li>
				<li><span>&#128260;</span>Cancel while your booking is pending</li>
			</ul>
		</div>
		<small>&copy; ServeEase</small>
	</section>

	<section class="auth-main">
		<div class="auth-box">
			<h2>Welcome back</h2>
			<p class="muted">Log in to manage your bookings and addresses.</p>

			<form action="${ctx}/login" method="post">
				<div class="form-group">
					<label for="email">Email</label> <input type="email" id="email"
						name="email" autocomplete="email" placeholder="you@example.com"
						value="<c:out value='${param.email}'/>" required autofocus>
				</div>
				<div class="form-group">
					<label for="password">Password</label>
					<div class="pw-wrap">
						<input type="password" id="password" name="password"
							autocomplete="current-password" placeholder="Your password"
							required>
						<button type="button" class="pw-toggle"
							aria-label="Show or hide password">Show</button>
					</div>
				</div>
				<button type="submit" class="btn btn-primary btn-block">Log
					in</button>
			</form>

			<p class="auth-foot">
				New to ServeEase? <a href="${ctx}/register">Create an account</a>
			</p>
			<p class="auth-foot" style="margin-top: .25rem">
				<a href="${ctx}/services">Browse services without logging in</a>
			</p>
			<p class="auth-foot" style="margin-top: .25rem">
				Want to provide services? <a href="${ctx}/professional-register">Register
					as a professional</a>
			</p>
		</div>
	</section>
</main>

<%@ include file="fragments/scripts.jspf"%>
