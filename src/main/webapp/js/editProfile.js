/******
File Header : editProfile.js
Description : Handles admin profile retrieval, form validation, and profile update operations using AJAX.
Author      : Afreedh Syed
Created On  : May 2026
Maintenance History : Added client-side validation and edit profile management functionality.
Copyright   : iTech Workshop Private Limited 2001-2026
All rights reserved.
*******/
$(document).ready(function() {

	$("#editProfileForm input, #editProfileForm textarea")
	.on("keyup", function() {
		$(this).closest(".form-group").find(".error-msg").hide();
	});

	$("#editProfileForm select")
	.on("change", function() {
		$(this).closest(".form-group").find(".error-msg").hide();
	});

});


function getAdmin(adminId) {
	$.ajax({
		url		: "../admin",
		type	: "POST",
		data	: {
			AdminId	: adminId,
			action	: "getAdmin",
		},
		success: function(response) {
			showAdminDetailsOnEditForm(response);
		},
		error: function() {
			$("#adminNotFound").show();
		},
	});
}

function clearEditProfile(e) {
	e.preventDefault();
	var adminId = $("#edit-admin-id").val();
	$("#editProfileForm")[0].reset();
	$("#edit-admin-id").val(adminId);
	$("#editProfileForm .error-msg").hide();
}

function showAdminDetailsOnEditForm(response) {
	$(".error-msg").hide();
	$("#edit-admin-id").val(response.s_AdminId);
	$("#edit-admin-first-name").val(response.s_AdminFirstName);
	$("#edit-admin-middle-name").val(response.s_AdminMiddleName);
	$("#edit-admin-last-name").val(response.s_AdminLastName);
	$("#edit-admin-email").val(response.s_AdminEmail);
	$("#edit-admin-contact").val(response.l_AdminContact);
	$("#edit-admin-gender").val(response.s_AdminGender);
	$("#edit-admin-address").val(response.s_AdminAddress);
	$("#edit-admin-dob").val(
		response.dt_AdminDob ? response.dt_AdminDob.split("T")[0] : ""
	);
	$("#edit-admin-fp-question").val(response.s_AdminForgotPasswordQuestion);
	$("#edit-admin-fp-answer").val(response.s_AdminForgotPasswordAnswer);
}

function updateAdmin(e) {
	e.preventDefault();
	var adminId 	= $("#edit-admin-id").val().trim();
	var firstName 	= $("#edit-admin-first-name").val().trim();
	var middleName 	= $("#edit-admin-middle-name").val().trim();
	var lastName 	= $("#edit-admin-last-name").val().trim();
	var email 		= $("#edit-admin-email").val().trim();
	var contact 	= $("#edit-admin-contact").val().trim();
	var address 	= $("#edit-admin-address").val().trim();
	var gender 		= $("#edit-admin-gender").val();
	var dob 		= $("#edit-admin-dob").val();
	var fpQuestion 	= $("#edit-admin-fp-question").val();
	var fpAnswer 	= $("#edit-admin-fp-answer").val();
	var valid 		= true;
	const objNamePattern = /^[A-Za-z]+([ '-][A-Za-z]+)*$/;
	$(".error-msg").hide();
	
	if (firstName === "") {
		$("#edit-admin-first-name-err").text("First name can not be empty").show();
		valid = false;
	}
	else if (!objNamePattern.test(firstName)) {
		$("#edit-admin-first-name-err").text("Only alphabets are allowed").show();
		valid = false;
	}

	if (middleName !== "" && !objNamePattern.test(middleName)) {
		$("#edit-admin-middle-name-err").text("Only alphabets are allowed").show();
		valid = false;
	}

	if (lastName === "") {
		$("#edit-admin-last-name-err").text("Last name can not be empty").show();
		valid = false;
	}
	else if (!objNamePattern.test(lastName)) {
		$("#edit-admin-last-name-err").text("Only alphabets are allowed").show();
		valid = false;
	}
	var emailPattern = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;

	if (email === "") {
		$("#edit-admin-email-err").text("Email can not be empty");
		$("#edit-admin-email-err").show();
		valid = false;
	} else if (!emailPattern.test(email)) {
		$("#edit-admin-email-err").text("Invalid email format").show();
		valid = false;
	}

	var contactPattern = /^[6-9]\d{9}$/;

	if (contact === "") {
		$("#edit-admin-contact-err").text("Contact cannot be empty").show();
		valid = false;
	} else if (!contactPattern.test(contact)) {
		$("#edit-admin-contact-err")
			.text("Mobile number must be 10 digits and start with 6, 7, 8, or 9")
			.show();
		valid = false;
	}

	if (gender === "") {
		$("#edit-admin-gender-err").text("Choose gender").show();
		valid = false;
	}

	var today = new Date().toISOString().split("T")[0];
	console.log($("#edit-admin-dob").val());
	console.log(today);
	if (dob === "") {
		$("#edit-admin-dob-err").text("Choose DOB").show();
		valid = false;
	} else if (dob > today) {
		$("#edit-admin-dob-err").text("DOB cannot be in the future").show();
		valid = false;
	}

	if (fpQuestion === "") {
		$("#edit-admin-question-err").text("Choose Question").show();
		valid = false;
	}

	if (fpAnswer === "") {
		$("#edit-admin-answer-err").text("Answer can not be empty").show();
		valid = false;
	}

	if (valid) {
		$(".error-msg").hide();
		Swal.fire({
			title	: "Are you sure?",
			text	: "Do you want to save the changes?",
			icon	: "question",
			showCancelButton	: true,
			confirmButtonText	: "Yes, save changes",
			cancelButtonText	: "Cancel",
			confirmButtonColor	: "#28a745",
			cancelButtonColor	: "#d33",
		}).then((result) => {
			if (result.isConfirmed) {
				$.ajax({
					url	: "../admin",
					type	: "POST",
					data: {
						AdminId		: adminId,
						FirstName	: firstName,
						MiddleName	: middleName,
						LastName	: lastName,
						Email		: email,
						Contact		: contact,
						Address		: address,
						Gender		: gender,
						DOB			: dob,
						ForgotPasswordQuestion	: fpQuestion,
						ForgotPasswordAnswer	: fpAnswer,
						action		: "updateAdmin",
					},
					success: function() {
						Swal.fire({
							title	: "Success",
							text	: "Profile updated successfully",
							icon	: "success",
							confirmButtonColor	: "#28a745",
							confirmButtonText	: "OK",
						}).then(() => {
							$("#editProfileModal").modal("hide");
							$("#welcome-heading").text("Hi, " + firstName);
						});
					},
					error: function() {
						Swal.fire({
							title	: "Update Failed",
							text	: "Unable to update profile. Please try again.",
							icon	: "error",
							confirmButtonColor	: "#d33",
						});
					},
				});
			}
		});
	}
}
