package com.expedium.demo.admin.model;

import java.sql.Date;

public class Admin 
{
	private int 	i_AdminKey;
	private String 	s_AdminId;
	private String 	s_AdminFirstName;
	private String 	s_AdminMiddleName;
	private String 	s_AdminLastName;
	private String 	s_AdminEmail;
	private String 	s_AdminPassword;
	private long 	l_AdminContact;
	private String 	s_AdminAddress;
	private String 	s_AdminGender;
	private Date 	dt_AdminDob;
	private String 	s_AdminForgotPasswordQuestion;
	private String 	s_AdminForgotPasswordAnswer;
	private Date 	dt_AdminCreatedAt;
	
	
	//getters and setters
	public int getAdminKey() 
	{
		return i_AdminKey;
	}
	
	public void setAdminKey(int pAdminKey) 
	{
		this.i_AdminKey = pAdminKey;
	}
	
	public String getAdminId() 
	{
		return s_AdminId;
	}
	
	public void setAdminId(String pAdminId) 
	{
		this.s_AdminId = pAdminId;
	}
	
	public String getAdminFirstName() 
	{
		return s_AdminFirstName;
	}
	
	public void setAdminFirstName(String pAdminFirstName) 
	{
		this.s_AdminFirstName = pAdminFirstName;
	}

	public String getAdminMiddleName() 
	{
		return s_AdminMiddleName;
	}
	
	public void setAdminMiddleName(String pAdminMiddleName) 
	{
		this.s_AdminMiddleName = pAdminMiddleName;
	}

	public String getAdminLastName() 
	{
		return s_AdminLastName;
	}
	
	public void setAdminLastName(String pAdminLastName) 
	{
		this.s_AdminLastName = pAdminLastName;
	}

	public String getAdminEmail() 
	{
		return s_AdminEmail;
	}
	
	public void setAdminEmail(String pAdminEmail) 
	{
		this.s_AdminEmail = pAdminEmail;
	}
	
	public String getAdminPassword() 
	{
		return s_AdminPassword;
	}

	public void setAdminPassword(String pAdminPassword) 
	{
		this.s_AdminPassword = pAdminPassword;
	}
	
	public long getAdminContact()
	{
		return l_AdminContact;
	}

	public void setAdminContact(long pAdminContact) 
	{
		this.l_AdminContact = pAdminContact;
	}
	
	public String getAdminAddress() 
	{
		return s_AdminAddress;
	}

	public void setAdminAddress(String pAdminAddress) 
	{
		this.s_AdminAddress = pAdminAddress;
	}
	
	public String getAdminGender() 
	{
		return s_AdminGender;
	}

	public void setAdminGender(String pAdminGender) 
	{
		this.s_AdminGender = pAdminGender;
	}
	
	public Date getAdminDob() 
	{
		return dt_AdminDob;
	}
	
	public void setAdminDob(Date pAdminDob) 
	{
		this.dt_AdminDob = pAdminDob;
	}
	
	public Date getAdminCreatedAt() 
	{
		return dt_AdminCreatedAt;
	}
	
	public String getAdminForgotPasswordQuestion() 
	{
		return s_AdminForgotPasswordQuestion;
	}

	public void setAdminForgotPasswordQuestion(String pAdminForgotPasswordQuestion) 
	{
		this.s_AdminForgotPasswordQuestion = pAdminForgotPasswordQuestion;
	}

	public String getAdminForgotPasswordAnswer() 
	{
		return s_AdminForgotPasswordAnswer;
	}

	public void setAdminForgotPasswordAnswer(String pAdminForgotPasswordAnswer) 
	{
		this.s_AdminForgotPasswordAnswer = pAdminForgotPasswordAnswer;
	}
	
	public void setAdminCreatedAt(Date pAdminCreatedAt) 
	{
		this.dt_AdminCreatedAt = pAdminCreatedAt;
	}

}
