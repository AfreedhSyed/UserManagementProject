/******
File Header : User.java
Description : Model class for storing User details such as personal information, contact details, and account metadata.
Author      : Afreedh Syed
Created On  : March 03, 2026
Maintenance History :
Initial Version
Copyright   : iTech Workshop Private Limited 2001-2026
All rights reserved.
***********************/

package com.expedium.demo.user.model;

import java.sql.Date;

public class User 
{
	private int 	i_UserKey;
	private String 	s_UserFirstName;
	private String 	s_UserMiddleName;
	private String 	s_UserLastName;
	private String 	s_UserEmail;
	private Long 	l_UserPhoneNumber;
	private String 	s_UserGender;
	private Date 	dt_UserDob;
	private String 	s_UserAddress;
	private String 	s_CreatedBy;
	
	public int getUserKey() 
	{
		return i_UserKey;
	}
	
	public void setUserKey(int pUserKey) 
	{
		this.i_UserKey = pUserKey;
	}
	
	public String getUserFirstName() 
	{
		return s_UserFirstName;
	}
	
	public void setUserFirstName(String pUserFirstName) 
	{
		this.s_UserFirstName = pUserFirstName;
	}
	
	public String getUserMiddleName() 
	{
		return s_UserMiddleName;
	}
	
	public void setUserMiddleName(String pUserMiddleName) 
	{
		this.s_UserMiddleName = pUserMiddleName;
	}
	
	public String getUserLastName() 
	{
		return s_UserLastName;
	}
	public void setUserLastName(String pUserLastName) 
	{
		this.s_UserLastName = pUserLastName;
	}
	
	public String getUserEmail() 
	{
		return s_UserEmail;
	}
	
	public void setUserEmail(String pUserEmail) 
	{
		this.s_UserEmail = pUserEmail;
	}
	
	public Long getUserPhoneNumber() 
	{
		return l_UserPhoneNumber;
	}
	
	public void setUserPhoneNumber(Long pUserPhoneNumber) 
	{
		this.l_UserPhoneNumber = pUserPhoneNumber;
	}
	
	public String getUserGender() 
	{
		return s_UserGender;
	}
	
	public void setUserGender(String pUserGender) 
	{
		this.s_UserGender = pUserGender;
	}
	
	public Date getUserDob() 
	{
		return dt_UserDob;
	}
	
	public void setUserDob(Date pUserDob) 
	{
		this.dt_UserDob = pUserDob;
	}
	
	public String getUserAddress() 
	{
		return s_UserAddress;
	}
	
	public void setUserAddress(String pUserAddress) 
	{
		this.s_UserAddress = pUserAddress;
	}
	
	public String getCreatedBy() 
	{
		return s_CreatedBy;
	}
	
	public void setCreatedBy(String pCreatedBy) 
	{
		this.s_CreatedBy = pCreatedBy;
	}
	
}
