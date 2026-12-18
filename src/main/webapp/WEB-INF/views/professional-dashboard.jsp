<%@ page contentType="text/html;charset=UTF-8"
         pageEncoding="UTF-8"
         isELIgnored="false" %>

<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>

<c:set var="pageTitle" value="Professional Dashboard"/>
<c:set var="activeNav" value="dashboard"/>

<%@ include file="fragments/head.jspf"%>
<%@ include file="fragments/navbar-professional.jspf"%>

<main class="page">

    <div class="container">

        <div class="page-head">

            <div>
                <h1>Professional Dashboard</h1>

                <p>
                    Welcome,
                    <strong>
                        <c:out value="${sessionScope.fullName}"/>
                    </strong>
                    <c:if test="${not empty profile}">
                        &middot; <c:out value="${profile.serviceCity}" />
                        <c:if test="${profile.reviewCount > 0}">
                            &middot; &#11088; <c:out value="${profile.averageRating}" /> (<c:out value="${profile.reviewCount}" /> reviews)
                        </c:if>
                    </c:if>
                </p>
            </div>

            <a class="btn btn-ghost" href="${ctx}/profile">Edit Profile &amp; Services</a>

        </div>

        <c:if test="${not empty accountMessage}">

            <div class="card empty">

                <div class="ico">&#128274;</div>

                <h2>Account Verification</h2>

                <p>
                    <c:out value="${accountMessage}"/>
                </p>

            </div>

        </c:if>

        <c:if test="${empty accountMessage}">

            <div class="card" style="margin-bottom:1.5rem;">

                <div class="page-head" style="margin-bottom:.75rem">

                    <div>
                        <h3>Booking Availability</h3>

                        <p class="muted">
                            Control whether customers can select you
                            for new bookings.
                        </p>
                    </div>

                    <c:choose>

                        <c:when test="${isAvailable}">
                            <span class="badge status-completed">
                                Available
                            </span>
                        </c:when>

                        <c:otherwise>
                            <span class="badge status-cancelled">
                                Unavailable
                            </span>
                        </c:otherwise>

                    </c:choose>

                </div>

                <form method="post"
                      action="${ctx}/professional-dashboard">

                    <input type="hidden"
                           name="action"
                           value="toggleAvailability">

                    <c:choose>

                        <c:when test="${isAvailable}">

                            <input type="hidden"
                                   name="available"
                                   value="false">

                            <button type="submit"
                                    class="btn btn-danger btn-sm">
                                Go Unavailable
                            </button>

                        </c:when>

                        <c:otherwise>

                            <input type="hidden"
                                   name="available"
                                   value="true">

                            <button type="submit"
                                    class="btn btn-primary btn-sm">
                                Become Available
                            </button>

                        </c:otherwise>

                    </c:choose>

                </form>

            </div>

            <div class="grid grid-4" style="margin-bottom:1.5rem">

                <div class="card stat">
                    <div class="stat-icon amber">&#128232;</div>
                    <div>
                        <b><c:out value="${fn:length(bookingRequests)}"/></b>
                        <span>New Requests</span>
                    </div>
                </div>

                <div class="card stat">
                    <div class="stat-icon">&#128736;&#65039;</div>
                    <div>
                        <b><c:out value="${fn:length(assignedBookings)}"/></b>
                        <span>Upcoming Jobs</span>
                    </div>
                </div>

                <div class="card stat">
                    <div class="stat-icon green">&#9989;</div>
                    <div>
                        <b><c:out value="${fn:length(completedBookings)}"/></b>
                        <span>Completed Jobs</span>
                    </div>
                </div>

                <div class="card stat">
                    <div class="stat-icon green">&#128176;</div>
                    <div>
                        <b>&#8377;<c:out value="${totalEarnings}"/></b>
                        <span>Total Earnings</span>
                    </div>
                </div>

            </div>

            <section class="section" style="padding-top:1rem">

                <div class="page-head">
                    <div>
                        <h2>New Booking Requests</h2>
                        <p>Customers who have selected you for their service.</p>
                    </div>
                </div>

                <c:choose>

                    <c:when test="${empty bookingRequests}">

                        <div class="card empty">
                            <div class="ico">&#128232;</div>
                            <h3>No New Requests</h3>
                            <p>New bookings selected for you will appear here.</p>
                        </div>

                    </c:when>

                    <c:otherwise>

                        <c:forEach var="booking" items="${bookingRequests}">

                            <article class="card booking">

                                <div class="booking-ico">
                                    &#128717;
                                </div>

                                <div>

                                    <h3>
                                        <c:out value="${booking.serviceName}"/>
                                    </h3>

                                    <div class="kv">
                                        <span>
                                            Booking #
                                            <b><c:out value="${booking.bookingId}"/></b>
                                        </span>

                                        <span>
                                            &#128337; <b><c:out value="${booking.formattedScheduledAt}"/></b>
                                        </span>
                                    </div>

                                    <div class="kv">
                                        <span>Customer: <b><c:out value="${booking.customerName}"/></b></span>
                                    </div>

                                    <div class="kv">
                                        <span>&#128205; <c:out value="${booking.serviceAddress}"/></span>
                                    </div>

                                    <c:if test="${not empty booking.customerNotes}">
                                        <div class="note">
                                            <b>Customer Notes:</b>
                                            <c:out value="${booking.customerNotes}"/>
                                        </div>
                                    </c:if>

                                </div>

                                <div class="booking-side">

                                    <span class="badge status-pending">
                                        PENDING
                                    </span>

                                    <span class="price">
                                        <small>&#8377;</small><c:out value="${booking.price}"/>
                                    </span>

                                    <form method="post"
                                          action="${ctx}/professional-dashboard">

                                        <input type="hidden"
                                               name="action"
                                               value="accept">

                                        <input type="hidden"
                                               name="bookingId"
                                               value="${booking.bookingId}">

                                        <button type="submit"
                                                class="btn btn-primary btn-sm">
                                            Accept
                                        </button>

                                    </form>

                                    <form method="post"
                                          action="${ctx}/professional-dashboard"
                                          data-confirm="Declining this request will cancel the booking and payment record."
                                          data-confirm-title="Decline booking #${booking.bookingId}?"
                                          data-confirm-yes="Yes, decline"
                                          data-confirm-no="Keep request">

                                        <input type="hidden"
                                               name="action"
                                               value="decline">

                                        <input type="hidden"
                                               name="bookingId"
                                               value="${booking.bookingId}">

                                        <button type="submit"
                                                class="btn btn-danger btn-sm">
                                            Decline
                                        </button>

                                    </form>

                                </div>

                            </article>

                        </c:forEach>

                    </c:otherwise>

                </c:choose>

            </section>

            <section class="section">

                <div class="page-head">
                    <div>
                        <h2>Upcoming Jobs</h2>
                        <p>Your accepted bookings.</p>
                    </div>
                </div>

                <c:choose>

                    <c:when test="${empty assignedBookings}">

                        <div class="card empty">
                            <h3>No Upcoming Jobs</h3>
                            <p>Accepted bookings will appear here.</p>
                        </div>

                    </c:when>

                    <c:otherwise>

                        <c:forEach var="booking" items="${assignedBookings}">

                            <article class="card booking">

                                <div class="booking-ico">
                                    &#128722;
                                </div>

                                <div>

                                    <h3>
                                        <c:out value="${booking.serviceName}"/>
                                    </h3>

                                    <div class="kv">
                                        <span>Booking #<b><c:out value="${booking.bookingId}"/></b></span>
                                        <span>&#128337; <b><c:out value="${booking.formattedScheduledAt}"/></b></span>
                                    </div>

                                    <div class="kv">
                                        <span>Customer: <b><c:out value="${booking.customerName}"/></b></span>
                                        <c:if test="${not empty booking.customerPhone}">
                                            <span>&#128222; <b><c:out value="${booking.customerPhone}"/></b></span>
                                        </c:if>
                                    </div>

                                    <div class="kv">
                                        <span>&#128205; <c:out value="${booking.serviceAddress}"/></span>
                                    </div>

                                    <c:if test="${not empty booking.customerNotes}">
                                        <div class="note">
                                            <b>Customer Notes:</b>
                                            <c:out value="${booking.customerNotes}"/>
                                        </div>
                                    </c:if>

                                </div>

                                <div class="booking-side">

                                    <span class="badge status-accepted">
                                        ACCEPTED
                                    </span>

                                    <span class="price">
                                        <small>&#8377;</small><c:out value="${booking.price}"/>
                                    </span>

                                    <form method="post"
                                          action="${ctx}/professional-dashboard"
                                          data-confirm="Confirm that the service has been completed and cash payment of ₹${booking.price} has been collected?"
                                          data-confirm-title="Complete booking #${booking.bookingId}?"
                                          data-confirm-yes="Yes, mark completed"
                                          data-confirm-no="Not yet">

                                        <input type="hidden"
                                               name="action"
                                               value="complete">

                                        <input type="hidden"
                                               name="bookingId"
                                               value="${booking.bookingId}">

                                        <button type="submit"
                                                class="btn btn-primary btn-sm">
                                            Mark Completed
                                        </button>

                                    </form>

                                </div>

                            </article>

                        </c:forEach>

                    </c:otherwise>

                </c:choose>

            </section>

            <section class="section">

                <div class="page-head">
                    <div>
                        <h2>Completed Jobs</h2>
                        <p>Your previously completed services.</p>
                    </div>
                </div>

                <c:choose>

                    <c:when test="${empty completedBookings}">

                        <div class="card empty">
                            <h3>No Completed Jobs Yet</h3>
                        </div>

                    </c:when>

                    <c:otherwise>

                        <c:forEach var="booking" items="${completedBookings}">

                            <article class="card booking">

                                <div class="booking-ico">
                                    &#9989;
                                </div>

                                <div>

                                    <h3>
                                        <c:out value="${booking.serviceName}"/>
                                    </h3>

                                    <div class="kv">
                                        <span>Booking #<b><c:out value="${booking.bookingId}"/></b></span>
                                        <span>&#128337; <b><c:out value="${booking.formattedScheduledAt}"/></b></span>
                                        <span>Customer: <b><c:out value="${booking.customerName}"/></b></span>
                                    </div>

                                </div>

                                <div class="booking-side">

                                    <span class="badge status-completed">
                                        COMPLETED
                                    </span>

                                    <span class="price">
                                        <small>&#8377;</small><c:out value="${booking.price}"/>
                                    </span>

                                </div>

                            </article>

                        </c:forEach>

                    </c:otherwise>

                </c:choose>

            </section>

        </c:if>

    </div>

</main>

<%@ include file="fragments/footer.jspf"%>
