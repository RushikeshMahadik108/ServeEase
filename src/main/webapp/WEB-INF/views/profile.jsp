<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8"
	isELIgnored="false"%>
<%@ taglib prefix="c" uri="jakarta.tags.core"%>
<%@ taglib prefix="fn" uri="jakarta.tags.functions"%>
<c:set var="pageTitle" value="My Profile" />
<c:set var="activeNav" value="profile" />
<%@ include file="fragments/head.jspf"%>
<%@ include file="fragments/navbar.jspf"%>

<main class="page">
	<div class="container">
		<div class="page-head">
			<div>
				<h1>My profile</h1>
				<p>Manage your personal details, security, and account preferences.</p>
			</div>
			<c:choose>
				<c:when test="${sessionScope.role eq 'PROFESSIONAL'}">
					<a class="btn btn-ghost" href="${ctx}/professional-dashboard">&larr; Back to Dashboard</a>
				</c:when>
				<c:when test="${sessionScope.role eq 'ADMIN'}">
					<a class="btn btn-ghost" href="${ctx}/admin-dashboard">&larr; Back to Admin</a>
				</c:when>
				<c:otherwise>
					<a class="btn btn-ghost" href="${ctx}/my-bookings">View My Bookings</a>
				</c:otherwise>
			</c:choose>
		</div>

		<div class="split">
			<section>
				<div class="card" style="margin-bottom:1.5rem">
					<div style="display:flex;align-items:center;gap:1rem;margin-bottom:1.25rem">
						<div class="avatar" style="width:54px;height:54px;font-size:1.35rem">
							<c:out value="${fn:substring(user.fullName, 0, 1)}" />
						</div>
						<div>
							<h2 style="margin:0"><c:out value="${user.fullName}" /></h2>
							<span class="pill"><c:out value="${user.role}" /></span>
							<span class="badge status-completed" style="margin-left:.35rem"><c:out value="${user.accountStatus}" /></span>
						</div>
					</div>

					<form action="${ctx}/profile" method="post">
						<input type="hidden" name="action" value="updateProfile">
						<div class="form-group">
							<label for="email">Email address</label>
							<input type="email" id="email" value="<c:out value='${user.email}'/>" disabled>
							<div class="hint"><span>Email cannot be changed.</span></div>
						</div>
						<div class="row-2">
							<div class="form-group">
								<label for="fullName">Full name</label>
								<input type="text" id="fullName" name="fullName" minlength="2" maxlength="100"
									value="<c:out value='${user.fullName}'/>" required>
							</div>
							<div class="form-group">
								<label for="phone">Mobile number</label>
								<input type="tel" id="phone" name="phone" pattern="[6-9][0-9]{9}" maxlength="10"
									inputmode="numeric" value="<c:out value='${user.phone}'/>" required>
							</div>
						</div>
						<button type="submit" class="btn btn-primary">Save personal info</button>
					</form>
				</div>

				<c:if test="${sessionScope.role eq 'PROFESSIONAL' and not empty proProfile}">
					<div class="card">
						<div class="page-head" style="margin-bottom:1rem">
							<div>
								<h2 style="margin:0">Professional Profile &amp; Services</h2>
								<p class="muted">Keep your service area and offered services up to date.</p>
							</div>
							<span class="badge ${proProfile.verificationStatus eq 'VERIFIED' ? 'status-completed' : (proProfile.verificationStatus eq 'REJECTED' ? 'status-cancelled' : 'status-pending')}">
								<c:out value="${proProfile.verificationStatus}" />
							</span>
						</div>

						<form action="${ctx}/profile" method="post">
							<input type="hidden" name="action" value="updateProfessional">
							<div class="row-2">
								<div class="form-group">
									<label for="serviceCity">Service city</label>
									<input type="text" id="serviceCity" name="serviceCity" maxlength="100"
										value="<c:out value='${proProfile.serviceCity}'/>" required>
								</div>
								<div class="form-group">
									<label for="serviceState">State</label>
									<input type="text" id="serviceState" name="serviceState" maxlength="100"
										value="<c:out value='${proProfile.serviceState}'/>" required>
								</div>
							</div>
							<div class="form-group">
								<label for="experienceYears">Years of experience</label>
								<input type="number" id="experienceYears" name="experienceYears" min="0" max="60"
									value="<c:out value='${proProfile.experienceYears}'/>" required>
							</div>
							<div class="form-group">
								<label for="bio">Bio <span class="opt">(shown to customers)</span></label>
								<textarea id="bio" name="bio" rows="3" maxlength="1000" data-counter="#pro-bio-count"><c:out value="${proProfile.bio}" /></textarea>
								<div class="hint"><span></span><span id="pro-bio-count">0 / 1000</span></div>
							</div>
							<div class="form-group">
								<label>Services you offer</label>
								<div class="service-pick-grid">
									<c:forEach var="s" items="${allServices}">
										<c:set var="checked" value="false" />
										<c:forEach var="sid" items="${selectedServiceIds}">
											<c:if test="${sid eq s.serviceId}"><c:set var="checked" value="true" /></c:if>
										</c:forEach>
										<label class="service-pick">
											<input type="checkbox" name="serviceIds" value="${s.serviceId}" <c:if test="${checked}">checked</c:if>>
											<span>
												<b><c:out value="${s.serviceName}" /></b>
												<small><c:out value="${s.categoryName}" /> &middot; &#8377;<c:out value="${s.basePrice}" /></small>
											</span>
										</label>
									</c:forEach>
								</div>
							</div>
							<button type="submit" class="btn btn-primary">Update professional details</button>
						</form>
					</div>
				</c:if>
			</section>

			<aside class="card sticky">
				<h2>Change password</h2>
				<p class="muted" style="font-size:.9rem">Use at least 8 characters to keep your account secure.</p>
				<form action="${ctx}/profile" method="post">
					<input type="hidden" name="action" value="changePassword">
					<div class="form-group">
						<label for="currentPassword">Current password</label>
						<div class="pw-wrap">
							<input type="password" id="currentPassword" name="currentPassword" required>
							<button type="button" class="pw-toggle" aria-label="Show or hide password">Show</button>
						</div>
					</div>
					<div class="form-group">
						<label for="password">New password</label>
						<div class="pw-wrap">
							<input type="password" id="password" name="newPassword" minlength="8" maxlength="72" required>
							<button type="button" class="pw-toggle" aria-label="Show or hide password">Show</button>
						</div>
						<div class="strength" id="strength"><i></i></div>
						<div class="hint"><span id="strength-label"></span></div>
					</div>
					<div class="form-group">
						<label for="confirmPassword">Confirm new password</label>
						<div class="pw-wrap">
							<input type="password" id="confirmPassword" name="confirmPassword" minlength="8" maxlength="72" required>
							<button type="button" class="pw-toggle" aria-label="Show or hide password">Show</button>
						</div>
						<div class="hint" id="match-hint"></div>
					</div>
					<button type="submit" class="btn btn-ghost btn-block">Update password</button>
				</form>
			</aside>
		</div>
	</div>
</main>

<%@ include file="fragments/footer.jspf"%>
