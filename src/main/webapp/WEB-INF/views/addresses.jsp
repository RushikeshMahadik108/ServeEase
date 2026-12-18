<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8"
	isELIgnored="false"%>
<%@ taglib prefix="c" uri="jakarta.tags.core"%>
<c:set var="pageTitle" value="My Addresses" />
<c:set var="activeNav" value="addresses" />
<%@ include file="fragments/head.jspf"%>
<%@ include file="fragments/navbar.jspf"%>

<c:set var="refill" value="${not empty errorMessage}" />
<c:set var="isEdit" value="${not empty editAddress}" />

<main class="page">
	<div class="container">
		<div class="page-head">
			<div>
				<h1>My addresses</h1>
				<p>Save the places where you want services delivered.</p>
			</div>
			<a class="btn btn-primary" href="${ctx}/services">Browse services</a>
		</div>

		<div class="split">
			<section>
				<c:choose>
					<c:when test="${empty addresses}">
						<div class="card empty">
							<div class="ico">&#128205;</div>
							<h3>No saved addresses yet</h3>
							<p>Add your first address using the form. The first one you save becomes your default address.</p>
						</div>
					</c:when>
					<c:otherwise>
						<c:forEach var="address" items="${addresses}">
							<article class="card addr">
								<div class="addr-head">
									<span class="addr-ico">&#128205;</span>
									<h3><c:out value="${address.addressLabel}" /></h3>
									<c:if test="${address.defaultAddress}"><span class="badge default">Default</span></c:if>
								</div>
								<p><c:out value="${address.addressLine}" /></p>
								<c:if test="${not empty address.landmark}">
									<p class="muted">Landmark: <c:out value="${address.landmark}" /></p>
								</c:if>
								<p class="muted"><c:out value="${address.city}" />, <c:out value="${address.state}" /> &ndash; <c:out value="${address.postalCode}" /></p>

								<div class="addr-actions">
									<c:if test="${not address.defaultAddress}">
										<form action="${ctx}/addresses" method="post" style="margin:0">
											<input type="hidden" name="action" value="setDefault">
											<input type="hidden" name="addressId" value="${address.addressId}">
											<button type="submit" class="btn btn-ghost btn-sm">Set default</button>
										</form>
									</c:if>
									<a class="btn btn-ghost btn-sm" href="${ctx}/addresses?edit=${address.addressId}">Edit</a>
									<form action="${ctx}/addresses" method="post" style="margin:0"
										data-confirm="Remove this saved address from your account?"
										data-confirm-title="Delete address?"
										data-confirm-yes="Yes, delete"
										data-confirm-no="Keep address">
										<input type="hidden" name="action" value="delete">
										<input type="hidden" name="addressId" value="${address.addressId}">
										<button type="submit" class="btn btn-danger btn-sm">Delete</button>
									</form>
								</div>
							</article>
						</c:forEach>
					</c:otherwise>
				</c:choose>
			</section>

			<aside class="card sticky">
				<div style="display:flex;align-items:center;justify-content:space-between;gap:.5rem;margin-bottom:.75rem">
					<h2 style="margin:0"><c:out value="${isEdit ? 'Edit address' : 'Add new address'}" /></h2>
					<c:if test="${isEdit}">
						<a class="btn btn-ghost btn-sm" href="${ctx}/addresses">Cancel</a>
					</c:if>
				</div>
				<form action="${ctx}/addresses" method="post">
					<c:if test="${isEdit}">
						<input type="hidden" name="action" value="update">
						<input type="hidden" name="addressId" value="${editAddress.addressId}">
					</c:if>
					<div class="form-group">
						<label for="addressLabel">Label</label>
						<input type="text" id="addressLabel" name="addressLabel" placeholder="Home, Office, Other" maxlength="50"
							value="<c:out value='${refill ? param.addressLabel : (isEdit ? editAddress.addressLabel : "")}'/>" required>
					</div>
					<div class="form-group">
						<label for="addressLine">Address</label>
						<textarea id="addressLine" name="addressLine" maxlength="255" rows="3" placeholder="House / flat no., street, area" required><c:out value="${refill ? param.addressLine : (isEdit ? editAddress.addressLine : '')}" /></textarea>
					</div>
					<div class="form-group">
						<label for="landmark">Landmark <span class="opt">(optional)</span></label>
						<input type="text" id="landmark" name="landmark" maxlength="150" placeholder="Near..."
							value="<c:out value='${refill ? param.landmark : (isEdit ? editAddress.landmark : "")}'/>">
					</div>
					<div class="row-2">
						<div class="form-group">
							<label for="city">City</label>
							<input type="text" id="city" name="city" maxlength="100"
								value="<c:out value='${refill ? param.city : (isEdit ? editAddress.city : "")}'/>" required>
						</div>
						<div class="form-group">
							<label for="state">State</label>
							<input type="text" id="state" name="state" maxlength="100"
								value="<c:out value='${refill ? param.state : (isEdit ? editAddress.state : "")}'/>" required>
						</div>
					</div>
					<div class="form-group">
						<label for="postalCode">PIN code</label>
						<input type="text" id="postalCode" name="postalCode" pattern="[0-9]{6}" maxlength="6" inputmode="numeric"
							title="Enter a valid 6-digit PIN code" placeholder="6-digit PIN code"
							value="<c:out value='${refill ? param.postalCode : (isEdit ? editAddress.postalCode : "")}'/>" required>
					</div>
					<button type="submit" class="btn btn-primary btn-block">
						<c:out value="${isEdit ? 'Update address' : 'Save address'}" />
					</button>
				</form>
			</aside>
		</div>
	</div>
</main>

<%@ include file="fragments/footer.jspf"%>
