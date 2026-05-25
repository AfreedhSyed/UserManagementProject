/******
File Header : resetPassword.js
Description : Logic for password recovery via security question and final reset.
Author      : Afreedh Syed
Created On  : April 27, 2026
Maintenance History : Initial refactor for coding standards compliance.
Copyright   : iTech Workshop Private Limited 2001-2026
All rights reserved.
***********************/

var sAdminEmail = "";

const objPwdPattern = /^(?=.*[a-z])(?=.*[A-Z])(?=.*\d)(?=.*[@$!%*?&]).{8,15}$/;

$(document).ready(function () {
    $(".modal").find("input").val("");
    $("#fg-pd-admin-email").prop("readonly", false);
    $("#security-question-section").hide();

    $("#forgotPasswordQuestionModal input, #resetPasswordModal input")
        .on("keyup change", function () {
            $(this)
                .closest(".modal-body")
                .find(".error-msg")
                .hide();
        });

    $("#forgotPasswordQuestionModal").on("hidden.bs.modal", function () {
        $(this).find("input").val("");
        $("#fg-pd-admin-email").prop("readonly", false);
        $("#security-question-section").hide();
        $(".error-msg").hide();

        $("#reset-pwd-btn")
            .text("Submit")
            .off("click")
            .on("click", resetPassword);
    });

});

/**
 * Validates the email and retrieves the security question from the server.
 */
function resetPassword() {
  var sEmail 	= $("#fg-pd-admin-email").val().trim();
  var bValid 	= true;
  var objEmailPattern 	= /^[^\s@]+@[^\s@]+\.[^\s@]+$/;

  $(".error-msg").hide();

  if (sEmail === "") {
    $("#reset-pwd-email-err").text("Email can not be empty").show();
    bValid = false;
  } else if (!objEmailPattern.test(sEmail)) {
    $("#reset-pwd-email-err").text("Invalid email format").show();
    bValid = false;
  }

  if (bValid) {
    $.ajax({
      url	: "admin",
      type	: "POST",
      data	: { 
				action	: "checkEmail", 
				Email: sEmail 
			   },
      success: function (pResponse) {
        if (pResponse && pResponse.question) {
          $("#fg-pd-question").val(pResponse.question);
          $("#fg-pd-admin-email").prop("readonly", true);
          $("#security-question-section").slideDown();
          $("#reset-pwd-email-err").hide();

          $("#reset-pwd-btn")
            .text("Verify Answer")
            .off("click")
            .on("click", verifyAnswer);
        } else {
          $("#reset-pwd-email-err").text("Account details not found.").show();
        }
      },
      error: function () {
        $("#reset-pwd-email-err").text("Email not found in our records").show();
        $("#security-question-section").hide();
      },
    });
  }
}

/**
 * Verifies the security question answer via AJAX.
 */
function verifyAnswer() {
  var bValid 	= true;
  var sEmail 	= $("#fg-pd-admin-email").val().trim();
  var sAnswer 	= $("#fg-pd-answer").val().trim();

  if (sAnswer == "") {
    $("#reset-pwd-answer-err").text("Field can not be empty").show();
    bValid = false;
  }

  if (bValid) {
    $.ajax({
      url	: "admin",
      type	: "POST",
      data	: {
        action	: "verifyAnswer",
        Email	: sEmail,
        Answer	: sAnswer,
      },
      success: function () {
        sAdminEmail = sEmail;
        $("#forgotPasswordQuestionModal").modal("hide");
        $(".error-msg").hide();
        $("#resetPasswordModal").modal("show");
      },
      error: function () {
        $("#reset-pwd-answer-err")
          .text("Incorrect answer. Please try again.")
          .show();
      },
    });
  }
}

/**
 * Finalizes the password reset process after validation and user confirmation.
 */
function performFinalPasswordReset() 
{
	var sNewPwd 		= $("#reset-new-pwd").val().trim();
	var sConfirmPwd 	= $("#reset-confirm-pwd").val().trim();
	var bValid 			= true;

	$(".error-msg").hide();

	/* New Password Empty Validation */
	if (!sNewPwd) 
	{
		$("#reset-new-pwd-err")
			.text("New password cannot be empty")
			.show();
		bValid = false;
	}
	else if (!objPwdPattern.test(sNewPwd)) 
	{
		$("#reset-new-pwd-err")
			.text("Password must contain upper, lower, number, special char (8-15)")
			.show();
		bValid = false;
	}

	/* Confirm Password Empty Validation */
	if (!sConfirmPwd) 
	{
		$("#reset-confirm-pwd-err")
			.text("Confirm password cannot be empty")
			.show();
		bValid = false;
	}
	else if (sNewPwd && sConfirmPwd !== sNewPwd) 
	{
		$("#reset-confirm-pwd-err")
			.text("Passwords do not match")
			.show();
		bValid = false;
	}

	if (bValid) 
	{
		Swal.fire({
			title					: "Are you sure?",
			text					: "Do you want to reset your password?",
			icon					: "warning",
			showCancelButton		: true,
			confirmButtonColor		: "#28a745",
			confirmButtonText		: "Yes, Reset it!",
		}).then((objResult) => {

			if (objResult.isConfirmed) 
			{
				$.ajax({
					url		: "admin",
					type	: "POST",
					data	: {
						action			: "resetPasswordFinal",
						Email			: sAdminEmail,
						NewPassword		: sNewPwd,
					},

					success: function () 
					{
						Swal.fire(
							"Success",
							"Password reset successfully!",
							"success"
						).then(() => {
							$("#resetPasswordModal").modal("hide");
							window.location.reload();
						});
					},

					error: function () 
					{
						Swal.fire(
							"Error",
							"Something went wrong.",
							"error"
						);
					}
				});
			}
		});
	}
}

/**
 * Toggles the password field visibility.
 */
function togglePassword3(pFieldId, pBtnElement) {
	var objPasswordInput 	= document.getElementById(pFieldId);
	var objIconImg 			= pBtnElement.querySelector("img");

	if (objPasswordInput.value.trim() === "") {
        objPasswordInput.value = "";
    }
	if (objPasswordInput.type === "password") {
		objPasswordInput.type = "text";
		objIconImg.src = "images/eye-slash.svg";
	} else {
		objPasswordInput.type = "password";
		objPasswordInput.removeAttribute("data-password-visible");
		objIconImg.src = "images/eye.svg";
	}
}

/**
 * Resets inputs and errors for the security question modal.
 */
function clearQuestionModalInputs() 
{
    $("#fg-pd-answer").val("");
    if (!$("#fg-pd-admin-email").prop("readonly")) 
    {
        $("#fg-pd-admin-email").val("");
    }
    $("#forgotPasswordQuestionModal .error-msg").hide();
}


/**
 * Resets inputs and errors for the password reset modal.
 */
function clearPasswordModalInputs() 
{
    $("#reset-new-pwd, #reset-confirm-pwd").val("");
    $("#reset-new-pwd, #reset-confirm-pwd")
        .attr("type", "password");
    $("#resetPasswordModal .toggle-pwd img")
        .attr("src", "images/eye.svg");
    $("#resetPasswordModal .error-msg").hide();
}
