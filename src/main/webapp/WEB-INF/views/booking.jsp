<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8"
	isELIgnored="false"%>

<%@ taglib prefix="c" uri="jakarta.tags.core"%>

<c:set var="pageTitle" value="Book ${service.serviceName}" />
<c:set var="activeNav" value="services" />

<%@ include file="fragments/head.jspf"%>
<%@ include file="fragments/navbar.jspf"%>

<main class="page">
	<div class="container">

		<nav class="breadcrumb" aria-label="Breadcrumb">
			<a href="${ctx}/services">Services</a> / <a
				href="${ctx}/service-details?id=${service.serviceId}"> <c:out
					value="${service.serviceName}" />
			</a> / Book
		</nav>

		<div class="page-head">
			<div>
				<h1>Book your service</h1>
				<p>Choose your location, schedule and preferred professional.</p>
			</div>
		</div>

		<div class="split">

			<section class="card">

				<h2>1. Schedule &amp; Location</h2>

				<c:choose>

					<c:when test="${empty addresses}">

						<div class="empty" style="padding: 2rem 0">

							<div class="ico">&#128205;</div>

							<h3>Add an address first</h3>

							<p>We need to know where to send the professional. Save an
								address before booking.</p>

							<a class="btn btn-primary" href="${ctx}/addresses"> Add
								Address </a>

						</div>

					</c:when>

					<c:otherwise>

						<form action="${ctx}/book-service" method="post" id="booking-form">

							<input type="hidden" name="serviceId"
								value="${service.serviceId}">

							<div class="form-group">

								<label for="addressId"> Service Address </label> <select
									id="addressId" name="addressId" data-stale-watch required>

									<c:forEach var="address" items="${addresses}">

										<option value="${address.addressId}"
											<c:if test="${address.addressId eq selectedAddressId}">
                                                selected
                                            </c:if>>

											<c:out value="${address.addressLabel}" /> &ndash;
											<c:out value="${address.addressLine}" />,
											<c:out value="${address.city}" />
											<c:if test="${address.defaultAddress}"> (Default)</c:if>

										</option>

									</c:forEach>

								</select>

								<div class="hint">
									<span> Need another location? <a href="${ctx}/addresses">Manage addresses</a>
									</span>
								</div>

							</div>

							<div class="form-group">

								<label for="scheduledAt"> Preferred Date and Time </label> <input
									type="datetime-local" id="scheduledAt" name="scheduledAt"
									min="${minimumDateTime}" data-stale-watch
									value="<c:out value='${scheduledAt}'/>" required>

								<div class="hint">
									<span>Choose a time at least 30 minutes from now.</span>
								</div>

							</div>

							<div class="form-group">

								<label for="customerNotes"> Additional Notes <span
									class="opt">(optional)</span>
								</label>

								<textarea id="customerNotes" name="customerNotes" rows="3"
									maxlength="2000" data-counter="#notes-count"
									placeholder="Gate code, parking info, or specific instructions for the professional"><c:out
										value="${customerNotes}" /></textarea>

								<div class="hint">
									<span></span> <span id="notes-count">0 / 2000</span>
								</div>

							</div>

							<div class="form-group">

								<label>Payment Method</label>

								<div class="pay-box">
									<span class="ico">&#128181;</span>

									<div>
										<b>Cash on Service Completion</b> <br> <small
											class="muted"> Pay the professional after the work is
											done. </small>
									</div>
								</div>

								<input type="hidden" name="paymentMethod" value="CASH">

							</div>

							<button type="submit" name="action" value="findProfessionals"
								class="btn ${professionalsSearched ? 'btn-ghost' : 'btn-primary'} btn-block" id="find-pros-btn">
								<c:out value="${professionalsSearched ? 'Refresh Available Professionals' : 'Find Available Professionals'}" />
							</button>

							<c:if test="${professionalsSearched}">

								<div id="pros-section">
									<hr style="margin: 1.5rem 0;border:0;border-top:1px solid var(--line)">

									<h2>2. Choose Your Professional</h2>

									<p class="muted">Verified partners available for your selected service and time slot.</p>

									<div class="note" id="stale-warning" hidden style="border-left-color:var(--accent);background:var(--warn-soft);margin-bottom:1rem">
										<b>Schedule or address changed.</b> Click <b>Refresh Available Professionals</b> above before confirming.
									</div>

									<c:choose>

										<c:when test="${empty availableProfessionals}">

											<div class="empty">

												<div class="ico">&#128533;</div>

												<h3>No Professionals Available</h3>

												<p>We couldn't find an available professional for this
													service and time. Try another date or address.</p>

											</div>

										</c:when>

										<c:otherwise>

											<div class="professional-options">

												<c:forEach var="professional"
													items="${availableProfessionals}">

													<label class="professional-option"> <input
														type="radio" name="professionalId"
														value="${professional.professionalId}" required
														<c:if test="${professional.professionalId eq selectedProfessionalId}">
                                                               checked
                                                           </c:if>>

														<span class="professional-option-content">
															<span style="display:flex;flex-wrap:wrap;align-items:center;gap:.45rem">
																<strong><c:out value="${professional.fullName}" /></strong>
																<c:if test="${professional.cityMatch}">
																	<span class="badge default">In your city</span>
																</c:if>
																<c:if test="${professional.reviewCount > 0}">
																	<span class="rating-pill">&#11088; <c:out value="${professional.averageRating}" /> (<c:out value="${professional.reviewCount}" />)</span>
																</c:if>
																<c:if test="${professional.reviewCount == 0}">
																	<span class="pill">New partner</span>
																</c:if>
															</span>

															<span class="professional-experience">
																<c:out value="${professional.experienceYears}" /> yrs exp
																<c:if test="${professional.completedJobs > 0}"> &middot; <c:out value="${professional.completedJobs}" /> jobs completed</c:if>
																<c:if test="${not empty professional.serviceCity}"> &middot; <c:out value="${professional.serviceCity}" /></c:if>
															</span>

															<c:if test="${not empty professional.bio}">
																<span class="muted"><c:out value="${professional.bio}" /></span>
															</c:if>
														</span>

													</label>

												</c:forEach>

											</div>

											<button type="submit" name="action" value="confirmBooking" id="confirm-booking-btn"
												class="btn btn-primary btn-block" style="margin-top: 1.25rem">
												Confirm Booking &amp; Pay &#8377;<c:out value="${service.basePrice}" /> Later
											</button>

										</c:otherwise>

									</c:choose>
								</div>

							</c:if>

						</form>

					</c:otherwise>

				</c:choose>

			</section>

			<aside class="card sticky">

				<h3>Order Summary</h3>

				<div
					style="display: flex; gap: .9rem; align-items: center; margin: .75rem 0 1rem">

					<div class="booking-ico"
						data-icon-for="<c:out value='${service.categoryName} ${service.serviceName}'/>">
						&#127968;</div>

					<div>

						<b><c:out value="${service.serviceName}" /></b> <br> <span
							class="pill"> <c:out value="${service.categoryName}" />
						</span>

					</div>

				</div>

				<p class="muted" style="font-size: .9rem">
					<c:out value="${service.description}" />
				</p>

				<c:if test="${service.reviewCount > 0}">
					<div class="summary-row">
						<span>Rating</span>
						<b>&#11088; <c:out value="${service.averageRating}" /> (<c:out value="${service.reviewCount}" /> reviews)</b>
					</div>
				</c:if>

				<div class="summary-row">
					<span>Duration</span> <b><c:out
							value="${service.durationMinutes}" /> min</b>
				</div>

				<div class="summary-row">
					<span>Payment</span> <b>Cash on completion</b>
				</div>

				<div class="summary-row summary-total">
					<span>Total</span> <span>&#8377;<c:out
							value="${service.basePrice}" /></span>
				</div>

			</aside>

		</div>

	</div>
</main>

<%@ include file="fragments/footer.jspf"%>
