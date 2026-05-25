/******
File Header : userActions.js
Description : Handles user checkbox logic, retrieval, modification, and deletion.
Author      : Afreedh Syed
Created On  : April 05, 2026
Maintenance History : Initial refactor for coding standards compliance.
Copyright   : iTech Workshop Private Limited 2001-2026
All rights reserved.
***********************/
$(document).ready(function() 
{
    $(document).on("change", ".select-all", function() 
    {
        var bIsChecked = $(this).is(":checked");
        $(".user-checkbox[value]").prop("checked", bIsChecked);
    });

	$(document).on("change", ".user-checkbox", function() {
		var iTotal = $(".user-checkbox[value]").length;
		var iChecked = $(".user-checkbox[value]:checked").length;
		$(".select-all").prop("checked", iTotal > 0 && iTotal === iChecked);
	});

	$(document).on("input", "#editUserModal input, #editUserModal textarea", function() 
	{
		$(this).closest(".form-group").find(".error-msg").hide();
	});

	$(document).on("change", "#editUserModal select", function() 
	{
		$(this).closest(".form-group").find(".error-msg").hide();
	});
});

function setUserDobMaxDate() {
	var objToday 	= new Date();
	var sToday		= objToday.toISOString().split("T")[0];
	$("#edit-user-dob").attr("max", sToday);
}

$(document).ready(function() {
	setUserDobMaxDate();
});

/**
 * Triggers a reload of the current user table state.
 */
function reloadUserTable() 
{
    refreshCurrentState();
}


/**
 * Fetches specific user details via AJAX and populates the edit modal.
 */
function showUserDetails(pEmail) 
{
    $(".error-msg").hide();

    $.ajax({
        url		: "../user",
        type	: "POST", 
        data: {
            action		: "getUser",
            UserEmail	: pEmail
        },
        success: function(pResponse) 
        {
            if (pResponse && Object.keys(pResponse).length > 0) 
            {
                $("#edit-user-key").val(pResponse.userKey || pResponse.i_UserKey);
                $("#edit-user-first-name").val(pResponse.userFirstName || pResponse.s_UserFirstName);
                $("#edit-user-middle-name").val(pResponse.userMiddleName || pResponse.s_UserMiddleName);
                $("#edit-user-last-name").val(pResponse.userLastName || pResponse.s_UserLastName);
                $("#edit-user-email").val(pResponse.userEmail || pResponse.s_UserEmail);
                $("#edit-user-contact").val(pResponse.userPhoneNumber || pResponse.l_UserPhoneNumber);
                $("#edit-user-gender").val(pResponse.userGender || pResponse.s_UserGender);
                $("#edit-user-address").val(pResponse.userAddress || pResponse.s_UserAddress);

                const objDob = pResponse.userDob || pResponse.dt_UserDob;

                if (objDob && objDob.year) 
                {
                    let sYear	= objDob.year;
                    let sMonth 	= String(objDob.month).padStart(2, "0");
                    let sDay 	= String(objDob.day).padStart(2, "0");
                    $("#edit-user-dob").val(sYear + "-" + sMonth + "-" + sDay);
                } 
                else if (typeof objDob === "string") 
                {
                    $("#edit-user-dob").val(objDob); 
                }

                $("#editUserModal").modal("show");
            }
        },
        error: function(pXhr) 
        {
            console.error("Failed to fetch user. Status:", pXhr.status);
        }
    });
}


/**
 * Validates user input and performs AJAX update for user details.
 */
