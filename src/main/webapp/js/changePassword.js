/******
File Header : changePassword.js
Description : Handles password validation and AJAX submission for admin.
Author      : Afreedh Syed
Created On  : April 15, 2026
Maintenance History : Initial refactor for coding standards compliance.
Copyright   : iTech Workshop Private Limited 2001-2026
All rights reserved.
***********************/

$(document).ready(function() 
{
	var sAdminId = "";
	
	$(document).on("click", ".change-password", function() {
		sAdminId = $(this).data("id");
		console.log(sAdminId);
	});
	
	$(document).on("click", "#change-pwd-btn", function(pEvent) {
		pEvent.preventDefault();
		console.log(sAdminId);
		passwordValidation(sAdminId);
	});
	$("#changePasswordForm input").on("keyup change", function() {
		$(this).closest(".form-group").find(".error-msg").hide();
	});
	$("#curr-pwd").on("keyup change", function() {
		$("#curr-pwd-err").hide();
	});

	$("#new-pwd").on("keyup change", function() {
		$("#new-pwd-err").hide();
	});

	$("#confirm-pwd").on("keyup change", function() {
		$("#confirm-pwd-err").hide();
	});
	
});


/**
 * Resets the change password form and hides all error messages.
 */
function clearChangePasswordForm() 
{
    $("#changePasswordForm")[0].reset();
    $("#changePasswordForm .error-msg").hide();
    $("#curr-pwd, #new-pwd, #confirm-pwd").attr("type", "password");
    $("#changePasswordForm .toggle-pwd img").attr("src", "../images/eye.svg");
}

/**
 * Toggles the password field between text and password type.
 */
function togglePassword2(pFieldId, pBtnElement) 
{
    var objPasswordInput 	= document.getElementById(pFieldId);
    var objIconImg 			= pBtnElement.querySelector("img");

	if (objPasswordInput.value.trim() === "") 
	{
        objPasswordInput.value = "";
    }
    if (objPasswordInput.type === "password") 
	{
        objPasswordInput.type 	= "text";
        objIconImg.src 			= "../images/eye-slash.svg";

    } 
	else 
	{
        objPasswordInput.type 	= "password";
        objIconImg.src 			= "../images/eye.svg";
    }
}


/**
 * Performs validation logic and submits the password change request.
 */
function passwordValidation(pAdminId) {
	var sCurrPwd 			= String($("#curr-pwd").val());
	var sNewPwd 			= String($("#new-pwd").val());
	var sConfirmPwd 		= String($("#confirm-pwd").val());
	var bValid 				= true;
	var objPasswordPattern 	= /^(?=.*[a-z])(?=.*[A-Z])(?=.*\d)(?=.*[@$!%*?&]).{8,15}$/;

	$(".error-msg").hide();

	if (!sCurrPwd) 
	{
		$("#curr-pwd-err").text("Current password cannot be empty").show();
		bValid = false;
	}

	if (!sNewPwd) 
	{
		$("#new-pwd-err").text("New password cannot be empty").show();
		bValid = false;
	}
	else 
	{
		if (!objPasswordPattern.test(sNewPwd)) 
		{
			$("#new-pwd-err").text("Password must contain upper, lower, number, special char (8-15)").show();
			bValid = false;
		}
		else if (sCurrPwd && sNewPwd === sCurrPwd) 
		{
			$("#new-pwd-err").text("New password cannot be same as current password").show();
			bValid = false;
		}
	}

	if (!sConfirmPwd) 
	{
		$("#confirm-pwd-err").text("Confirm password cannot be empty").show();
		bValid = false;
	}
	else if (sNewPwd && sConfirmPwd !== sNewPwd) 
	{
		$("#confirm-pwd-err").text("Passwords do not match").show();
		bValid = false;
	}

	if (bValid) {
		Swal.fire({
			title	: "Are you sure?",
			text	: "Do you want to change the password?",
			icon	: "question",
			showCancelButton	: true,
			confirmButtonText	: "Yes, save changes",
			cancelButtonText	: "Cancel",
			confirmButtonColor	: "#28a745",
			cancelButtonColor	: "#d33"
		}).then((objResult) => {
			if (objResult.isConfirmed) {
				$.ajax({
					url		: "../admin",
					type	: "POST",
					data: {
						AdminId			: pAdminId,
						CurrentPassword	: sCurrPwd,
						NewPassword		: sNewPwd,
						action			:"changePassword"
					},

					success: function(pResponse) {
						Swal.fire({
							title	: "Success",
							text	: "Password updated successfully",
							icon	: "success",
							confirmButtonColor	: "#1d983a",
							confirmButtonText	: "OK"
						}).then(() => {
							$("#changePasswordForm")[0].reset();
							$(".error-msg").hide();
							$("#changePasswordModal").modal("hide");
							window.location.href = "../performLogin.html";
						});
					},

					error: function() {
						$("#curr-pwd-err").text("Wrong Current Password").show();
					}
				});
			}
		});
	}
}