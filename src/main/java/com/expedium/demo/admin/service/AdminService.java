/******
File Header       : AdminService.java
Description       : Service layer for handling Admin business logic, validation, registration, profile updates, and password management.
Author            : Afreedh Syed
Created On        : March 03, 2026
Maintenance History : Initial Version
Copyright         : iTech Workshop Private Limited 2001-2026
All rights reserved.
***********************/
package com.expedium.demo.admin.service;

import com.expedium.demo.admin.dao.AdminDAO;
import com.expedium.demo.admin.model.Admin;
import com.expedium.demo.user.dao.UserDAO;
import org.apache.log4j.Logger;

public class AdminService 
{
	private static final Logger g_objLogger = Logger.getLogger(AdminService.class);

	
	/**
	 * Validates admin login credentials using DAO layer.
	 *
	 * @param pId Admin ID
	 * @param pPassword Admin password
	 * @return true if credentials are valid, otherwise false
	 */
	public boolean validateAdmin(String pId, String pPassword) 
	{
		AdminDAO objAdminDao = new AdminDAO();
		g_objLogger.info("Requesting DAO validation for AdminId: " + pId);
		return objAdminDao.validateAdmin(pId, pPassword);
	}
	
	/**
	 * Retrieves admin details for the given admin ID.
	 *
	 * @param pAdminId Admin ID
	 * @return Admin object containing admin details
	 */
	public Admin getAdmin(String pAdminId) 
	{	
		AdminDAO objAdminDao = new AdminDAO();
		g_objLogger.debug("Retrieving admin record for AdminId: " + pAdminId);
		Admin objAdmin = objAdminDao.getAdmin(pAdminId);
		return objAdmin;
		
	}
	
	/**
	 * Registers a new admin after validating admin ID and email uniqueness.
	 *
	 * @param pAdmin Admin object containing registration details
	 * @return true if registration is successful, otherwise false
	 */
	public boolean registerAdmin(Admin pAdmin) 
	{
	    UserDAO objUserDao 		= new UserDAO();
	    AdminDAO objAdminDao 	= new AdminDAO();

	    g_objLogger.info("Registering new admin with AdminId: " + pAdmin.getAdminId());
	    
	    objAdminDao.checkAdmin(pAdmin.getAdminId(), pAdmin.getAdminEmail(), true);

	    if (objUserDao.checkUserByEmail(pAdmin.getAdminEmail())) 
	    {
	        g_objLogger.warn("Conflict detected. Email " + pAdmin.getAdminEmail() + " is already used by a regular user");
	        throw new RuntimeException("EMAIL_USED_BY_USER");
	    }

	    boolean result = objAdminDao.addAdmin(pAdmin);
	    g_objLogger.info("Registration result for " + pAdmin.getAdminId() + ": " + result);
	    return result;
	}

	
	/**
	 * Retrieves admin details using email address.
	 *
	 * @param pEmail Admin email address
	 * @return Admin object containing admin details
	 */
	public Admin getAdminByEmail(String pEmail) 
	{
	    AdminDAO objAdminDao = new AdminDAO();
	    return objAdminDao.getAdminByEmail(pEmail);
	}

	
	/**
	 * Verifies the security answer for the given admin email.
	 *
	 * @param pEmail Admin email address
	 * @param pAnswer Security answer entered by admin
	 * @return true if answer matches, otherwise false
	 */
	public boolean verifySecurityAnswer(String pEmail, String pAnswer) 
	{
	    AdminDAO objAdminDao 	= new AdminDAO();
	    Admin objAdmin 			= objAdminDao.getAdminByEmail(pEmail);
	    return objAdmin != null && objAdmin.getAdminForgotPasswordAnswer().equalsIgnoreCase(pAnswer);
	}
	
	
	/**
	 * Checks whether an admin exists for the given email address.
	 *
	 * @param pEmail Admin email address
	 * @return true if admin exists, otherwise false
	 */
	public boolean checkAdminByEmail(String pEmail)
	{
	    AdminDAO objAdminDao = new AdminDAO();
	    g_objLogger.debug("Checking admin existence by email: " + pEmail);
	    return objAdminDao.checkAdmin(null, pEmail, false);
	}

	
	/**
	 * Updates admin details after verifying admin existence.
	 *
	 * @param pAdmin Admin object containing updated details
	 * @return true if update is successful, otherwise false
	 */
	public boolean updateAdmin(Admin pAdmin)
	{
		AdminDAO objAdminDao = new AdminDAO();

		g_objLogger.info("Initiating update check for AdminId: " + pAdmin.getAdminId());
		boolean exists = objAdminDao.checkAdmin(pAdmin.getAdminId(), null, false);

		if (exists) 
		{
			return objAdminDao.updateAdmin(pAdmin);
		} 
		else 
		{
			g_objLogger.warn("Update failed. AdminId " + pAdmin.getAdminId() + " does not exist in database");
		}

		return false;
	}
	
	/**
	 * Updates admin password after validating current password.
	 *
	 * @param pCurrentPassword Current admin password
	 * @param pNewPassword New password to update
	 * @param pAdminId Admin ID
	 * @return true if password update is successful, otherwise false
	 */
	public boolean updatePassword(String pCurrentPassword, String pNewPassword, String pAdminId)
	{
	    AdminDAO objAdminDao = new AdminDAO();
	    g_objLogger.info("Verifying current password for AdminId: " + pAdminId);
	    if (objAdminDao.validateAdmin(pAdminId, pCurrentPassword)) 
	    {
	        g_objLogger.info("Verification successful. Updating password for AdminId: " + pAdminId);
	        return objAdminDao.updatePassword(pAdminId, pNewPassword);
	    }

	    g_objLogger.warn("Password update failed. Current password verification failed for AdminId: " + pAdminId);
	    return false;
	}
	
	/**
	 * Resets admin password using registered email address.
	 *
	 * @param pNewPassword New password to update
	 * @param pEmail Registered admin email address
	 * @return true if password reset is successful, otherwise false
	 */
	public boolean resetPassword(String pNewPassword, String pEmail) 
	{
		AdminDAO objAdminDao=new AdminDAO();
		return objAdminDao.resetPassword(pNewPassword,pEmail);
	}

}