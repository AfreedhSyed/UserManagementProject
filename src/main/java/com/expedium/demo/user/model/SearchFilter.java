/******
File Header : SearchFilter.java
Description : Model class used for storing user search filter details, pagination, and sorting information.
Author      : Afreedh Syed
Created On  : March 03, 2026

Maintenance History :
Initial Version

Copyright   : iTech Workshop Private Limited 2001-2026
All rights reserved.
***********************/

package com.expedium.demo.user.model;

/**
 * UserSearchRequest.
 * This class is used for storing user search request details.
 */
public class SearchFilter
{
    private String 	s_Action;
    private String 	s_AdminId;
    private String 	s_FirstName;
    private String 	s_FirstNameCondition;
    private String 	s_LastName;
    private String	s_LastNameCondition;
    private String	s_Email;
    private String 	s_EmailCondition;
    private String 	s_Contact;
    private String 	s_ContactCondition;
    private String 	s_Address;
    private String 	s_AddressCondition;
    private String 	s_Gender;
    private int 	i_Page;
    private int 	i_PageSize;
    private String 	s_SortBy;
    private String 	s_SortOrder;

    /**
     * Default constructor.
     */
    public SearchFilter()
    {
        super();
    }

    public String getAction()
    {
        return s_Action;
    }

    public void setAction(String pAction)
    {
        this.s_Action = pAction;
    }

    public String getAdminId()
    {
        return s_AdminId;
    }

    public void setAdminId(String pAdminId)
    {
        this.s_AdminId = pAdminId;
    }

    public String getFirstName()
    {
        return s_FirstName;
    }

    public void setFirstName(String pFirstName)
    {
        this.s_FirstName = pFirstName;
    }

    public String getFirstNameCondition()
    {
        return s_FirstNameCondition;
    }

    public void setFirstNameCondition(String pFirstNameCondition)
    {
        this.s_FirstNameCondition = pFirstNameCondition;
    }

    public String getLastName()
    {
        return s_LastName;
    }

    public void setLastName(String pLastName)
    {
        this.s_LastName = pLastName;
    }

    public String getLastNameCondition()
    {
        return s_LastNameCondition;
    }

    public void setLastNameCondition(String pLastNameCondition)
    {
        this.s_LastNameCondition = pLastNameCondition;
    }

    public String getEmail()
    {
        return s_Email;
    }

    public void setEmail(String pEmail)
    {
        this.s_Email = pEmail;
    }

    public String getEmailCondition()
    {
        return s_EmailCondition;
    }

    public void setEmailCondition(String pEmailCondition)
    {
        this.s_EmailCondition = pEmailCondition;
    }

    public String getContact()
    {
        return s_Contact;
    }

    public void setContact(String pContact)
    {
        this.s_Contact = pContact;
    }

    public String getContactCondition()
    {
        return s_ContactCondition;
    }

    public void setContactCondition(String pContactCondition)
    {
        this.s_ContactCondition = pContactCondition;
    }

    public String getAddress()
    {
        return s_Address;
    }

    public void setAddress(String pAddress)
    {
        this.s_Address = pAddress;
    }

    public String getAddressCondition()
    {
        return s_AddressCondition;
    }

    public void setAddressCondition(String pAddressCondition)
    {
        this.s_AddressCondition = pAddressCondition;
    }

    public String getGender()
    {
        return s_Gender;
    }

    public void setGender(String pGender)
    {
        this.s_Gender = pGender;
    }

    public int getPage()
    {
        return i_Page;
    }

    public void setPage(int pPage)
    {
        this.i_Page = pPage;
    }

    public int getPageSize()
    {
        return i_PageSize;
    }

    public void setPageSize(int pPageSize)
    {
        this.i_PageSize = pPageSize;
    }

    public String getSortBy()
    {
        return s_SortBy;
    }

    public void setSortBy(String pSortBy)
    {
        this.s_SortBy = pSortBy;
    }

    public String getSortOrder()
    {
        return s_SortOrder;
    }

    public void setSortOrder(String pSortOrder)
    {
        this.s_SortOrder = pSortOrder;
    }
}