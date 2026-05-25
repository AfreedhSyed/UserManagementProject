/******
File Header : AdminDAO.java
Description : Data Access Object for handling Admin database operations including login, registration, profile update, and password management.
Author      : Afreedh Syed
Created On  : March 03, 2026
Maintenance History : Initial Version
Copyright   : iTech Workshop Private Limited 2001-2026
All rights reserved.
***********************/
package com.expedium.demo.admin.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Date;

import org.apache.log4j.Logger;

import com.expedium.demo.admin.model.Admin;
import com.expedium.demo.exception.AdminEmailExistsException;
import com.expedium.demo.exception.AdminIdExistsException;
import com.expedium.demo.masterdb.DBConnection;
import com.expedium.demo.util.PasswordEncryption;

public class AdminDAO {
	private static final Logger g_objLogger = Logger.getLogger(AdminDAO.class);
	
	// Stored Procedures
	private static final String g_sINSERT_ADMIN_QUERY			 	= "SELECT insert_admin(?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
	private static final String g_sUPDATE_ADMIN_QUERY 				= "SELECT update_admin(?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
	// Direct Queries
	private static final String g_sUPDATE_ADMIN_PASSWORD_QUERY		= "UPDATE tbl_admin SET admin_password_bytes = ? WHERE admin_id = ?";
	private static final String g_sSELECT_ADMIN_QUERY 				= "SELECT * FROM tbl_admin WHERE admin_id = ?";
	private static final String g_sVALIDATE_ADMIN_QUERY 			= "SELECT 1 FROM tbl_admin WHERE admin_id = ? AND admin_password_bytes = ?";
	private static final String g_sCHECK_ADMIN_BY_EMAIL_ID_QUERY 	= "SELECT admin_id, admin_email FROM tbl_admin WHERE (? IS NOT NULL AND admin_id = ?) OR (? IS NOT NULL AND admin_email = ?)";
	private static final String g_sRESET_ADMIN_PASSWORD_QUERY 		= "UPDATE tbl_admin SET admin_password_bytes = ? WHERE admin_email = ?";
	private static final String g_sGET_ADMIN_QUESTION_BY_EMAIL 		= "SELECT * FROM tbl_admin WHERE admin_email = ?";
	
	
	/**
	 * Inserts a new admin record into the database using stored procedure.
	 *
	 * @param pObjAdmin Admin object containing registration details
	 * @return true if admin inserted successfully, otherwise false
	 */
	public boolean addAdmin(Admin pObjAdmin) 
	{
		Connection objDbConnection 		= null;
		boolean bReturnFlag 			= false;
		ResultSet objRs 				= null;
		PreparedStatement objPsInsert 	= null;
		
		try 
		{
			objDbConnection 	= DBConnection.getDBConnection();
			g_objLogger.info("Executing addAdmin for AdminId: " + pObjAdmin.getAdminId());
			objPsInsert 		= objDbConnection.prepareStatement(g_sINSERT_ADMIN_QUERY);
			
			objPsInsert.setString(1, pObjAdmin.getAdminId());
			objPsInsert.setString(2, pObjAdmin.getAdminFirstName());
			
			if (pObjAdmin.getAdminMiddleName().isEmpty()) 
			{
				objPsInsert.setString(3, "");
			} 
			else 
			{
				objPsInsert.setString(3, pObjAdmin.getAdminMiddleName());
			}
			
			objPsInsert.setString(4, pObjAdmin.getAdminLastName());
			objPsInsert.setString(5, pObjAdmin.getAdminEmail());
			objPsInsert.setBytes(6, PasswordEncryption.encrypt(pObjAdmin.getAdminPassword()));
			objPsInsert.setLong(7, pObjAdmin.getAdminContact());
			objPsInsert.setString(8,(pObjAdmin.getAdminAddress() == null || pObjAdmin.getAdminAddress().trim().isEmpty()) ? "" : pObjAdmin.getAdminAddress().trim());
			objPsInsert.setString(9, pObjAdmin.getAdminGender());
			objPsInsert.setDate(10, pObjAdmin.getAdminDob());
			objPsInsert.setString(11, pObjAdmin.getAdminForgotPasswordQuestion());
			objPsInsert.setString(12, pObjAdmin.getAdminForgotPasswordAnswer());
			
			
			g_objLogger.debug("Insert Statement: " + objPsInsert);

			objRs 		= objPsInsert.executeQuery();
			int iRows 	= 0;
			
			if (objRs.next()) 
			{
				iRows 	= objRs.getInt(1);

			}
			if (iRows == 1) 
			{
				g_objLogger.info("Admin record inserted successfully for AdminId: " + pObjAdmin.getAdminId());
				bReturnFlag = true;
			}
			else 
			{
				g_objLogger.warn("Admin record insertion failed (iRows != 1) for AdminId: " + pObjAdmin.getAdminId());
			}

		} 
		catch (SQLException e)
		{
			g_objLogger.error("SQLException in addAdmin for AdminId: " + pObjAdmin.getAdminId() +" "+ e.getMessage());
		    String msg = e.getMessage();

		    if (msg.contains("tbl_admin_admin_id_key"))
		    {
		        throw new AdminIdExistsException("Admin Id already exists");
		    }

		    if (msg.contains("tbl_admin_admin_email_key"))
		    {
		        throw new AdminEmailExistsException("Admin Email already exists");
		    }
		}
		catch (Exception e) 
		{
			g_objLogger.error("Unexpected Exception in addAdmin for AdminId: " + pObjAdmin.getAdminId(), e);
		}
		finally 
		{
			try
			{
				if (objRs != null)
				{
					objRs.close();
				}

				if (objPsInsert != null)
				{
					objPsInsert.close();
				}

				if (objDbConnection != null)
				{
					objDbConnection.close();
				}
			}
			catch (SQLException e)
			{
				g_objLogger.error("Error while closing DB resources", e);
			}
		}

		return bReturnFlag;
	}
	