function updateUserDetails() 
{
    var sUserKey 		= $("#edit-user-key").val();
    var sUserFirstName 	= $("#edit-user-first-name").val().trim();
    var sUserMiddleName = $("#edit-user-middle-name").val().trim();
    var sUserLastName 	= $("#edit-user-last-name").val().trim();
    var sUserEmail 		= $("#edit-user-email").val().trim();
    var sUserContact 	= $("#edit-user-contact").val().trim();
    var sUserAddress 	= $("#edit-user-address").val().trim();
    var sUserGender 	= $("#edit-user-gender").val();
    var sUserDob 		= $("#edit-user-dob").val();
    var bValid 			= true;

    const objEmailPattern 	= /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
    const objNamePattern 	= /^[A-Za-z]+([ '-][A-Za-z]+)*$/;
    var objContactPattern 	= /^[6-9]\d{9}$/;
    var sToday 				= new Date().toISOString().split("T")[0];

    $(".error-msg").hide();

	if (!sUserFirstName) {
		$("#first-name-err").text("First name cannot be empty").show();
		bValid = false;
	}
	else if (!objNamePattern.test(sUserFirstName)) {
		$("#first-name-err").text("Only alphabets are allowed").show();
		bValid = false;
	}

	if (sUserMiddleName !== "" && !objNamePattern.test(sUserMiddleName)) {
		$("#middle-name-err").text("Only alphabets are allowed").show();
		bValid = false;
	}

	if (!sUserLastName) {
		$("#last-name-err").text("Last name cannot be empty").show();
		bValid = false;
	}
	else if (!objNamePattern.test(sUserLastName)) {
		$("#last-name-err").text("Only alphabets are allowed").show();
		bValid = false;
	}

    if (!sUserEmail) 
    {
        $("#email-err").text("Email cannot be empty").show();
        bValid = false;
    }

    if (!sUserContact) 
    {
        $("#contact-err").text("Contact cannot be empty").show();
        bValid = false;
    }

    if (!sUserGender) 
    {
        $("#gender-err").text("Choose gender").show();
        bValid = false;
    }

    if (sUserEmail && !objEmailPattern.test(sUserEmail)) 
    {
        $("#email-err").text("Invalid email format").show();
        bValid = false;
    }

    if (sUserContact && !objContactPattern.test(sUserContact)) 
    {
        $("#contact-err").text("Mobile number must be 10 digits and start with 6, 7, 8, or 9").show();
        bValid = false;
    }

    if (sUserDob === "") 
    {
        $("#dob-err").text("Choose DOB").show();
        bValid = false;
    } 
    else if (sUserDob > sToday) 
    {
        $("#dob-err").text("DOB cannot be in the future").show();
        bValid = false;
    }

    if (bValid) 
    {
        Swal.fire({
            title	: "Are you sure?",
            text	: "Do you want to save the changes?",
            icon	: "question",
            showCancelButton	: true,
            confirmButtonText	: "Yes, save changes",
            confirmButtonColor	: "#28a745"
        }).then((objResult) => 
        {
            if (objResult.isConfirmed) 
            {
                $.ajax({
                    url		: "../user",
                    type 	: "POST",
                    data: {
                        action			: "updateUser",
                        UserKey			: sUserKey,
                        UserFirstName	: sUserFirstName,
                        UserMiddleName	: sUserMiddleName,
                        UserLastName	: sUserLastName,
                        UserEmail		: sUserEmail,
                        UserContact		: sUserContact,
                        UserAddress		: sUserAddress,
                        UserGender		: sUserGender,
                        UserDOB			: sUserDob
                    },
                    success: function() 
                    {
						$("#editUserModal").modal("hide");
                        Swal.fire("Success", "Profile updated successfully", "success").then(() => 
                        {
                            reloadUserTable();
                            $("#editUserForm")[0].reset();
                            $(".error-msg").hide();
                           
                            
                        });
                    },
                    error: function() 
                    {
                        Swal.fire("Error", "Unable to update profile.", "error");
                    }
                });
            }
        });
    }
}


/**
 * Initiates bulk deletion of selected users.
 */
function deleteUsers() 
{
    var objUserKeys = getSelectedUserKeys();

    if (objUserKeys.length === 0) 
    {
        Swal.fire("Operation failed", "Select at least 1 user", "error");
    }
    else
    {
        Swal.fire({
            title	: "Delete Users?",
            text	: "This action cannot be undone!",
            icon	: "warning",
            showCancelButton	: true,
            confirmButtonColor	: "#d33",
            confirmButtonText	: "Yes, delete them"
        }).then((objResult) => 
        {
            if (objResult.isConfirmed) 
            {
                $.ajax({
                    url		: "../user",
                    type	: "POST",
                    traditional	: true,
                    data: {
                        action		: "deleteUsers",
                        userKeys	: objUserKeys
                    },
                    success: function() 
                    {
                        Swal.fire("Deleted!", "Users have been deleted.", "success").then(() => 
                        {
                            refreshCurrentState(true);
                        });
                    }
                });
            }
        });
    }
}


/**
 * Initiates deletion for a single user by their unique key.
 */
function deleteUser(pUserKey) 
{
    Swal.fire({
        title	: "Are you sure?",
        text	: "Do you want to delete this user?",
        icon	: "warning",
        showCancelButton	: true,
        confirmButtonColor	: "#ff0000",
        confirmButtonText	: "Yes, delete"
    }).then((objResult) => 
    {
        if (objResult.isConfirmed) 
        {
            $.ajax({
                url		: "../user",
                type	: "POST",
                data: {
                    action	: "deleteUsers",
                    UserKey	: pUserKey
                },
                success: function() 
                {
                    Swal.fire("Deleted!", "User deleted successfully.", "success").then(() => 
                    {
                        refreshCurrentState(true);
                    });
                }
            });
        }
    });
}


/**
 * Resets the user edit modal form and clears validation messages.
 */
function clearUserDetails() 
{
    $("#editUserForm")[0].reset();
    $(".error-msg").hide();
    $("#edit-user-key").val("");
}


/**
 * Aggregates all checked user keys from the table.
 */
function getSelectedUserKeys() 
{
    var objSelectedKeys = [];

    $(".user-checkbox:checked").each(function() 
    {
        objSelectedKeys.push($(this).val());
    });

    return objSelectedKeys;
}

/**
 * Modern PDF Download using jQuery AJAX and SweetAlert2 Notification.
 * Handles the binary response, triggers a download, and shows a custom UI.
 */
function downloadUserPDF(pEmail) {
    Swal.fire({
        title	: 'Preparing PDF...',
        didOpen	: () => { Swal.showLoading(); }
    });

    $.ajax({
        url		: "../user",
        type	: "POST",
        data: { 
			 action		: "download",
			 UserEmail	: pEmail 
		},
        xhrFields: { responseType: 'blob' },
        success: function(pBlob) {
            const objBlob 	= new Blob([pBlob], { type: 'application/pdf' });
            const sBlobUrl 	= window.URL.createObjectURL(objBlob);
            const objLink 	= document.createElement("a");
            objLink.href 	= sBlobUrl;
            objLink.download = "User_Report_" + pEmail + ".pdf";
            document.body.appendChild(objLink);
            objLink.click();
            document.body.removeChild(objLink);

           Swal.fire({
                title	: "Success!",
                text	: "The PDF has been downloaded successfully.",
                icon	: "success",
                confirmButtonText	: "Close",
                confirmButtonColor	: "#28a745",
                timer	: 5000,
                timerProgressBar	: true
            });
            setTimeout(() => window.URL.revokeObjectURL(sBlobUrl), 1000);
        },
        error: () => { 
            Swal.fire("Error", "The server failed to generate the PDF.", "error"); 
        }
    });
}