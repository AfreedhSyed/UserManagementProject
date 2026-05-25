<%-- 
- File Header         : Dashboard.jsp
- Description         : Main dashboard page for handling user management,
                        search, sorting, pagination, CRUD operations,
                        profile management, password management,
                        session validation, and logout functionality.
- Author              : Afreedh Syed
- Created On          : April 2026
- Maintenance History : Initial Version.
- Copyright           : iTech Workshop Private Limited 2001-2026
- All rights reserved.
--%>
<%@ page language="java" contentType="text/html; charset=ISO-8859-1"
	pageEncoding="ISO-8859-1"%>
<!DOCTYPE html>
<html>
<head>
<meta charset="ISO-8859-1">
<title>Dashboard</title>
<script src="../js/resources/jquery-3.6.0.min.js"></script>
<script src="../js/resources/popper.min.js"></script>
<script src="../js/resources/bootstrap.min.js"></script>
<script src="../js/resources/sweetalert2.all.min.js"></script>
<script src="../js/dashboard.js"></script>
<script src="../js/userActions.js"></script>
<script src="../js/editProfile.js"></script>
<script src="../js/userRegistration.js"></script>
<script src="../js/changePassword.js"></script>
<script src="../js/logout.js"></script>
<script>
	
	$(document).on("click", "#changePasswordItem", function() {
	    let clickedBtn = $(this);
	    $.post("/UserManagementProject/admin", { action: "checkSession" }, function() {
	        adminId = clickedBtn.data("id");
	        $("#changePasswordModal").modal("show");
	    });
	});
	
	$(document).on("click", "#addUserbtn", function() {
	    let clickedBtn = $(this);
	    $.post("/UserManagementProject/admin", { action: "checkSession" }, function() {
	        adminId = clickedBtn.data("id");
	        $("#addUserModal").modal("show");
	    });
	});
	
	$(document).on("click", "#editProfileItem", function() {
	    let clickedBtn = $(this);
	    $.post("/UserManagementProject/admin", { action: "checkSession" }, function() {
	        adminId = clickedBtn.data("id");
	        $("#editProfileModal").modal("show");
	    });
	});
	
	$(document)
	.ajaxError(
			function(event, jqXHR, ajaxSettings, thrownError) {
				if (jqXHR.status === 401) {
					window.location.href = "/UserManagementProject/sessionExpired.html";
				}
			});
</script>

