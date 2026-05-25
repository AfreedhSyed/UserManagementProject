/******
File Header : register.js
Description : Handles admin registration validation, UI error clearing, and AJAX submission.
Author      : Afreedh Syed
Created On  : March 25, 2026
Maintenance History : Initial refactor for coding standards compliance.
Copyright   : iTech Workshop Private Limited 2001-2026
All rights reserved.
***********************/

/**
 * Resets the registration form and hides all associated error messages.
 */
 


function clearRegisterForm() {

    $("#registrationForm")[0].reset();
    $("#registrationForm .error-msg").hide();
    $("#register-admin-password, #register-admin-confirm-password").attr("type", "password");
    $("#registerModal .toggle-pwd img").attr("src", "images/eye.svg");
}

/**
 * Validates the registration form data and sends it to the server via AJAX.
 */
function registerAdmin(pEvent) {
  pEvent.preventDefault();
 $("input, textarea")
    .off("keyup")
    .on("keyup", function () {
        $(this).closest(".form-group").find(".error-msg").hide();
    });

$("select")
    .off("change")
    .on("change", function () {
        $(this).closest(".form-group").find(".error-msg").hide();
    });

  var sAdminId 			= $("#register-admin-id").val().trim();
  var sPassword 		= $("#register-admin-password").val();
  var sConfirmPassword 	= $("#register-admin-confirm-password").val();
  var sFirstName 		= $("#register-admin-first-name").val().trim();
  var sMiddleName 		= $("#register-admin-middle-name").val().trim();
  var sLastName 		= $("#register-admin-last-name").val().trim();
  var sEmail 			= $("#register-admin-email").val().trim();
  var sContact 			= $("#register-admin-contact").val().trim();
  var sAddress 			= $("#register-admin-address").val().trim();
  var sGender 			= $("#register-admin-gender").val();
  var sDob 				= $("#register-admin-dob").val();
  var sFpQuestion 		= $("#register-admin-fp-question").val().trim();
  var sFpAnswer 		= $("#register-admin-fp-answer").val().trim();
  var bValid 			= true;
  const objNamePattern = /^[A-Za-z]+([ '-][A-Za-z]+)*$/;

  $(".error-msg").hide();

  var objAdminIdPattern =
    /^(?=.*[a-z])(?=.*[A-Z])(?=.*\d)(?=.*[@$!%*?&])[A-Za-z\d@$!%*?&]{10,15}$/;
  var objPasswordPattern =
    /^(?=.*[a-z])(?=.*[A-Z])(?=.*\d)(?=.*[@$!%*?&]).{8,15}$/;
  var objEmailPattern = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
  var objContactPattern = /^[6-9]\d{9}$/;

  if (!sAdminId) {
    $("#id-err").text("Admin ID cannot be empty").show();
    bValid = false;
  } else if (/\s/.test(sAdminId)) { 
    $("#id-err").text("Admin ID cannot contain spaces").show();
    bValid = false;
  } else if (!objAdminIdPattern.test(sAdminId)) {
    $("#id-err")
      .text("AdminID must contain upper, lower, number, special char (10-15)")
      .show();
    bValid = false;
  }

  if (!sPassword) {
    $("#password-err").text("Password can not be empty").show();
    bValid = false;
  } else if (!objPasswordPattern.test(sPassword)) {
    $("#password-err")
      .text("Password must contain upper, lower, number, special char (8-15)")
      .show();
    bValid = false;
  }

  if (!sConfirmPassword) {
    $("#confirm-password-err").text("Password can not be empty").show();
    bValid = false;
  } else if (sPassword !== sConfirmPassword) {
    $("#confirm-password-err").text("Password does not match").show();
    bValid = false;
  }

 if (!sFirstName) {
    $("#first-name-err").text("First name can not be empty").show();
    bValid = false;
}
else if (!objNamePattern.test(sFirstName)) {
    $("#first-name-err").text("Only alphabets are allowed").show();
    bValid = false;
}

if (sMiddleName && !objNamePattern.test(sMiddleName)) {
    $("#middle-name-err").text("Only alphabets are allowed").show();
    bValid = false;
}

if (!sLastName) {
    $("#last-name-err").text("Last name can not be empty").show();
    bValid = false;
}
else if (!objNamePattern.test(sLastName)) {
    $("#last-name-err").text("Only alphabets are allowed").show();
    bValid = false;
}

  if (!sEmail) {
    $("#email-err").text("Email can not be empty").show();
    bValid = false;
  } else if (!objEmailPattern.test(sEmail)) {
    $("#email-err").text("Invalid email format").show();
    bValid = false;
  }

  if (!sContact) {
    $("#contact-err").text("Contact cannot be empty").show();
    bValid = false;
  } else if (!objContactPattern.test(sContact)) {
    $("#contact-err")
      .text("Mobile number must be 10 digits and start with 6, 7, 8, or 9")
      .show();
    bValid = false;
  }

  if (!sGender) {
    $("#gender-err").text("Choose gender").show();
    bValid = false;
  }

  var objToday = new Date();
  if (!sDob) {
    $("#dob-err").text("Choose DOB").show();
    bValid = false;
  } else if (new Date(sDob) > objToday) {
    $("#dob-err").text("DOB cannot be in the future").show();
    bValid = false;
  }

  if (!sFpQuestion) {
    $("#question-err").text("Choose Question").show();
    bValid = false;
  }

  if (!sFpAnswer) {
    $("#answer-err").text("Answer can not be empty").show();
    bValid = false;
  }

  if (bValid) {
    $.ajax({
      url	: "admin",
      type	: "POST",
      data	: {
        AdminId		: sAdminId,
        FirstName	: sFirstName,
        MiddleName	: sMiddleName,
        LastName	: sLastName,
        Email		: sEmail,
        Password	: sPassword,
        Contact		: sContact,
        Address		: sAddress,
        Gender		: sGender,
        DOB			: sDob,
        ForgotPasswordQuestion	: sFpQuestion,
        ForgotPasswordAnswer	: sFpAnswer,
        action		: "register",
      },
      success: function () {
        Swal.fire({
          title	: "Success",
          text	: "Admin created successfully",
          icon	: "success",
          confirmButtonColor	: "#1d983a",
        }).then(() => {
          window.location.href = "performLogin.html";
        });
      },
      error: function (pXhr) {
        let sResponse = (pXhr.responseText || "").trim();

        if (sResponse === "USER_EMAIL_CONFLICT") {
          Swal.fire({
            title	: "Email Conflict",
            text	: "This email is already used by a User",
            icon	: "warning",
            confirmButtonColor	: "#f39c12",
          });
        } else if (sResponse === "Admin Email already exists") {
          Swal.fire({
            title	: "Duplicate Email",
            text	: "Admin email already exists",
            icon	: "error",
            confirmButtonColor	: "#d33",
          });
        } else if (sResponse === "Admin Id already exists") {
          Swal.fire({
            title	: "Duplicate ID",
            text	: "Admin ID already exists",
            icon	: "error",
            confirmButtonColor	: "#d33",
          });
        } else {
          Swal.fire({
            title	: "Error",
            text	: "Something went wrong",
            icon	: "error",
            confirmButtonColor	: "#d33",
          });
        }
      },
    });
  }
}
