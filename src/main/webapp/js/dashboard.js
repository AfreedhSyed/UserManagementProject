/******
File Header : dashboard.js
Description : Client-side scripts for user listing, searching, and pagination.
Author      : Afreedh Syed
Created On  : April 29, 2026
Maintenance History : Standardized naming and structure.
Copyright   : iTech Workshop Private Limited 2001-2026
All rights reserved.
***********************/

/** Global variables for state management. */
var iCurrentPage 		= 1;
var iPageSize 			= 10;
var iTotalRecords 		= 0;
var bIsSearchMode 		= false;
var objLastSearchData 	= null;
var bIsSearchClicked 	= false;
var sCurrentSortColumn 	= ""; 
var sCurrentSortOrder 	= "";


$(document).ready(function () {

    var objToday 	= new Date();
    var sToday 		= objToday.toISOString().split("T")[0];
    $(".max-today").attr("max", sToday);
    startLiveClock();
    $("#userSearchForm")[0].reset();
    loadUsers();
});


/**
 * Handles Clock
 */
function startLiveClock() {

    function updateClock() {

        var objDate 	= new Date();
        var iHours 		= objDate.getHours();
        var sMinutes 	= String(objDate.getMinutes()).padStart(2, '0');
        var sSeconds 	= String(objDate.getSeconds()).padStart(2, '0');
        var sAmPm 		= iHours >= 12 ? "PM" : "AM";
        iHours 			= iHours % 12;
        iHours 			= iHours ? iHours : 12;
        var sHours 		= String(iHours).padStart(2, '0');
        var sTime 		= sHours + ":" + sMinutes + ":" + sSeconds + " " + sAmPm;
        $("#live-clock").text(sTime);
    }
    updateClock();
    setInterval(updateClock, 1000);
}

/**
 * Handles Loading spinner
 */
function toggleTableLoader(show) 
{
    if (show) 
	{
        $("#table-specific-loader").css("display", "flex").fadeIn(100);
        $("#user-table").css("filter", "blur(1px)"); 
    } 
	else 
	{
        $("#table-specific-loader").fadeOut(200);
        $("#user-table").css("filter", "none");
    }
}

/**
 * Handles column sorting logic for the user table.
 */
function handleSort(pColumnName) 
{
    if (sCurrentSortColumn === pColumnName) 
    {
        if (sCurrentSortOrder === "ASC") 
        {
            sCurrentSortOrder = "DESC";
        }
        else if (sCurrentSortOrder === "DESC") 
        {
            sCurrentSortOrder 	= "";
            sCurrentSortColumn	= "";
        }
    } 
    else 
    {
        sCurrentSortColumn 		= pColumnName;
        sCurrentSortOrder	 	= "ASC";
    }

    iCurrentPage = 1; 

    if (bIsSearchMode) 
    {
        searchUsers(1);
    } 
    else 
    {
        loadUsers(1);
    }
}


/**
 * Resets the search form and reloads the default user list.
 */
function clearSearchForm() 
{
    var bNeedsReload 	= bIsSearchMode || sCurrentSortColumn !== "";
    $("#userSearchForm")[0].reset();
    bIsSearchClicked 	= false;
    bIsSearchMode 		= false;
    objLastSearchData 	= null;
    iCurrentPage		= 1;
    sCurrentSortColumn 	= "";
    sCurrentSortOrder 	= "";

    if (bNeedsReload) 
    {
        loadUsers(1);
    }
    else 
    {
        updateSortUI();
        console.log("Already at default state. Skipping server request.");
    }
}


/**
 * Refreshes the user list based on the current search or load state.
 */
function refreshCurrentState() 
{
    if (bIsSearchMode) 
    {
        searchUsers(iCurrentPage);
    } 
    else 
    {
        loadUsers(iCurrentPage);
    }
}


/**
 * Validates search criteria and triggers the search process.
 */
function searchBtnClicked() 
{
    var sFirstName 	= $("#search-fn").val().trim();
    var sLastName 	= $("#search-ln").val().trim();
    var sEmail 		= $("#search-email").val().trim();
    var sContact 	= $("#search-contact").val().trim();
    var sGender 	= $("#search-gender").val();
    var sAddress 	= $("#search-address").val().trim();
    
    var bHasFilter = (
        sFirstName !== "" ||
        sLastName !== "" ||
        sEmail !== "" ||
        sContact !== "" ||
        sGender !== "" ||
        sAddress !== ""
    );

    if (!bHasFilter) 
    {
        Swal.fire({
            icon	: 'warning',
            title	: 'No Filters',
            text	: 'Please select at least one filter'
        });
    }
    else
    {
        bIsSearchClicked = true;
        searchUsers(1);
    }
}


/**
 * Updates the page size and resets pagination to the first page.
 */
function pageSizeChange() 
{
    iPageSize = parseInt($("#pageSizeDropDown").val());
    
    if (bIsSearchMode) 
    {
        searchUsers(1);
    }
    else 
    {
        loadUsers(1);
    }
}


/**
 * Navigates to a specific page number entered by the user.
 */
