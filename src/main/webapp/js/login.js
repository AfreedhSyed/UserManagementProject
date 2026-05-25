/******
File Header : login.js
Description : Handles administrator login validation, UI feedback, and AJAX authentication.
Author      : Afreedh Syed
Created On  : March 15, 2026
Maintenance History : Standardized naming and formatting for production.
Copyright   : iTech Workshop Private Limited 2001-2026
All rights reserved.
***********************/

$(document).ready(function() 
{

    var objToday 	= new Date();
    var sToday 		= objToday.toISOString().split("T")[0];

    $(".max-today").attr("max", sToday);

    $("#admin_id").blur(function() 
    {
        var sAdminId = $("#admin_id").val().trim();
        if (sAdminId === "") 
        {
            $("#idEmpty").show();
            $("#idNotFound").hide();
            $("#adminNotFound").hide();
        } 
        else 
        {
            $("#idEmpty").hide();
        }
    });

    $("#admin_password").blur(function() 
    {
        var sPassword = $("#admin_password").val();

        if (sPassword === "") 
        {
            $("#pwdEmpty").show();
            $("#pwdIncorrect").hide();
            $("#adminNotFound").hide();
        } 
        else 
        {
            $("#pwdEmpty").hide();
        }
    });

    $("#admin_id").keyup(function() 
    {
        var sAdminId = $("#admin_id").val().trim();

        if (sAdminId !== "") 
        {
            $("#idEmpty").hide();
            $("#idNotFound").hide();
            $("#adminNotFound").hide();
        }
    });

    $("#admin_password").keyup(function() 
    {
        var sPassword = $("#admin_password").val();

        if (sPassword !== "") 
        {
            $("#pwdEmpty").hide();
            $("#pwdIncorrect").hide();
            $("#adminNotFound").hide();
        }
    });
});


/**
 * Toggles the password input between hidden and plain text.
 */
function togglePassword(pFieldId, pBtnElement) 
{
    var objPasswordInput 	= document.getElementById(pFieldId);
    var objIconImg 			= pBtnElement.querySelector('img');

    if (objPasswordInput.type === "password") 
    {
        objPasswordInput.type = "text";
        objIconImg.src = "images/eye-slash.svg"; 
    } 
    else 
    {
        objPasswordInput.type = "password";
        objIconImg.src = "images/eye.svg"; 
    }
}


/**
 * Validates credentials and performs AJAX login request.
 */
function loginAdmin() 
{
    var sAdminId 	= $("#admin_id").val().trim();
    var sPassword 	= $("#admin_password").val();
    var bValid 		= true;

    $(".error-msg").hide();

    if (sAdminId === "") 
    {
        $("#idEmpty").show();
        bValid = false;
    }

    if (sPassword === "") 
    {
        $("#pwdEmpty").show();
        bValid = false;
    }

    if (bValid) 
    {
        $.ajax({
            url		: "admin",
            type	: "POST",
            data: {
                AdminId	: sAdminId,
                Password: sPassword,
                action	: "login"
            },
            success: function() 
            {
                window.location.href = "pages/Dashboard.jsp";
            },
            error: function() 
            {
                $("#adminNotFound").show();
            }
        });
    }
}