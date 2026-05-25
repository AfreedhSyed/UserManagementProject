<%-- 
- File Header       : User.jsp
- Description       : Displays a paginated, sortable table of users with edit/delete actions.
- Author            : Afreedh Syed
- Created On        : April 15, 2026
- Maintenance History : Refactored for coding standards compliance.
- Copyright         : iTech Workshop Private Limited 2001-2026
- All rights reserved.
--%>

<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.List" %>
<%@ page import="java.util.ArrayList" %>
<%@ page import="java.util.Map" %>
<%@ page import="com.expedium.demo.user.model.User" %>
<%@ page import="com.expedium.demo.user.model.SearchFilter" %>
<%@ page import="com.expedium.demo.user.service.UserService" %>
<%@ page import="org.apache.log4j.Logger" %>

<%
Logger logger = Logger.getLogger("User.jsp");
List<User> listUsers = null;
String sAdminId = null;
int iCountUsers = 0;
int iTotalPages = 0;
int iPage = 1;
int iPageSize = 10;
boolean bHasUsers = true;

if (session != null) 
{
	sAdminId = (String) session.getAttribute("AdminId");
}

UserService objUserService = new UserService();
String sAction = request.getParameter("action");
String sSortBy = request.getParameter("sortBy") != null ? request.getParameter("sortBy") : "";
String sSortOrder = request.getParameter("sortOrder") != null ? request.getParameter("sortOrder") : "";

if ("listAllUsers".equals(sAction)) 
{
	try 
	{
		if (request.getParameter("page") != null) 
		{
			iPage = Integer.parseInt(request.getParameter("page"));
		}

		if (request.getParameter("pageSize") != null) 
		{
			iPageSize = Integer.parseInt(request.getParameter("pageSize"));
		}
		listUsers = objUserService.getUsersWithPagination(sAdminId, iPage, iPageSize, sSortBy, sSortOrder);
		iCountUsers = objUserService.getTotalUserCount(sAdminId);
		iTotalPages = (int) Math.ceil((double) iCountUsers / iPageSize);
	} 
	catch (NumberFormatException e) 
	{
		logger.warn("Invalid number input: " + e.getMessage());
	}

}
else if ("searchUsers".equals(sAction)) 
{
	SearchFilter objSearchFilter = new SearchFilter();

	try 
	{
        iPage = request.getParameter("page") != null && !request.getParameter("page").trim().isEmpty()? Integer.parseInt(request.getParameter("page")): 1;
        iPageSize = request.getParameter("pageSize") != null && !request.getParameter("pageSize").trim().isEmpty() ? Integer.parseInt(request.getParameter("pageSize")): 10;
        objSearchFilter.setPage(iPage);
        objSearchFilter.setPageSize(iPageSize);
	}
	catch (NumberFormatException e) 
	{
	    logger.warn("Invalid number input: " + e.getMessage());
	}


	objSearchFilter.setAdminId(request.getParameter("AdminId") == null ? "" : request.getParameter("AdminId").trim());
	objSearchFilter.setFirstName(request.getParameter("FirstName") == null ? "" : request.getParameter("FirstName").trim());
	objSearchFilter.setFirstNameCondition(request.getParameter("FirstNameCondition") == null ? "" : request.getParameter("FirstNameCondition").trim());
	objSearchFilter.setLastName(request.getParameter("LastName") == null ? "" : request.getParameter("LastName").trim());
	objSearchFilter.setLastNameCondition(request.getParameter("LastNameCondition") == null ? "" : request.getParameter("LastNameCondition").trim());
	objSearchFilter.setEmail(request.getParameter("Email") == null ? "" : request.getParameter("Email").trim());
	objSearchFilter.setEmailCondition(request.getParameter("EmailCondition") == null ? "" : request.getParameter("EmailCondition").trim());
	objSearchFilter.setContact(request.getParameter("Contact") == null ? "" : request.getParameter("Contact").trim());
	objSearchFilter.setContactCondition(request.getParameter("ContactCondition") == null ? "" : request.getParameter("ContactCondition").trim());
	objSearchFilter.setAddress(request.getParameter("Address") == null ? "" : request.getParameter("Address").trim());
	objSearchFilter.setAddressCondition(request.getParameter("AddressCondition") == null ? "" : request.getParameter("AddressCondition").trim());
	objSearchFilter.setGender( request.getParameter("Gender") == null ? "" : request.getParameter("Gender").trim());
	objSearchFilter.setSortBy( request.getParameter("sortBy") == null ? "" : request.getParameter("sortBy").trim()	);
	objSearchFilter.setSortOrder(request.getParameter("sortOrder") == null ? "" : request.getParameter("sortOrder").trim());

	listUsers = objUserService.searchUsersByPagination(objSearchFilter);
	bHasUsers = listUsers != null && !listUsers.isEmpty();
	iCountUsers = objUserService.getSearchUserCount(objSearchFilter);
	iTotalPages = (int) Math.ceil((double) iCountUsers / objSearchFilter.getPageSize());

}
%>