	/**
	 * Fetches admin details based on admin ID.
	 *
	 * @param pAdminId Unique admin ID
	 * @return Admin object containing admin details
	 */
	public Admin getAdmin(String pAdminId) 
	{
		Connection objDbConnection 	= null;
		PreparedStatement objPs 	= null;
		ResultSet objRs 			= null;
		Admin objAdmin 				= new Admin();

		try 
		{ 	
			objDbConnection 	= DBConnection.getDBConnection();
			g_objLogger.info("Fetching admin data for AdminId: " + pAdminId);
			objPs 	= objDbConnection.prepareStatement(g_sSELECT_ADMIN_QUERY);
			objPs.setString(1, pAdminId);
			objRs 	= objPs.executeQuery();
			boolean bRecordFound = false;
			
			while (objRs.next()) 
			{
				bRecordFound = true;
				objAdmin.setAdminKey(objRs.getInt("admin_key"));
				objAdmin.setAdminId(objRs.getString("admin_id"));
				objAdmin.setAdminFirstName(objRs.getString("admin_first_name"));
				objAdmin.setAdminMiddleName(objRs.getString("admin_middle_name"));
				objAdmin.setAdminLastName(objRs.getString("admin_last_name"));
				objAdmin.setAdminEmail(objRs.getString("admin_email"));
				objAdmin.setAdminContact(objRs.getLong("admin_contact"));
				objAdmin.setAdminAddress(objRs.getString("admin_address"));
				objAdmin.setAdminGender(objRs.getString("admin_gender"));
				objAdmin.setAdminDob(objRs.getDate("admin_dob"));
				objAdmin.setAdminForgotPasswordQuestion(objRs.getString("admin_fp_question"));
				objAdmin.setAdminForgotPasswordAnswer(objRs.getString("admin_fp_answer"));
				objAdmin.setAdminCreatedAt(objRs.getDate("admin_created_at"));

			}
			if (!bRecordFound) 
			{
				g_objLogger.warn("No admin record found for AdminId: " + pAdminId);
			}
		} 
		catch (SQLException e) 
		{
			g_objLogger.error("SQLException in getAdmin for AdminId: " + pAdminId, e);
		}
		catch (Exception e) 
		{
			g_objLogger.error("Unexpected Exception in addAdmin for AdminId: " + e);
		}
		finally
		{
			try
			{
				if (objRs != null)
				{
					objRs.close();
				}

				if (objPs != null)
				{
					objPs.close();
				}

				if (objDbConnection != null)
				{
					objDbConnection.close();
				}
			}
			catch (SQLException e)
			{
				g_objLogger.error("Error while closing DB resources in getAdmin", e);
			}
		}
		return objAdmin;
	}
	
	
	/**
	 * Retrieves admin security question and details using email.
	 *
	 * @param pEmail Admin email address
	 * @return Admin object containing forgot password details
	 */
	public Admin getAdminByEmail(String pEmail) 
	{
		Connection objDbConnection 	= null;
		PreparedStatement objPs 	= null;
		ResultSet objRs 			= null;
		Admin objAdmin 				= new Admin();
	    
	    try
	    {
	    	objDbConnection 	= DBConnection.getDBConnection();
	    	objPs 				= objDbConnection.prepareStatement(g_sGET_ADMIN_QUESTION_BY_EMAIL);
	        objPs.setString(1, pEmail);
	        objRs = objPs.executeQuery();
	        if (objRs.next()) 
	        {
	            objAdmin.setAdminId(objRs.getString("admin_id"));
	            objAdmin.setAdminForgotPasswordQuestion(objRs.getString("admin_fp_question"));
	            objAdmin.setAdminForgotPasswordAnswer(objRs.getString("admin_fp_answer"));
	            
	        }
	    } 
	    catch (SQLException e) 
	    {
	        g_objLogger.error("Error in getAdminByEmail", e);
	    }
	    catch (Exception e) 
		{
			g_objLogger.error("Unexpected Exception in addAdmin for AdminId: " + e);
		}
	    finally
	    {
	    	try
	    	{
	    		if (objRs != null)
	    		{
	    			objRs.close();
	    		}

	    		if (objPs != null)
	    		{
	    			objPs.close();
	    		}

	    		if (objDbConnection != null)
	    		{
	    			objDbConnection.close();
	    		}
	    	}
	    	catch (SQLException e)
	    	{
	    		g_objLogger.error("Error while closing DB resources in getAdminByEmail", e);
	    	}
	    }
	    return objAdmin;
	}

	
	/**
	 * Validates admin login credentials.
	 *
	 * @param pAdminId Admin ID
	 * @param pAdminPassword Admin password
	 * @return true if credentials are valid, otherwise false
	 */
	public boolean validateAdmin(String pAdminId, String pAdminPassword) 
	{
		Connection objDbConnection 	= null;
		boolean bReturnFlag 		= false;
		try 
		{
			objDbConnection 	= DBConnection.getDBConnection();
			g_objLogger.info("Validating credentials for AdminId: " + pAdminId);
			PreparedStatement objPs = objDbConnection.prepareStatement(g_sVALIDATE_ADMIN_QUERY);
			objPs.setString(1, pAdminId);
			byte[] bEncryptedPassword = PasswordEncryption.encrypt(pAdminPassword);
			objPs.setBytes(2, bEncryptedPassword);
			ResultSet objRs = objPs.executeQuery();
			if (objRs.next()) 
			{
				g_objLogger.info("Validation success for AdminId: " + pAdminId);
				bReturnFlag = true;
			}
			else 
			{
				g_objLogger.info("Validation failed for AdminId: " + pAdminId);
			}
		} 
		catch (Exception e) 
		{
			g_objLogger.error("DAO: Exception in validateAdmin for AdminId: " + pAdminId, e);
		}
		
		return bReturnFlag;
	}
	
	
	/**
	 * Updates existing admin profile details.
	 *
	 * @param objAdmin Admin object containing updated information
	 * @return true if update successful, otherwise false
	 */
	public boolean updateAdmin(Admin objAdmin) 
	{
		Connection objDbConnection 	= null;
		PreparedStatement objPs	 	= null;
		ResultSet objRs 			= null;

		boolean bReturnFlag = false;
		
		try 
		{
			objDbConnection 	= DBConnection.getDBConnection();
			g_objLogger.info("Executing updateAdmin for AdminId: " + objAdmin.getAdminId());
			objPs = objDbConnection.prepareStatement(g_sUPDATE_ADMIN_QUERY);
			objPs.setString(1, objAdmin.getAdminFirstName());
			objPs.setString(2, objAdmin.getAdminMiddleName());
			objPs.setString(3, objAdmin.getAdminLastName());
			objPs.setString(4, objAdmin.getAdminEmail());
			objPs.setLong(5, objAdmin.getAdminContact());
			objPs.setString(6, objAdmin.getAdminAddress());
			objPs.setString(7, objAdmin.getAdminGender());
			objPs.setDate(8, objAdmin.getAdminDob());
			objPs.setString(9, objAdmin.getAdminForgotPasswordQuestion());
			objPs.setString(10, objAdmin.getAdminForgotPasswordAnswer());
			objPs.setString(11, objAdmin.getAdminId());

			objRs = objPs.executeQuery();

			if (objRs.next()) 
			{
				int result = objRs.getInt(1);
				if (result == 1) 
				{
					g_objLogger.info("Update successful for AdminId: " + objAdmin.getAdminId());
					bReturnFlag = true;
				}
			}
		} 
		catch (SQLException e) 
		{
			g_objLogger.error("SQLException in updateAdmin for AdminId: " + objAdmin.getAdminId(), e);
		}
		catch (Exception e) 
		{
			g_objLogger.error("Unexpected Exception in addAdmin for AdminId: " + e);
		}
		finally
		{
			try
			{
				if (objRs != null)
				{
					objRs.close();
				}

				if (objPs != null)
				{
					objPs.close();
				}

				if (objDbConnection != null)
				{
					objDbConnection.close();
				}
			}
			catch (SQLException e)
			{
				g_objLogger.error("Error while closing DB resources in validateAdmin", e);
			}
		}

		return bReturnFlag;
	}

	
	/**
	 * Checks whether admin ID or email already exists in database.
	 *
	 * @param adminId Admin ID to validate
	 * @param adminEmail Admin email to validate
	 * @param throwException Determines whether custom exceptions should be thrown
	 * @return true if admin already exists, otherwise false
	 * @throws AdminIdExistsException if admin ID already exists
	 * @throws AdminEmailExistsException if admin email already exists
	 */
	public boolean checkAdmin(String adminId, String adminEmail, boolean throwException) throws AdminIdExistsException, AdminEmailExistsException 
	{
		Connection objDbConnection 	= null;
		PreparedStatement objPs 	= null;
		ResultSet objRs 			= null;
		try 
		{
			objDbConnection 	= DBConnection.getDBConnection();
			g_objLogger.debug("Checking existence for ID: " + adminId + " OR Email: " + adminEmail);
			objPs = objDbConnection.prepareStatement(g_sCHECK_ADMIN_BY_EMAIL_ID_QUERY);
			objPs.setString(1, adminId);
			objPs.setString(2, adminId);
			objPs.setString(3, adminEmail);
			objPs.setString(4, adminEmail);

			objRs 			= objPs.executeQuery();
			boolean exists 	= false;
			while (objRs.next()) {
				String dbId 	= objRs.getString("admin_id");
				String dbEmail 	= objRs.getString("admin_email");

				if (adminId != null && adminId.equalsIgnoreCase(dbId)) 
				{
					if (throwException) 
					{
						g_objLogger.warn("Conflict found - AdminId " + adminId + " already exists. Throwing exception.");
						throw new AdminIdExistsException("Admin Id already exists");
					}
					exists = true;
				}

				if (adminEmail != null && adminEmail.equalsIgnoreCase(dbEmail)) 
				{
					if (throwException) 
					{
						g_objLogger.warn("Conflict found - Admin Email " + adminEmail + " already exists. Throwing exception.");
						throw new AdminEmailExistsException("Admin Email already exists");
					}
					exists = true;
				}
			}

			return exists;
		} 
		catch (SQLException e) 
		{
			g_objLogger.error("SQLException in checkAdmin", e);
		}
		catch (Exception e) 
		{
			g_objLogger.error("Unexpected Exception in addAdmin for AdminId: " + e);
		}
		finally
		{
			try
			{
				if (objRs != null)
				{
					objRs.close();
				}

				if (objPs != null)
				{
					objPs.close();
				}

				if (objDbConnection != null)
				{
					objDbConnection.close();
				}
			}
			catch (SQLException e)
			{
				g_objLogger.error("Error while closing DB resources in checkAdmin", e);
			}
		}

		return false;
	}

	
	/**
	 * Updates admin password using admin ID.
	 *
	 * @param pAdminId Admin ID
	 * @param pNewPassword New password to be updated
	 * @return true if password updated successfully, otherwise false
	 */
	public boolean updatePassword(String pAdminId, String pNewPassword) 
	{
		Connection objDbConnection 	= null;
		PreparedStatement objPs 	= null;
		
		try 
		{
			objDbConnection 	= DBConnection.getDBConnection();
			g_objLogger.info("Executing updatePassword for AdminId: " + pAdminId);
			objPs = objDbConnection.prepareStatement(g_sUPDATE_ADMIN_PASSWORD_QUERY);
			objPs.setBytes(1, PasswordEncryption.encrypt(pNewPassword));
			objPs.setString(2, pAdminId);
			int rowsAffected = objPs.executeUpdate();

			if (rowsAffected > 0) 
			{
				g_objLogger.info("Password updated successfully for AdminId: " + pAdminId);
				return true;
			}
			g_objLogger.warn("Password update failed (no rows affected) for AdminId: " + pAdminId);
		} 
		catch (SQLException e) 
		{
			g_objLogger.error("SQLException in updatePassword for AdminId: " + pAdminId, e);
		} 
		catch (Exception e) 
		{
			g_objLogger.error("Unexpected Exception in updatePassword for AdminId: " + pAdminId, e);
		}
		finally
		{
			try
			{
				if (objPs != null)
				{
					objPs.close();
				}

				if (objDbConnection != null)
				{
					objDbConnection.close();
				}
			}
			catch (SQLException e)
			{
				g_objLogger.error("Error while closing resources in updatePassword", e);
			}
		}
		return false;
	}


