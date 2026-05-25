/******
File Header : userRegistration.js
Description : Handles user registration form resetting and AJAX submission with validation.
Author      : Afreedh Syed
Created On  : April 20, 2026
Maintenance History : Initial refactor for coding standards compliance.
Copyright   : iTech Workshop Private Limited 2001-2026
All rights reserved.
***********************/

$(document).ready(function () {

	$("input, textarea").on("keyup", function () {
		$(this).closest(".form-group").find(".error-msg").hide();
	});

	$("select").on("change", function () {
		$(this).closest(".form-group").find(".error-msg").hide();
	});

});
/**
 * Resets the user registration form and clears error messages.
 */
function resetRegisterForm() {
  $("#userRegistrationForm")[0].reset();
  $(".error-msg").text("").hide();

}

/**
 * Validates user input and performs AJAX submission for user registration.
 */
function registerUser(pEvent, pAdminId) {
  pEvent.preventDefault();

  var sAdminId 		= pAdminId;
  var sFirstName 	= $("#register-user-first-name").val().trim();
  var sMiddleName 	= $("#register-user-middle-name").val().trim();
  var sLastName 	= $("#register-user-last-name").val().trim();
  var sEmail	 	= $("#register-user-email").val().trim();
  var sContact 		= $("#register-user-contact").val().trim();
  var sAddress 		= $("#register-user-address").val().trim();
  var sGender 		= $("#register-user-gender").val();
  var sDob 			= $("#register-user-dob").val();
  var bValid 		= true;

  var objEmailPattern	 	= /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
  var objContactPattern 	= /^[6-9]\d{9}$/;
  var objNamePattern 		= /^[A-Za-z]+([ '-][A-Za-z]+)*$/;
  var sToday = new Date().toISOString().split("T")[0];

  $(".error-msg").text("").hide();
	if (sFirstName === "") {
		$("#add-first-name-err").text("First name cannot be empty").show();
		bValid = false;
	}
	else if (!objNamePattern.test(sFirstName)) {
		$("#add-first-name-err").text("Only alphabets are allowed").show();
		bValid = false;
	}

	if (sMiddleName !== "" && !objNamePattern.test(sMiddleName)) {
		$("#add-middle-name-err").text("Only alphabets are allowed").show();
		bValid = false;
	}

	if (sLastName === "") {
		$("#add-last-name-err").text("Last name cannot be empty").show();
		bValid = false;
	}
	else if (!objNamePattern.test(sLastName)) {
		$("#add-last-name-err").text("Only alphabets are allowed").show();
		bValid = false;
	}

  if (sEmail === "") {
    $("#add-email-err").text("Email cannot be empty").show();
    bValid = false;
  } else if (!objEmailPattern.test(sEmail)) {
    $("#add-email-err").text("Invalid email format").show();
    bValid = false;
  }

  if (sContact === "") {
    $("#add-contact-err").text("Contact cannot be empty").show();
    bValid = false;
  } else if (!objContactPattern.test(sContact)) {
    $("#add-contact-err").text("Mobile number must be 10 digits and start with 6, 7, 8, or 9").show();
    bValid = false;
  }

  if (!sGender) {
    $("#add-gender-err").text("Please choose gender").show();
    bValid = false;
  }

  if (sDob === "") {
    $("#add-dob-err").text("Choose DOB").show();
    bValid = false;
  } else if (sDob > sToday) {
    $("#add-dob-err").text("DOB cannot be in the future").show();
    bValid = false;
  }

  if (bValid) {
    $.ajax({
      url	: "../user",
      type	: "POST",
      data: {
        UserFirstName	: sFirstName,
        UserMiddleName	: sMiddleName,
        UserLastName	: sLastName,
        UserEmail		: sEmail,
        UserPhoneNumber	: sContact,
        UserAddress		: sAddress,
        UserGender		: sGender,
        UserDOB			: sDob,
        AdminId			: sAdminId,
        action			: "addUser",
      },
      success: function () {
        Swal.fire({
          title	: "Success",
          text	: "User created successfully",
          icon	: "success",
          confirmButtonColor	: "#1d983a",
        });

        $("#addUserModal").modal("hide");
        $("#userRegistrationForm")[0].reset();
        $(".error-msg").text("").hide();
       	refreshCurrentState();
      },
      error: function (pXhr) {
        let sResponse = pXhr.responseText;

        if (sResponse === "ADMIN_EMAIL_CONFLICT") {
          Swal.fire({
            title	: "Email Conflict",
            text	: "This email is already used by an Admin",
            icon	: "warning",
            confirmButtonColor	: "#f39c12",
          });
        } else {
          Swal.fire({
            title	: "Registration Failed",
            text	: "Unable to register user",
            icon	: "error",
            confirmButtonColor	: "#d33",
          });
        }
      },
    });
  }
}