function goToPage() 
{
    iPageSize 			= parseInt($("#pageSizeDropDown").val());
    var objInputField 	= $("#goToInput");
    var iInputPage 		= parseInt(objInputField.val());
    var objErrorTip		= $("#goToError");
    var iTotalPages 	= parseInt($(".pagination .page-item").last().prev().text()) || 1;

    if (isNaN(iInputPage) || iInputPage < 1 || iInputPage > iTotalPages) 
    {
        objErrorTip.text(isNaN(iInputPage) ? "Enter number" : "No such page, Pick from 1 to " + iTotalPages);
        objErrorTip.addClass("show");
        objInputField.addClass("is-invalid");

        setTimeout(() => 
        {
            objErrorTip.removeClass("show");
            objInputField.removeClass("is-invalid");
        }, 2500);
    }
    else
    {
        iCurrentPage = iInputPage;
        objInputField.val("");

        if (bIsSearchMode) 
        {
            searchUsers(iCurrentPage);
        }
        else 
        {
            loadUsers(iCurrentPage);
        }
    }
}


/**
 * Fetches the user list from the server via AJAX.
 */
function loadUsers(pPage = 1) 
{	
	toggleTableLoader(true);
    if (pPage >=1)
    {
        iCurrentPage = pPage;
        $.ajax({
            url	 : "User.jsp",
            type : "POST",
            data: {
                AdminId		: $("#adminId").val(),
                action		: "listAllUsers",
                page		: iCurrentPage,
                pageSize	: iPageSize,
                sortBy		: sCurrentSortColumn,   
                sortOrder	: sCurrentSortOrder  
            },
            success: function(pResponse) 
            {
                if (pResponse.indexOf("no-data-row") !== -1 && iCurrentPage > 1) 
                {
                    iCurrentPage--; 
                    loadUsers(iCurrentPage);
					toggleTableLoader(false); 

                }
                else
                {
                    $("#user-list-block").html(pResponse);
                    updateSortUI();
                    $("#pageSizeDropDown").val(iPageSize);
                    $("#goToInput").val("");
					toggleTableLoader(false);
					
                    setTimeout(function() {
                        $("#dashboard-init-loader").fadeOut(100, function() {
                            $("#page-wrapper").fadeIn(100);
                        });
                    }, 100);
                }
            }
        });
    }
}


/**
 * Performs a filtered search for users based on form data.
 */
function searchUsers(pPage = 1) 
{
   iCurrentPage = pPage;
    if (bIsSearchClicked || !objLastSearchData) 
    {
        objLastSearchData = {
            action				: "searchUsers",
            AdminId				: $("#adminId").val(),
            FirstName			: $("#search-fn").val().trim() || "",
            FirstNameCondition	: $("#firstNameCondition").val() || "",
            LastName			: $("#search-ln").val().trim() || "",
            LastNameCondition	: $("#lastNameCondition").val() || "",
            Email				: $("#search-email").val().trim() || "",
            EmailCondition		: $("#emailCondition").val() || "",
            Contact				: $("#search-contact").val().trim() || "",
            ContactCondition	: $("#contactCondition").val() || "",
            Address				: $("#search-address").val().trim() || "",
            AddressCondition	: $("#addressCondition").val() || "",
            Gender				: $("#search-gender").val() || "",
        };
        bIsSearchClicked 	= false;
        bIsSearchMode 		= true; 
    }
    
    toggleTableLoader(true);
    var objData = {...objLastSearchData, page: iCurrentPage, pageSize: iPageSize, sortBy: sCurrentSortColumn, sortOrder: sCurrentSortOrder};
    $.ajax({
        url		: "User.jsp",
        type	: "POST",
        data	: objData,
		success: function(pResponse) {
			if (pResponse.indexOf("no-data-row") !== -1) {
				if (iCurrentPage > 1) {
					iCurrentPage--;
					searchUsers(iCurrentPage);
				}
				else 
				{
					$("#user-list-block").html(pResponse);
					toggleTableLoader(false);
				}
			}
			else 
			{
				$("#user-list-block").html(pResponse);
				updateSortUI();
				$("#pageSizeDropDown").val(iPageSize);
				$("#goToInput").val();
				toggleTableLoader(false);
			}
		}
    });
}


/**
 * Updates the sorting icons in the table header.
 */
function updateSortUI() 
{
    $(".sort-icon").attr("src", "../images/sort-arrows-couple-pointing-up-and-down.png").css("opacity", "0.3");

    if (sCurrentSortColumn && sCurrentSortOrder)
    {   
        var objActiveHeader = $(`.sortable-header[onclick*='${sCurrentSortColumn}']`);
        var sIconPath 		= sCurrentSortOrder === "ASC" ? "../images/caret-asc.png" : "../images/caret-desc.png";
        objActiveHeader.find(".sort-icon").attr("src", sIconPath).css("opacity", "1");
    }
}


/**
 * Entry point for pagination clicks.
 */
function handlePagination(pPage,pageReload=false) 
{
 	 if (pPage === iCurrentPage && !pageReload) 
    {
        return;
    }
    if (pPage >= 1)
    {
        if (bIsSearchMode && objLastSearchData !== null) 
        {
            searchUsers(pPage);
        }
        else 
        {
            bIsSearchMode = false;
            loadUsers(pPage);
        }
    }
}