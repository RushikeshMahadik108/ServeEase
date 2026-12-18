<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8"
	isELIgnored="false"%>
<%@ taglib prefix="c" uri="jakarta.tags.core"%>
<%@ taglib prefix="fn" uri="jakarta.tags.functions"%>
<c:set var="pageTitle" value="Admin Dashboard" />
<c:set var="activeNav" value="admin" />
<%@ include file="fragments/head.jspf"%>
<%@ include file="fragments/navbar-admin.jspf"%>

<main class="page">
	<div class="container">
		<div class="page-head">
			<div>
				<h1>Admin Control Center</h1>
				<p>Verify service professionals, manage the service catalog, and monitor bookings.</p>
			</div>
			<a class="btn btn-ghost" href="${ctx}/profile">My Profile</a>
		</div>

		<div class="grid grid-4" style="margin-bottom:1.75rem">
			<div class="card stat">
				<div class="stat-icon">&#128101;</div>
				<div>
					<b><c:out value="${stats.totalCustomers}" /></b>
					<span>Customers</span>
				</div>
			</div>
			<div class="card stat">
				<div class="stat-icon amber">&#128736;&#65039;</div>
				<div>
					<b><c:out value="${stats.verifiedPros}" /></b>
					<span>Verified Pros (<c:out value="${stats.pendingPros}" /> pending)</span>
				</div>
			</div>
			<div class="card stat">
				<div class="stat-icon">&#128230;</div>
				<div>
					<b><c:out value="${stats.activeServices}" /></b>
					<span>Active Services</span>
				</div>
			</div>
			<div class="card stat">
				<div class="stat-icon green">&#128176;</div>
				<div>
					<b>&#8377;<c:out value="${stats.totalRevenue}" /></b>
					<span><c:out value="${stats.completedBookings}" /> / <c:out value="${stats.totalBookings}" /> bookings done</span>
				</div>
			</div>
		</div>

		<div class="chips" id="admin-tabs" role="toolbar" aria-label="Admin sections" style="margin-bottom:1.25rem">
			<button type="button" class="chip ${activeTab eq 'professionals' ? 'active' : ''}" data-admin-tab="professionals">
				Professionals <span class="count"><c:out value="${fn:length(professionals)}" /></span>
			</button>
			<button type="button" class="chip ${activeTab eq 'catalog' ? 'active' : ''}" data-admin-tab="catalog">
				Services &amp; Categories <span class="count"><c:out value="${fn:length(services)}" /></span>
			</button>
			<button type="button" class="chip ${activeTab eq 'bookings' ? 'active' : ''}" data-admin-tab="bookings">
				Bookings Monitor <span class="count"><c:out value="${fn:length(recentBookings)}" /></span>
			</button>
			<button type="button" class="chip ${activeTab eq 'enquiries' ? 'active' : ''}" data-admin-tab="enquiries">
				Partner Enquiries <span class="count"><c:out value="${fn:length(enquiries)}" /></span>
			</button>
		</div>

		<%-- ================= TAB: PROFESSIONALS ================= --%>
		<section class="admin-panel" data-admin-panel="professionals" <c:if test="${activeTab ne 'professionals'}">hidden</c:if>>
			<c:choose>
				<c:when test="${empty professionals}">
					<div class="card empty">
						<div class="ico">&#128188;</div>
						<h3>No professionals registered yet</h3>
						<p>Professionals who sign up via Become a Professional will appear here for verification.</p>
					</div>
				</c:when>
				<c:otherwise>
					<c:forEach var="pro" items="${professionals}">
						<article class="card booking">
							<div class="booking-ico">&#128119;</div>
							<div>
								<div style="display:flex;flex-wrap:wrap;align-items:center;gap:.5rem">
									<h3 style="margin:0"><c:out value="${pro.fullName}" /></h3>
									<span class="badge ${pro.verificationStatus eq 'VERIFIED' ? 'status-completed' : (pro.verificationStatus eq 'REJECTED' ? 'status-cancelled' : 'status-pending')}">
										<c:out value="${pro.verificationStatus}" />
									</span>
									<span class="badge ${pro.accountStatus eq 'ACTIVE' ? 'status-accepted' : 'status-cancelled'}">
										<c:out value="${pro.accountStatus}" />
									</span>
								</div>
								<div class="kv">
									<span>&#9993;&#65039; <b><c:out value="${pro.email}" /></b></span>
									<span>&#128222; <b><c:out value="${pro.phone}" /></b></span>
									<span>&#128205; <b><c:out value="${pro.serviceCity}" />, <c:out value="${pro.serviceState}" /></b></span>
									<span>&#128188; <b><c:out value="${pro.experienceYears}" /> yrs exp</b></span>
								</div>
								<div class="kv">
									<span>Services: <b><c:out value="${empty pro.serviceNames ? 'None selected' : pro.serviceNames}" /></b></span>
									<c:if test="${pro.reviewCount > 0}">
										<span>&#11088; <b><c:out value="${pro.averageRating}" /> (<c:out value="${pro.reviewCount}" />)</b></span>
									</c:if>
									<span>Completed jobs: <b><c:out value="${pro.completedJobs}" /></b></span>
								</div>
								<c:if test="${not empty pro.bio}">
									<div class="note"><c:out value="${pro.bio}" /></div>
								</c:if>
							</div>
							<div class="booking-side">
								<c:if test="${pro.verificationStatus ne 'VERIFIED'}">
									<form method="post" action="${ctx}/admin-dashboard">
										<input type="hidden" name="action" value="verifyProfessional">
										<input type="hidden" name="tab" value="professionals">
										<input type="hidden" name="professionalId" value="${pro.userId}">
										<input type="hidden" name="status" value="VERIFIED">
										<button type="submit" class="btn btn-primary btn-sm">Approve</button>
									</form>
								</c:if>
								<c:if test="${pro.verificationStatus ne 'REJECTED'}">
									<form method="post" action="${ctx}/admin-dashboard">
										<input type="hidden" name="action" value="verifyProfessional">
										<input type="hidden" name="tab" value="professionals">
										<input type="hidden" name="professionalId" value="${pro.userId}">
										<input type="hidden" name="status" value="REJECTED">
										<button type="submit" class="btn btn-danger btn-sm">Reject</button>
									</form>
								</c:if>
								<form method="post" action="${ctx}/admin-dashboard">
									<input type="hidden" name="action" value="toggleUserStatus">
									<input type="hidden" name="tab" value="professionals">
									<input type="hidden" name="userId" value="${pro.userId}">
									<input type="hidden" name="status" value="${pro.accountStatus eq 'ACTIVE' ? 'INACTIVE' : 'ACTIVE'}">
									<button type="submit" class="btn btn-ghost btn-sm">
										<c:out value="${pro.accountStatus eq 'ACTIVE' ? 'Deactivate' : 'Activate'}" />
									</button>
								</form>
							</div>
						</article>
					</c:forEach>
				</c:otherwise>
			</c:choose>
		</section>

		<%-- ================= TAB: CATALOG ================= --%>
		<section class="admin-panel" data-admin-panel="catalog" <c:if test="${activeTab ne 'catalog'}">hidden</c:if>>
			<div class="split" style="margin-bottom:1.5rem">
				<div class="card">
					<h2>Add New Service</h2>
					<form method="post" action="${ctx}/admin-dashboard">
						<input type="hidden" name="action" value="createService">
						<input type="hidden" name="tab" value="catalog">
						<div class="row-2">
							<div class="form-group">
								<label for="categoryId">Category</label>
								<select id="categoryId" name="categoryId" required>
									<c:forEach var="cat" items="${categories}">
										<option value="${cat.categoryId}"><c:out value="${cat.categoryName}" /></option>
									</c:forEach>
								</select>
							</div>
							<div class="form-group">
								<label for="serviceName">Service name</label>
								<input type="text" id="serviceName" name="serviceName" maxlength="150" placeholder="e.g. Deep Carpet Cleaning" required>
							</div>
						</div>
						<div class="row-2">
							<div class="form-group">
								<label for="basePrice">Base price (&#8377;)</label>
								<input type="number" id="basePrice" name="basePrice" min="0" step="0.01" placeholder="499" required>
							</div>
							<div class="form-group">
								<label for="durationMinutes">Duration (minutes)</label>
								<input type="number" id="durationMinutes" name="durationMinutes" min="15" step="15" placeholder="60" required>
							</div>
						</div>
						<div class="form-group">
							<label for="svcDesc">Description</label>
							<textarea id="svcDesc" name="description" rows="2" placeholder="What is included in this service..."></textarea>
						</div>
						<button type="submit" class="btn btn-primary">Add Service</button>
					</form>
				</div>

				<div class="card">
					<h2>Add New Category</h2>
					<form method="post" action="${ctx}/admin-dashboard">
						<input type="hidden" name="action" value="createCategory">
						<input type="hidden" name="tab" value="catalog">
						<div class="form-group">
							<label for="categoryName">Category name</label>
							<input type="text" id="categoryName" name="categoryName" maxlength="100" placeholder="e.g. Pest Control" required>
						</div>
						<div class="form-group">
							<label for="catDesc">Description</label>
							<textarea id="catDesc" name="description" rows="2" placeholder="Short summary of this category"></textarea>
						</div>
						<button type="submit" class="btn btn-primary btn-block">Add Category</button>
					</form>

					<hr style="margin:1.25rem 0;border:0;border-top:1px solid var(--line)">
					<h3>Categories</h3>
					<div style="display:grid;gap:.55rem">
						<c:forEach var="cat" items="${categories}">
							<div style="display:flex;align-items:center;justify-content:space-between;gap:.5rem;padding:.5rem .7rem;background:var(--bg);border-radius:10px">
								<div>
									<b><c:out value="${cat.categoryName}" /></b>
									<span class="badge ${cat.active ? 'status-completed' : 'status-cancelled'}" style="margin-left:.35rem">
										<c:out value="${cat.active ? 'Active' : 'Hidden'}" />
									</span>
								</div>
								<form method="post" action="${ctx}/admin-dashboard" style="margin:0">
									<input type="hidden" name="action" value="toggleCategory">
									<input type="hidden" name="tab" value="catalog">
									<input type="hidden" name="categoryId" value="${cat.categoryId}">
									<input type="hidden" name="active" value="${not cat.active}">
									<button type="submit" class="btn btn-ghost btn-sm"><c:out value="${cat.active ? 'Hide' : 'Show'}" /></button>
								</form>
							</div>
						</c:forEach>
					</div>
				</div>
			</div>

			<div class="card">
				<h2>All Services</h2>
				<div class="table-wrap">
					<table class="data-table">
						<thead>
							<tr>
								<th>Service</th>
								<th>Category</th>
								<th>Price</th>
								<th>Duration</th>
								<th>Rating</th>
								<th>Status</th>
								<th>Action</th>
							</tr>
						</thead>
						<tbody>
							<c:forEach var="s" items="${services}">
								<tr>
									<td><b><c:out value="${s.serviceName}" /></b></td>
									<td><span class="pill"><c:out value="${s.categoryName}" /></span></td>
									<td>&#8377;<c:out value="${s.basePrice}" /></td>
									<td><c:out value="${s.durationMinutes}" /> min</td>
									<td>
										<c:choose>
											<c:when test="${s.reviewCount > 0}">&#11088; <c:out value="${s.averageRating}" /> (<c:out value="${s.reviewCount}" />)</c:when>
											<c:otherwise><span class="muted">No reviews</span></c:otherwise>
										</c:choose>
									</td>
									<td>
										<span class="badge ${s.active ? 'status-completed' : 'status-cancelled'}">
											<c:out value="${s.active ? 'Active' : 'Inactive'}" />
										</span>
									</td>
									<td>
										<form method="post" action="${ctx}/admin-dashboard" style="margin:0">
											<input type="hidden" name="action" value="toggleService">
											<input type="hidden" name="tab" value="catalog">
											<input type="hidden" name="serviceId" value="${s.serviceId}">
											<input type="hidden" name="active" value="${not s.active}">
											<button type="submit" class="btn btn-ghost btn-sm">
												<c:out value="${s.active ? 'Disable' : 'Enable'}" />
											</button>
										</form>
									</td>
								</tr>
							</c:forEach>
						</tbody>
					</table>
				</div>
			</div>
		</section>

		<%-- ================= TAB: BOOKINGS ================= --%>
		<section class="admin-panel" data-admin-panel="bookings" <c:if test="${activeTab ne 'bookings'}">hidden</c:if>>
			<div class="card">
				<h2>Recent Platform Bookings</h2>
				<c:choose>
					<c:when test="${empty recentBookings}">
						<p class="muted">No bookings recorded yet.</p>
					</c:when>
					<c:otherwise>
						<div class="table-wrap">
							<table class="data-table">
								<thead>
									<tr>
										<th>#</th>
										<th>Service</th>
										<th>Customer</th>
										<th>Professional</th>
										<th>Scheduled</th>
										<th>Amount</th>
										<th>Status</th>
										<th>Payment</th>
									</tr>
								</thead>
								<tbody>
									<c:forEach var="b" items="${recentBookings}">
										<tr>
											<td><b>#<c:out value="${b.bookingId}" /></b></td>
											<td><c:out value="${b.serviceName}" /></td>
											<td><c:out value="${b.customerName}" /></td>
											<td><c:out value="${empty b.professionalName ? 'Unassigned' : b.professionalName}" /></td>
											<td><c:out value="${b.formattedScheduledAt}" /></td>
											<td><b>&#8377;<c:out value="${b.priceAtBooking}" /></b></td>
											<td><span class="badge status-${fn:toLowerCase(b.status)}"><c:out value="${b.status}" /></span></td>
											<td><span class="pill"><c:out value="${b.paymentStatus}" /></span></td>
										</tr>
									</c:forEach>
								</tbody>
							</table>
						</div>
					</c:otherwise>
				</c:choose>
			</div>
		</section>

		<%-- ================= TAB: ENQUIRIES ================= --%>
		<section class="admin-panel" data-admin-panel="enquiries" <c:if test="${activeTab ne 'enquiries'}">hidden</c:if>>
			<div class="card">
				<h2>Partner Enquiries</h2>
				<c:choose>
					<c:when test="${empty enquiries}">
						<div class="empty">
							<div class="ico">&#128235;</div>
							<h3>No enquiries yet</h3>
							<p>Direct partner applications appear under the Professionals tab.</p>
						</div>
					</c:when>
					<c:otherwise>
						<div class="table-wrap">
							<table class="data-table">
								<thead>
									<tr>
										<th>Name</th>
										<th>Contact</th>
										<th>City</th>
										<th>Date</th>
										<th>Status</th>
										<th>Update</th>
									</tr>
								</thead>
								<tbody>
									<c:forEach var="enq" items="${enquiries}">
										<tr>
											<td><b><c:out value="${enq.fullName}" /></b></td>
											<td><c:out value="${enq.email}" /><br><small class="muted"><c:out value="${enq.phone}" /></small></td>
											<td><c:out value="${enq.city}" /></td>
											<td><c:out value="${enq.formattedCreatedAt}" /></td>
											<td><span class="pill"><c:out value="${enq.status}" /></span></td>
											<td>
												<form method="post" action="${ctx}/admin-dashboard" style="display:flex;gap:.4rem;margin:0">
													<input type="hidden" name="action" value="updateEnquiry">
													<input type="hidden" name="tab" value="enquiries">
													<input type="hidden" name="enquiryId" value="${enq.enquiryId}">
													<select name="status" style="padding:.35rem .5rem;font-size:.85rem">
														<option value="NEW" ${enq.status eq 'NEW' ? 'selected' : ''}>NEW</option>
														<option value="CONTACTED" ${enq.status eq 'CONTACTED' ? 'selected' : ''}>CONTACTED</option>
														<option value="ONBOARDED" ${enq.status eq 'ONBOARDED' ? 'selected' : ''}>ONBOARDED</option>
														<option value="CLOSED" ${enq.status eq 'CLOSED' ? 'selected' : ''}>CLOSED</option>
													</select>
													<button type="submit" class="btn btn-ghost btn-sm">Save</button>
												</form>
											</td>
										</tr>
									</c:forEach>
								</tbody>
							</table>
						</div>
					</c:otherwise>
				</c:choose>
			</div>
		</section>
	</div>
</main>

<%@ include file="fragments/footer.jspf"%>
