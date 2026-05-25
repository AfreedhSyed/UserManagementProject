/******
File Header : logout.js
Description : Handles secure administrator logout with confirmation dialog.
Author      : Afreedh Syed
Created On  : April 22, 2026
Maintenance History : Initial refactor for coding standards compliance.
Copyright   : iTech Workshop Private Limited 2001-2026
All rights reserved.
***********************/

/**
 * Initiates the logout process by showing a confirmation dialog 
 * and calling the backend logout action via AJAX.
 */
function logoutAdmin() 
{
   $("#customLogoutOverlay").css("display", "flex").hide().fadeIn();
    $("#confirmLogoutBtn").off("click").on("click", function () 
    {
        $.ajax({
            url	: "../admin",
            type: "POST",
            data: {
                action: "logout"
            },
            success: function () 
            {
                $("#customLogoutOverlay").fadeOut();
                window.location.href = "../performLogin.html";
            },
            error: function () 
            {
                $("#customLogoutOverlay").fadeOut();
                alert("Unable to log out. Please try again.");
            }
        });
    });

    $("#cancelLogoutBtn").off("click").on("click", function () 
    {
        $("#customLogoutOverlay").fadeOut();
    });
}