<!DOCTYPE html>
<html>
<head>
    <link rel="stylesheet" type="text/css" href="../css/Dashboard.css">
    <link rel="stylesheet" type="text/css" href="../css/bootstrap.min.css">
    <link rel="stylesheet" type="text/css" href="../css/user.css">
   
</head>
<body>
	<script src="../js/userActions.js"></script>
	<div id="userListContainer">
		<div id="table-specific-loader" class="table-loader-overlay"
			style="display: none;">
			<div class="spinner"></div>
		</div>
		<div class="table-container">
			<table class="table table-sm table-bordered table-striped"
				id="user-table">
				<thead>
					<tr>
						<th><div class="th-content">
								<input type="checkbox" class="select-all">
							</div></th>
						<th><div class="th-content">SNo</div></th>
						<th class="<%=bHasUsers ? "sortable-header" : "disabled-sort"%>"
							id="sort-firstName"
							<%=bHasUsers ? "onclick=\"handleSort('userFirstName')\"" : ""%>>
							<div class="th-content">
								<span class="sort-spacer"></span><span>First Name</span>
								<%
								if (bHasUsers) {
								%>
								<img class="sort-icon"
									src="../images/sort-arrows-couple-pointing-up-and-down.png">
								<%
								}
								%>
							</div>
						</th>
						<th><div class="th-content">Middle Name</div></th>
						<th class="<%=bHasUsers ? "sortable-header" : "disabled-sort"%>"
							id="sort-lastName"
							<%=bHasUsers ? "onclick=\"handleSort('userLastName')\"" : ""%>>
							<div class="th-content">
								<span class="sort-spacer"></span><span>Last Name</span>
								<%
								if (bHasUsers) {
								%>
								<img class="sort-icon"
									src="../images/sort-arrows-couple-pointing-up-and-down.png">
								<%
								}
								%>
							</div>
						</th>
						<th class="<%=bHasUsers ? "sortable-header" : "disabled-sort"%>"
							id="sort-email"
							<%=bHasUsers ? "onclick=\"handleSort('userEmail')\"" : ""%>>
							<div class="th-content">
								<span class="sort-spacer"></span><span>Email</span>
								<%
								if (bHasUsers) {
								%>
								<img class="sort-icon"
									src="../images/sort-arrows-couple-pointing-up-and-down.png">
								<%
								}
								%>
							</div>
						</th>
						<th><div class="th-content">Contact</div></th>
						<th><div class="th-content">Gender</div></th>
						<th class="<%=bHasUsers ? "sortable-header" : "disabled-sort"%>"
							id="sort-dob"
							<%=bHasUsers ? "onclick=\"handleSort('userDob')\"" : ""%>>
							<div class="th-content">
								<span class="sort-spacer"></span><span>DOB</span>
								<%
								if (bHasUsers) {
								%>
								<img class="sort-icon"
									src="../images/sort-arrows-couple-pointing-up-and-down.png">
								<%
								}
								%>
							</div>
						</th>
						<th><div class="th-content">Address</div></th>
						<th><div class="th-content">Edit</div></th>
						<th><div class="th-content">Delete</div></th>
						<th><div class="th-content">Download</div></th>
					</tr>
				</thead>

				<tbody>
					<%
					int iRowCount = 0;
					int iDisplayLimit = 10;

					if (listUsers != null && !listUsers.isEmpty()) {
						int iRowIndex = (iPage * iPageSize) - iPageSize + 1;
						for (User objU : listUsers) {
							iRowCount++;
					%>
					<tr>
						<td><input type="checkbox" class="user-checkbox"
							value="<%=objU.getUserKey()%>"></td>
						<td><%=iRowIndex%></td>
						<td title="<%=objU.getUserFirstName()%>"><%=objU.getUserFirstName()%></td>
						<td><%=objU.getUserMiddleName() != null && !objU.getUserMiddleName().trim().isEmpty() ? objU.getUserMiddleName(): "-"%></td>
						<td title="<%=objU.getUserLastName()%>"><%=objU.getUserLastName()%></td>
						<td title="<%=objU.getUserEmail()%>"><%=objU.getUserEmail()%></td>
						<td title="<%=objU.getUserPhoneNumber()%>"><%=objU.getUserPhoneNumber()%></td>
						<td><%=objU.getUserGender()%></td>
						<td><%=objU.getUserDob()%></td>
						<td title="<%=objU.getUserAddress()%>"><%=objU.getUserAddress() != null && !objU.getUserAddress().trim().isEmpty() ? objU.getUserAddress(): "-"%></td>
						<td>
							<button type="button" class="btn p-0" data-toggle="modal"
								onclick="showUserDetails('<%=objU.getUserEmail()%>')"
								data-target="#editUserModal">
								<img src="../images/pen.svg">
							</button>
						</td>
						<td>
							<button type="button"
								onclick="deleteUser(<%=objU.getUserKey()%>)" class="btn p-0">
								<img src="../images/trash.svg">
							</button>
						</td>
						<td>
							<button type="button"
								onclick="downloadUserPDF('<%=objU.getUserEmail()%>')"
								class="btn p-0">
								<img src="../images/download.svg">
							</button>

						</td>
					</tr>
					<%
					iRowIndex++;
					}
					// Filler rows for UI consistency
					for (int iJ = iRowCount; iJ < iDisplayLimit; iJ++) {
					%>
					<tr>
						<td>&nbsp;</td>
						<td></td>
						<td></td>
						<td></td>
						<td></td>
						<td></td>
						<td></td>
						<td></td>
						<td></td>
						<td></td>
						<td></td>
						<td></td>
						<td></td>
					</tr>
					<%
					}
					} else {
					%>
					<tr class="no-data-row">
						<td colspan="13"
							style="text-align: center; vertical-align: middle; height: 325px; background-color: #f2f2f2 !important;">
							<strong style="font-size: 1.5rem; color: #555;">No users
								found</strong>
						</td>
					</tr>
					<%
                        }
                    %>
				</tbody>
			</table>
		</div>

		<div id="pagination-block"
			style="<%= (iCountUsers == 0) ? "visibility:hidden;" : "" %>"
			class="d-flex justify-content-between align-items-center mt-3">
			<div class="page-info">
				Total Users: <span><%= iCountUsers %></span>
			</div>

			<div class="d-flex justify-content-center flex-grow-1"
				style="margin-left: 10%;">
				<nav>
					<%
                        int iStartPage = Math.max(1, iPage - 1);
                        int iEndPage = Math.min(iTotalPages, iPage + 1);
                    %>
					<ul class="pagination mb-0">
						<li class="page-item <%= (iPage == 1) ? "disabled" : "" %>">
							<a class="page-link" href="#"
							onclick="handlePagination(<%= iPage - 1 %>); return false;">&laquo;</a>
						</li>
						<% if (iStartPage > 1) { %>
						<li class="page-item"><a class="page-link" href="#"
							onclick="handlePagination(1); return false;">1</a></li>
						<% if (iStartPage > 2) { %>
						<li class="page-item disabled"><span class="page-link">...</span></li>
						<% } %>
						<% } %>
						<% for (int iK = iStartPage; iK <= iEndPage; iK++) { %>
						<li class="page-item <%= (iK == iPage) ? "active" : "" %>"><a
							class="page-link" href="#"
							onclick="handlePagination(<%= iK %>); return false;"><%= iK %></a>
						</li>
						<% } %>
						<% if (iEndPage < iTotalPages) { %>
						<% if (iEndPage < iTotalPages - 1) { %>
						<li class="page-item disabled"><span class="page-link">...</span></li>
						<% } %>
						<li class="page-item"><a class="page-link" href="#"
							onclick="handlePagination(<%= iTotalPages %>); return false;"><%= iTotalPages %></a></li>
						<% } %>
						<li
							class="page-item <%= (iPage == iTotalPages) ? "disabled" : "" %>">
							<a class="page-link" href="#"
							onclick="handlePagination(<%= iPage + 1 %>); return false;">&raquo;</a>
						</li>
					</ul>
				</nav>
			</div>

			<div class="d-flex align-items-center">
				<span class="mr-1">Show</span> <select onchange="pageSizeChange()"
					id="pageSizeDropDown" class="form-control form-control-sm mr-3"
					style="width: 60px;">
					<option value="10" <%= iPageSize == 10 ? "selected" : "" %>>10</option>
					<option value="20" <%= iPageSize == 20 ? "selected" : "" %>>20</option>
					<option value="50" <%= iPageSize == 50 ? "selected" : "" %>>50</option>
				</select> <span class="mr-1">Go to</span>
				<div style="position: relative; display: inline-block;">
					<input id="goToInput" type="text"
						class="form-control form-control-sm mr-2" style="width: 60px;"
						autocomplete="off"> <span id="goToError"
						class="goto-error-tip">Invalid Page</span>
				</div>
				<button id="goToBtn" onclick="goToPage()"
					class="btn btn-sm btn-primary">Go</button>

			</div>

		</div>
	</div>

	<div id="modalContainer">
        <div class="modal fade" id="editUserModal" tabindex="-1" data-backdrop="static" data-keyboard="false" aria-labelledby="editUserModalLabel" aria-hidden="true">
            <div class="modal-dialog modal-dialog-centered modal-lg">
                <div class="modal-content">
                    <div class="modal-header pt-1 pb-1 justify-content-center">
                        <h4 class="modal-title w-100 text-center" id="editUserModalLabel">Edit User</h4>
                        <button type="button" class="close custom-close" data-dismiss="modal">&times;</button>
                    </div>
                    <div class="modal-body">
                        <form id="editUserForm">
                            <input type="hidden" id="edit-user-key">
                            <div class="form-row mb-3">
                                <div class="form-group col-sm-4">
                                    <label for="edit-user-first-name">First Name <span class="text text-danger">*</span></label>
                                    <input type="text" class="form-control" id="edit-user-first-name" required />
                                    <span class="text text-danger error-msg" id="first-name-err"></span>
                                </div>
                                <div class="form-group col-sm-4">
                                    <label for="edit-user-middle-name">Middle Name</label>
                                    <input type="text" class="form-control" id="edit-user-middle-name" />
                                    <span class="text text-danger error-msg" id="middle-name-err"></span>
                                </div>
                                <div class="form-group col-sm-4">
                                    <label for="edit-user-last-name">Last Name <span class="text text-danger">*</span></label>
                                    <input type="text" class="form-control" id="edit-user-last-name" required />
                                    <span class="text text-danger error-msg" id="last-name-err"></span>
                                </div>
                            </div>
                            <div class="form-row mb-3">
                                <div class="form-group col-sm-4">
                                    <label for="edit-user-email">Email <span class="text text-danger">*</span></label>
                                    <input type="email" class="form-control" id="edit-user-email" required />
                                    <span class="text text-danger error-msg" id="email-err"></span>
                                </div>
                                <div class="form-group col-sm-4">
                                    <label for="edit-user-contact">Contact <span class="text text-danger">*</span></label>
                                    <input type="tel" class="form-control" id="edit-user-contact" required />
                                    <span class="text text-danger error-msg" id="contact-err"></span>
                                </div>
                                <div class="form-group col-sm-4">
                                    <label for="edit-user-gender">Gender <span class="text text-danger">*</span></label>
                                    <select class="form-control" id="edit-user-gender">
                                        <option value="">Select Gender</option>
                                        <option value="Male">Male</option>
                                        <option value="Female">Female</option>
                                        <option value="Non-binary">Non-binary</option>
                                        <option value="Other">Other</option>
                                        <option value="PNTS">Prefer not to say</option>
                                    </select>
                                    <span class="text text-danger error-msg" id="gender-err"></span>
                                </div>
                            </div>
							<div class="form-row mb-3">
								<div class="form-group col-sm-8">
									<label for="edit-user-address">Address</label>
									<textarea class="form-control" id="edit-user-address" rows="1"
										style="resize: none"></textarea>
								</div>
								<div class="form-group col-sm-4">
									<label for="edit-user-dob">Date of Birth<span
										class="text text-danger">*</span></label> <input type="date"
										class="form-control max-today" id="edit-user-dob" /> <span
										class="text text-danger error-msg" id="dob-err"></span>
								</div>
								
							</div>
							<div class="d-flex justify-content-end">
                                <button type="button" id="reset-btn" onclick="clearUserDetails()" class="btn btn-dark mr-3">Clear</button>
                                <button type="button" id="user-submit-btn" class="btn btn-primary" onclick="updateUserDetails()">Submit</button>
                            </div>
                        </form>
                    </div>
                </div>
            </div>
        </div>
    </div>
</body>
</html>