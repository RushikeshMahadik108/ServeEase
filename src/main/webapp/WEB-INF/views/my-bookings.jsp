<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8"
	isELIgnored="false"%>
<%@ taglib prefix="c" uri="jakarta.tags.core"%>
<%@ taglib prefix="fn" uri="jakarta.tags.functions"%>
<c:set var="pageTitle" value="My Bookings" />
<c:set var="activeNav" value="bookings" />
<%@ include file="fragments/head.jspf"%>
<%@ include file="fragments/navbar.jspf"%>

<main class="page">
	<div class="container">
		<div class="page-head">
			<div>
				<h1>My bookings</h1>
				<p>Track status, reschedule or cancel pending bookings, and rate completed services.</p>
			</div>
			<a class="btn btn-primary" href="${ctx}/services">+ Book another
				service</a>
		</div>

		<c:choose>
			<c:when test="${empty bookings}">
				<div class="card empty">
					<div class="ico">&#128197;</div>
					<h3>No bookings found</h3>
					<p>You haven&rsquo;t booked any services yet. Explore our home
						services and book your first one.</p>
					<a class="btn btn-primary" href="${ctx}/services">Explore home
						services</a>
				</div>
			</c:when>
			<c:otherwise>
				<div class="chips" id="status-tabs" role="toolbar"
					aria-label="Filter by status"></div>

				<c:forEach var="booking" items="${bookings}">
					<article class="card booking"
						data-status="<c:out value='${booking.status}'/>">
						<div class="booking-ico"
							data-icon-for="<c:out value='${booking.serviceName}'/>">&#127968;</div>
						<div>
							<h3>
								<c:out value="${booking.serviceName}" />
							</h3>
							<div class="kv">
								<span>Booking #<b><c:out value="${booking.bookingId}" /></b></span>
								<span>&#128337; <b><c:out
											value="${booking.formattedScheduledAt}" /></b></span>
								<span>&#128181; <b>Cash (<c:out value="${booking.paymentStatus}" />)</b></span>
							</div>
							<div class="kv">
								<span>&#128205; <c:out
										value="${booking.serviceAddressSnapshot}" /></span>
							</div>
							<div class="kv">
								<span> Professional: <b> <c:choose>
											<c:when test="${not empty booking.professionalName}">
												<c:out value="${booking.professionalName}" />
											</c:when>
											<c:otherwise>
                    Not assigned
                </c:otherwise>
										</c:choose>
								</b>
								</span>
							</div>
							<c:if test="${not empty booking.customerNotes}">
								<div class="note">
									<b>Your notes:</b>
									<c:out value="${booking.customerNotes}" />
								</div>
							</c:if>

							<%-- Inline reschedule panel for PENDING bookings --%>
							<c:if test="${booking.status eq 'PENDING'}">
								<details class="inline-drawer">
									<summary>Reschedule date &amp; time</summary>
									<form action="${ctx}/my-bookings" method="post" class="inline-drawer-form">
										<input type="hidden" name="action" value="reschedule">
										<input type="hidden" name="bookingId" value="${booking.bookingId}">
										<input type="datetime-local" name="scheduledAt" min="${minimumDateTime}"
											value="${booking.isoScheduledAt}" required>
										<button type="submit" class="btn btn-primary btn-sm">Update slot</button>
									</form>
								</details>
							</c:if>

							<%-- Rating & review for COMPLETED bookings --%>
							<c:if test="${booking.status eq 'COMPLETED'}">
								<c:choose>
									<c:when test="${not empty booking.reviewRating}">
										<div class="review-saved">
											<span class="stars-row" aria-label="Rated ${booking.reviewRating} out of 5">
												<c:forEach begin="1" end="5" var="star">
													<span class="${star <= booking.reviewRating ? 'star-on' : 'star-off'}">&#9733;</span>
												</c:forEach>
											</span>
											<c:if test="${not empty booking.reviewComment}">
												<span class="muted">&ldquo;<c:out value="${booking.reviewComment}" />&rdquo;</span>
											</c:if>
										</div>
									</c:when>
									<c:otherwise>
										<details class="inline-drawer">
											<summary>&#11088; Rate &amp; review this service</summary>
											<form action="${ctx}/my-bookings" method="post" class="review-form">
												<input type="hidden" name="action" value="review">
												<input type="hidden" name="bookingId" value="${booking.bookingId}">
												<div class="star-picker" role="radiogroup" aria-label="Rating">
													<c:forEach begin="1" end="5" var="r">
														<label>
															<input type="radio" name="rating" value="${6 - r}" <c:if test="${6 - r == 5}">checked</c:if> required>
															<span>&#9733;</span>
														</label>
													</c:forEach>
												</div>
												<textarea name="comment" rows="2" maxlength="1000"
													placeholder="How was the professional's work? (optional)"></textarea>
												<button type="submit" class="btn btn-primary btn-sm">Submit review</button>
											</form>
										</details>
									</c:otherwise>
								</c:choose>
							</c:if>
						</div>
						<div class="booking-side">
							<span class="badge status-${fn:toLowerCase(booking.status)}"><c:out
									value="${booking.status}" /></span> <span class="price"><small>&#8377;</small>
							<c:out value="${booking.priceAtBooking}" /></span>
							<c:if test="${booking.status eq 'PENDING'}">
								<form action="${ctx}/my-bookings" method="post"
									data-confirm="This will cancel your pending booking. You can always book the service again later."
									data-confirm-title="Cancel booking #${booking.bookingId}?"
									data-confirm-yes="Yes, cancel booking"
									data-confirm-no="Keep booking">
									<input type="hidden" name="action" value="cancel">
									<input type="hidden" name="bookingId"
										value="${booking.bookingId}">
									<button type="submit" class="btn btn-danger btn-sm">Cancel
										booking</button>
								</form>
							</c:if>
							<c:if test="${(booking.status eq 'COMPLETED' or booking.status eq 'CANCELLED') and booking.serviceId > 0}">
								<a class="btn btn-ghost btn-sm" href="${ctx}/book-service?serviceId=${booking.serviceId}">Book again</a>
							</c:if>
						</div>
					</article>
				</c:forEach>
			</c:otherwise>
		</c:choose>
	</div>
</main>

<%@ include file="fragments/footer.jspf"%>