	/**
	 * Resets admin password using registered email address.
	 *
	 * @param pNewPassword New password to be updated
	 * @param pEmail Registered admin email
	 * @return true if password reset successful, otherwise false
	 */
	public boolean resetPassword(String pNewPassword, String pEmail) 
	{
		Connection objDbConnection = null;
		PreparedStatement objPs = null;

		boolean bIsUpdated = false;
        try 
        {
        	objDbConnection 	= DBConnection.getDBConnection();
            objPs = objDbConnection.prepareStatement(g_sRESET_ADMIN_PASSWORD_QUERY);
            objPs.setBytes(1, PasswordEncryption.encrypt(pNewPassword));
            objPs.setString(2, pEmail);
            
            int iRowsAffected = objPs.executeUpdate();
            
            if (iRowsAffected > 0) 
            {
                bIsUpdated = true;
                g_objLogger.info("Password successfully reset for Email: " + pEmail);
            } 
            else 
            {
                g_objLogger.warn("No admin found with Email: " + pEmail + ". Password not reset.");
            }
            
        } 
        catch (SQLException e) 
        {
            g_objLogger.error("SQL Exception while resetting password for: " + pEmail, e);
        } 
        catch (Exception e) 
        {
            g_objLogger.error("Unexpected error during password reset", e);
        }
        finally
    	{
    		try
    		{
    			if (objPs != null)
    			{
    				objPs.close();
    			}

    			if (objDbConnection != null)
    			{
    				objDbConnection.close();
    			}
    		}
    		catch (SQLException e)
    		{
    			g_objLogger.error("Error while closing resources in resetPassword", e);
    		}
    	}
        
        return bIsUpdated;
    }
}