<link rel="stylesheet" href="../css/bootstrap.min.css" />
<link rel="stylesheet" href="../css/Dashboard.css" />
<link rel="stylesheet" href="../css/loginPage.css" />
<link rel="stylesheet" href="../css/sweetalert2.min.css">
</head>
<body>
	<%
	String sAdminId = (String) session.getAttribute("AdminId");
	if(sAdminId==null || sAdminId.isEmpty())
	{
		response.sendRedirect("/UserManagementProject/sessionExpired.html");
	}
	%>
	<div id="dashboard-init-loader"
		style="position: fixed; inset: 0; background: #f2f2f9; z-index: 9999; display: flex; flex-direction: column; justify-content: center; align-items: center;">
		<div class="spinner-border text-primary" role="status"
			style="width: 3.5rem; height: 3.5rem;"></div>
		<h4 style="margin-top: 20px; color: #142d4c; font-family: sans-serif;">Loading
			Dashboard Data...</h4>
	</div>
	<div id="page-wrapper" style="display: none;">

		<input type="hidden" id="adminId" value="<%=sAdminId%>">
		<header class="main-header">
			<div class="welcome-container">
				<h3 id="welcome-heading">
					Hi,
					<%=session.getAttribute("AdminFirstName")%></h3>
			</div>
			 
			
			<div class="logo-container">
				<h1 class="logo">User Management System</h1>
			</div>
			 <div class="header-right-section">
			
			<div class="dropdown">
				<a id="profile-dropdown" class="nav-link dropdown-toggle" href=""
					data-toggle="dropdown" role="button" aria-expanded="false"> <img
					alt="Profile" id="profile-icon"
					src="../images/account-white-icon.svg">
				</a>
				<ul class="dropdown-menu">
					<li class="px-4 py-2 border-bottom mb-1">
						<div class="d-flex align-items-center">
							<img src="../images/person (2).svg" class="menu-icon mr-2"
								style="width: 20px;"> <span
								class="text-dark font-weight-bold"> <%=session.getAttribute("AdminFirstName") + " " + session.getAttribute("AdminLastName")%>
							</span>
						</div> <small class="text-muted">Administrator</small>
					</li>

					<li><a class="dropdown-item d-flex align-items-center"
						id="editProfileItem" onclick="getAdmin('<%=sAdminId%>')"
						data-toggle="modal" href="#editProfileModal"> <img
							src="../images/user-avatar.png" class="menu-icon"> Edit
							Profile
					</a></li>
					<li><a class="dropdown-item d-flex align-items-center"
						id="changePasswordItem" data-toggle="modal"
						data-target="#changePasswordModal"> <img
							src="../images/key.svg" class="menu-icon"> Change Password
					</a></li>
					<div class="dropdown-divider"></div>
					<li><a
						class="dropdown-item d-flex align-items-center text-danger"
						onclick="logoutAdmin()"> <img src="../images/exit.png"
							class="menu-icon"> Log Out
					</a></li>
				</ul>
			</div>
			<div id="live-clock" class="clock-box"></div>
			</div>
		</header>
		<div class="page-content">
			<div id="search-user-block">
				<form id="userSearchForm" class="card p-2 shadow-sm font-sm"
					autocomplete="off">
					<div class="form-row ">
						<div class="form-group col-md-2">
							<label>First Name</label>
							<div class="d-flex">
								<select class="form-control form-control-sm mr-2"
									id="firstNameCondition" style="max-width: 30%;">
									<option value="startsWith">SW</option>
									<option value="endsWith">EW</option>
									<option value="contains">CN</option>
									<option value="equals">EQ</option>
								</select> <input type="text" id="search-fn"
									class="form-control-sm form-control" name="firstName"
									placeholder="Enter first name">
							</div>
						</div>
						<div class="form-group col-md-2">
							<label>Last Name</label>
							<div class="d-flex">
								<select class="form-control form-control-sm  mr-2"
									id="lastNameCondition" style="max-width: 30%;">
									<option value="startsWith">SW</option>
									<option value="endsWith">EW</option>
									<option value="contains">CN</option>
									<option value="equals">EQ</option>
								</select> <input type="text" id="search-ln"
									class="form-control form-control-sm" name="lastName"
									placeholder="Enter last name">
							</div>
						</div>
						<div class="form-group col-md-2">
							<label>Email</label>
							<div class="d-flex">
								<select class="form-control form-control-sm  mr-2"
									id="emailCondition" style="max-width: 30%;">
									<option value="startsWith">SW</option>
									<option value="endsWith">EW</option>
									<option value="contains">CN</option>
									<option value="equals">EQ</option>
								</select> <input type="text" id="search-email"
									class="form-control form-control-sm" name="email"
									placeholder="Enter email">
							</div>
						</div>
						<div class="form-group col-md-2">
							<label>Contact</label>
							<div class="d-flex">
								<select class="form-control form-control-sm mr-2"
									id="contactCondition" style="max-width: 30%;">
									<option value="startsWith">SW</option>
									<option value="endsWith">EW</option>
									<option value="contains">CN</option>
									<option value="equals">EQ</option>
								</select> <input type="text" id="search-contact"
									class="form-control form-control-sm" name="contact"
									placeholder="Enter Contact">
							</div>
						</div>
						<div class="form-group col-md-2">
							<label>Gender</label>
							<div class="d-flex">
								<select class="form-control form-control-sm" id="search-gender">
									<option value="">Select Gender</option>
									<option value="Male">Male</option>
									<option value="Female">Female</option>
									<option value="Non-binary">Non-binary</option>
									<option value="Other">Other</option>
									<option value="PNTS">Prefer not to say</option>
								</select>
							</div>
						</div>
						<div class="form-group col-md-2">
							<label>Address</label>
							<div class="d-flex">
								<select class="form-control form-control-sm  mr-2"
									id="addressCondition" style="max-width: 30%;">
									<option value="startsWith">SW</option>
									<option value="endsWith">EW</option>
									<option value="contains">CN</option>
									<option value="equals">EQ</option>
								</select> <input type="text" id="search-address"
									class="form-control form-control-sm" name="address"
									placeholder="Enter address">
							</div>
						</div>
						<div id="search-btns">
							<div class="d-flex justify-content-end">
								<button type="button" onclick="clearSearchForm()"
									class="btn btn-sm btn-secondary mr-3">Clear</button>
								<button type="button" onclick="searchBtnClicked()"
									class="btn btn-sm btn-primary mr-3">Search</button>
							</div>
						</div>
					</div>
				</form>
			</div>
			<div id="user-list-block"></div>
			<div id="crud-user">
				<button type="button" onclick="deleteUsers()" id="delete-btn"
					class="btn btn-sm btn-danger mr-2">Delete</button>
				<button type="button" class="btn btn-sm btn-primary mr-2"
					id="addUserbtn" data-toggle="modal" data-target="#addUserModal">Add</button>
			</div>
			<div class="modal fade" id="addUserModal" tabindex="-1" role="dialog"
				data-backdrop="static" aria-labelledby="addUserModalCenterTitle"
				aria-hidden="true">
				<div class="modal-dialog modal-dialog-centered modal-lg "
					role="document">
					<div class="modal-content">
						<div class="modal-header">
							<h4 class="modal-title" id="exampleModalLongTitle">Add User</h4>
							<button type="button" class="close custom-close"
								onclick=resetRegisterForm() data-dismiss="modal"
								aria-label="Close">
								<span aria-hidden="true">&times;</span>
							</button>
						</div>
						<div class="modal-body">
							<form id="userRegistrationForm">
								<div class="form-row mb-3">
									<div class="form-group col-sm-4">
										<label for="register-user-first-name">First Name <span
											class="text text-danger">*</span>
										</label> <input type="text" class="form-control"
											id="register-user-first-name" required /> <span
											class="text text-danger error-msg" id="add-first-name-err"></span>
									</div>
									<div class="form-group col-sm-4">
										<label for="register-user-middle-name">Middle Name</label> <input
											type="text" class="form-control"
											id="register-user-middle-name" />
											<span
											class="text text-danger error-msg" id="add-middle-name-err"></span>
									</div>
									<div class="form-group col-sm-4">
										<label for="register-user-last-name">Last Name <span
											class="text text-danger">*</span>
										</label> <input type="text" class="form-control"
											id="register-user-last-name" required /> <span
											class="text text-danger error-msg" id="add-last-name-err"></span>
									</div>
								</div>
								<div class="form-row mb-3">
									<div class="form-group col-sm-4">
										<label for="register-user-email">Email <span
											class="text text-danger">*</span>
										</label> <input type="email" class="form-control"
											id="register-user-email" required /> <span
											class="text text-danger error-msg" id="add-email-err"></span>
									</div>
									<div class="form-group col-sm-4">
										<label for="register-user-contact">Contact<span
											class="text text-danger">*</span></label> <input type="tel"
											class="form-control" id="register-user-contact" required />
										<span class="text text-danger error-msg" id="add-contact-err"></span>
									</div>
									<div class="form-group col-sm-4">
										<label for="register-user-gender">Gender <span
											class="text text-danger">*</span>
										</label> <select class="form-control" id="register-user-gender">
											<option value="">Select Gender</option>
											<option value="Male">Male</option>
											<option value="Female">Female</option>
											<option value="Non-binary">Non-binary</option>
											<option value="Other">Other</option>
											<option value="PNTS">Prefer not to say</option>
										</select> <span class="text text-danger error-msg" id="add-gender-err"></span>
									</div>
								</div>
								<div class="form-row mb-3">
									<div class="form-group col-sm-4">
										<label for="register-user-dob">Date of Birth<span
											class="text text-danger">*</span>
										</label> <input type="date" class="form-control max-today"
											id="register-user-dob" /> <span
											class="text text-danger error-msg" id="add-dob-err"></span>

									</div>
									<div class="form-group col-sm-6">
										<label for="register-user-address">Address</label>
										<textarea class="form-control" id="register-user-address"
											rows="1" style="resize: none"></textarea>
									</div>

									<span class="text text-danger error-msg" id="add-address-err"></span>
								</div>
								<div class="d-flex justify-content-end">
									<button type="button" id="user-clear-btn"
										onclick=resetRegisterForm() class="btn btn-secondary mr-3">Clear</button>
									<button type="button"
										onclick="registerUser(event,'<%=sAdminId%>')"
										id="register-user-btn" class="btn btn-primary">Save</button>
								</div>
							</form>
						</div>
					</div>
				</div>
			</div>
			<div class="modal fade" id="changePasswordModal" tabindex="-1"
				data-backdrop="static" aria-labelledby="changePasswordModalLabel"
				aria-hidden="true">
				<div class="modal-dialog modal-dialog-centered"
					style="max-width: 350px;">
					<div class="modal-content">
						<div class="modal-header">
							<h4 class="modal-title fs-3" id="changePasswordModalLabel">Change
								Password</h4>
							<button type="button" class="close custom-close"
								onclick=clearChangePasswordForm() data-dismiss="modal"
								aria-label="Close">&times;</button>
						</div>
						<div class="modal-body">
							<form id="changePasswordForm" autocomplete="off">
								<div class="mb-3">
									<label for="curr-pwd" class="col-form-label">Current
										Password:</label>
									<div class="input-group">
										<input type="password" class="form-control" id="curr-pwd"
											required />

										<div class="input-group-append">
											<button class="btn btn-outline-secondary toggle-pwd"
												tabindex="-1" onclick="togglePassword2('curr-pwd',this)"
												type="button">
												<span class="eye-icon"><img src="../images/eye.svg">
												</span>
											</button>
										</div>
									</div>
									<span class="text text-danger error-msg" id="curr-pwd-err"></span>
								</div>
								<div class="mb-3">
									<label for="new-pwd" class="col-form-label">New
										Password:</label>
									<div class="input-group">
										<input type="password" class="form-control" id="new-pwd"
											required />

										<div class="input-group-append">
											<button class="btn btn-outline-secondary toggle-pwd"
												tabindex="-1" onclick="togglePassword2('new-pwd',this)"
												type="button">
												<span class="eye-icon"><img src="../images/eye.svg">
												</span>
											</button>
										</div>
									</div>
									<span class="text text-danger error-msg" id="new-pwd-err"></span>
								</div>
								<div class="mb-3">
									<label for="confirm-pwd" class="col-form-label">Confirm
										Password:</label>
									<div class="input-group">
										<input type="password" class="form-control" id="confirm-pwd"
											required />
										<div class="input-group-append">
											<button class="btn btn-outline-secondary toggle-pwd"
												tabindex="-1" onclick="togglePassword2('confirm-pwd',this)"
												type="button">
												<span class="eye-icon"><img src="../images/eye.svg">
												</span>
											</button>
										</div>
									</div>
									<script>
										document.getElementById("confirm-pwd")
												.addEventListener("paste",
														function(e) {
															e.preventDefault();
														});
									</script>
									<span class="text text-danger error-msg" id="confirm-pwd-err"></span>
								</div>
								<div class="d-flex justify-content-end">
								<button type="button" class="btn btn-secondary mr-2"
									onclick="clearChangePasswordForm()">Clear</button>
								<button type="button" class="btn btn-primary"
									onclick="passwordValidation('<%=sAdminId%>')">Change
									Password</button>
									</div>
							</form>
						</div>

					</div>
				</div>
			</div>
			<div id="modalContainer">
				<div class="modal fade" id="editProfileModal" tabindex="-1"
					data-backdrop="static" data-keyboard="false"
					aria-labelledby="editProfileModalLabel" aria-hidden="true">
					<div class="modal-dialog modal-dialog-centered modal-lg">
						<div class="modal-content">
							<div class="modal-header pt-1 pb-1 justify-content-center">
								<h4 class="modal-title w-100 text-center"
									id="editProfileModalLabel">Edit Profile</h4>
								<button type="button" class="close custom-close"
									data-dismiss="modal">&times;</button>
							</div>
							<div class="modal-body">
								<form id="editProfileForm">
									<div class="form-row mb-3">
										<div class="form-group col-sm-4">
											<label for="edit-admin-id">Admin ID <span
												class="text text-danger">*</span>
											</label> <input type="text" class="form-control" id="edit-admin-id"
												required readonly /> <span
												class="text text-danger error-msg" id="edit-admin-id-err"></span>
										</div>
									</div>
									<div class="form-row mb-3">
										<div class="form-group col-sm-4">
											<label for="edit-admin-first-name">First Name <span
												class="text text-danger">*</span>
											</label> <input type="text" class="form-control"
												id="edit-admin-first-name" required /> <span
												class="text text-danger error-msg"
												id="edit-admin-first-name-err"></span>
										</div>

										<div class="form-group col-sm-4">
											<label for="edit-admin-middle-name">Middle Name</label> <input
												type="text" class="form-control" id="edit-admin-middle-name" />
												<span class="text text-danger error-msg" id="edit-admin-middle-name-err"></span>
										</div>

										<div class="form-group col-sm-4">
											<label for="edit-admin-last-name">Last Name <span
												class="text text-danger">*</span>
											</label> <input type="text" class="form-control"
												id="edit-admin-last-name" required /> <span
												class="text text-danger error-msg"
												id="edit-admin-last-name-err"></span>
										</div>
									</div>

									<div class="form-row mb-3">
										<div class="form-group col-sm-4">
											<label for="edit-admin-email">Email <span
												class="text text-danger">*</span>
											</label> <input type="email" class="form-control"
												id="edit-admin-email" required /> <span
												class="text text-danger error-msg" id="edit-admin-email-err"></span>
										</div>

										<div class="form-group col-sm-4">
											<label for="edit-admin-contact">Contact <span
												class="text text-danger">*</span>
											</label> <input type="tel" class="form-control"
												id="edit-admin-contact" required /> <span
												class="text text-danger error-msg"
												id="edit-admin-contact-err"></span>
										</div>
										<div class="form-group col-sm-4">
											<label for="edit-admin-gender">Gender <span
												class="text text-danger">*</span>
											</label> <select class="form-control" id="edit-admin-gender">
												<option value="">Select Gender</option>
												<option value="Male">Male</option>
												<option value="Female">Female</option>
												<option value="Non-binary">Non-binary</option>
												<option value="Other">Other</option>
												<option value="PNTS">Prefer not to say</option>
											</select> <span class="text text-danger error-msg"
												id="edit-admin-gender-err"></span>
										</div>
									</div>

									<div class="form-row mb-3">
										<div class="form-group col-sm-8">
											<label for="edit-admin-address">Address</label>
											<textarea class="form-control" id="edit-admin-address"
												rows="1" style="resize: none"></textarea>
										</div>
										<div class="form-group col-sm-4">
											<label for="edit-admin-dob">Date of Birth<span
												class="text text-danger">*</span>
											</label> <input type="date" class="form-control max-today" id="edit-admin-dob" />
											<span class="text text-danger error-msg"
												id="edit-admin-dob-err"></span>
										</div>
									</div>

									<div class="form-row mb-3">
										<div class="form-group col-sm-7">
											<label for="edit-admin-fp-question">Security Question
												<span class="text text-danger">*</span>
											</label> <select class="form-control" id="edit-admin-fp-question">
												<option value="">Select Question</option>
												<option
													value="What was the name of your childhood best friend?">
													What was the name of your childhood best friend?</option>
												<option value="What was the name of your first school?">
													What was the name of your first school?</option>
												<option value="What is your favorite movie? ">What
													is your favorite movie?</option>
											</select> <span class="text text-danger error-msg"
												id="edit-admin-question-err"></span>
										</div>
										<div class="form-group col-sm-5">
											<label for="edit-admin-fp-answer">Answer <span
												class="text text-danger">*</span>
											</label> <input type="tel" class="form-control"
												id="edit-admin-fp-answer" required /> <span
												class="text text-danger error-msg"
												id="edit-admin-answer-err"></span>
										</div>
									</div>

									<div class="d-flex justify-content-end">
										<button type="button" id="edit-clear"
											onclick=clearEditProfile(event) class="btn btn-dark mr-3 t">Clear</button>
										<button type="button" id="submit-btn"
											onclick=updateAdmin(event) class="btn btn-primary">
											submit</button>
									</div>

								</form>

							</div>
						</div>
					</div>
				</div>
			</div>
		</div>

		
		<div id="customLogoutOverlay">
			<div id="customLogoutBox">
				<div class="logout-icon">!</div>
				<h2>Are you sure?</h2>
				<p>You will be logged out!</p>
				<div class="logout-btn-container">
					<button id="confirmLogoutBtn" class="logout-btn">Logout</button>
					<button id="cancelLogoutBtn" class="cancel-btn">Cancel</button>
				</div>
			</div>
		</div>


		<footer class="main-footer">
			<p style="margin-bottom: 0px">2026 User Management System | All
				Rights Reserved</p>
		</footer>
	</div>
</body>
</html>