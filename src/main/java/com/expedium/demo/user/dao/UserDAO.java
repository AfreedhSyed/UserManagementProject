/******
File Header : UserDAO.java
Description : DAO class for handling database operations related to User management such as add, update, search, delete, pagination, and validation.
Author      : Afreedh Syed
Created On  : March 03, 2026

Maintenance History :
Initial Version

Copyright   : iTech Workshop Private Limited 2001-2026
All rights reserved.
***********************/
package com.expedium.demo.user.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.sql.Date;

import org.apache.log4j.Logger;

import com.expedium.demo.masterdb.DBConnection;
import com.expedium.demo.user.model.SearchFilter;
import com.expedium.demo.user.model.User;

public class UserDAO {
	private static final Logger g_objLogger = Logger.getLogger(UserDAO.class);
	
	
	// Stored Procedures
	private static final String g_sINSERT_USER_QUERY 						= "SELECT add_user_sp(?, ?, ?, ?, ?, ?, ?, ?, ?)";
	private static final String g_sSEARCH_USERS_WITH_PAGINATION 			= "SELECT * FROM search_users_sp(?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
	private static final String g_sSEARCH_USERS_COUNT 						= "SELECT get_user_count_sp(?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
	private static final String g_sUPDATE_USER_QUERY 						= "SELECT update_user_details_sp(?, ?, ?, ?, ?, ?, ?, ?, ?)";
	
	// Direct Queries
	private static final String g_sSELECT_USER_QUERY 						= "SELECT * FROM tbl_user WHERE user_email=?;";
	private static final String g_sSELECT_USER_BY_EMAIL_PHONE_NUM_QUERY 	= "SELECT * FROM tbl_user WHERE user_email=? OR user_phone_number=?;";
	private static final String g_sDELETE_USER_QUERY 						= "DELETE FROM tbl_user WHERE user_key IN (";
	private static final String g_sSELECT_USERS_BASE 						= "SELECT * FROM tbl_user WHERE created_by = ?";
	private static final String g_sSELECT_COUNT_OF_USERS 					= "SELECT COUNT(*) FROM tbl_user WHERE created_by = ?";
	private static final String g_sCHECK_USER_BY_EMAIL_QUERY 				= "SELECT EXISTS (SELECT 1 FROM tbl_user WHERE user_email = ?)";

	
	/**
	 * Checks whether a user with the given email already exists in the database.
	 *
	 * @param email User email to validate
	 * @return true if email already exists, otherwise false
	 */
	public boolean checkUserByEmail(String email) 
	{
		Connection objDbConnection 	= null;
		PreparedStatement objPs 	= null;
		ResultSet objRs 			= null;

		g_objLogger.info("Checking if user email exists: " + email);
		try 
		{
			objDbConnection = DBConnection.getDBConnection();
			objPs 			= objDbConnection.prepareStatement(g_sCHECK_USER_BY_EMAIL_QUERY);
			objPs.setString(1, email);
			g_objLogger.debug("Executing query: " + g_sCHECK_USER_BY_EMAIL_QUERY);
			objRs 	= objPs.executeQuery();

			if (objRs.next()) 
			{
				boolean exists = objRs.getBoolean(1);
				g_objLogger.info("Email exists check result for " + email + ": " + exists);
				return exists;
			}
		} 
		catch (Exception e) 
		{
			g_objLogger.error("Error in checkUserByEmail for email: " + email, e);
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
				g_objLogger.error("Error while closing DB resources in checkUserByEmail", e);
			}
		}
		return false;
	}

	
	/**
	 * Adds a new user record to the database using the provided user details and admin ID.
	 *
	 * @param pUser User object containing user details
	 * @param pAdminId Admin ID who created the user
	 * @return true if user added successfully, otherwise false
	 */
	public boolean addUser(User pUser, String pAdminId) 
	{
		Connection objDbConnection 	= null;
		PreparedStatement objPs 	= null;
		ResultSet objRs 			= null;
		
		g_objLogger.info("Adding new user with email: " + pUser.getUserEmail() + " created by Admin: " + pAdminId);
		try 
		{
			objDbConnection = DBConnection.getDBConnection();
			objPs 			= objDbConnection.prepareStatement(g_sINSERT_USER_QUERY);
			objPs.setString(1, pUser.getUserFirstName());
			objPs.setString(2, pUser.getUserMiddleName());
			objPs.setString(3, pUser.getUserLastName());
			objPs.setString(4, pUser.getUserEmail());
			objPs.setLong(5, pUser.getUserPhoneNumber());
			objPs.setString(6, pUser.getUserGender());

			if (pUser.getUserDob() != null) 
			{
				objPs.setDate(7, pUser.getUserDob());
			} 
			else 
			{
				objPs.setNull(7, java.sql.Types.DATE);
			}
			objPs.setString(8, pUser.getUserAddress());
			objPs.setString(9, pAdminId);

			g_objLogger.debug("Executing Stored Procedure: add_user_sp for " + pUser.getUserEmail());
			objRs = objPs.executeQuery();

			if (objRs.next()) 
			{
				boolean isAdded = objRs.getBoolean(1);
				g_objLogger.info("User addition status for " + pUser.getUserEmail() + ": " + isAdded);
				return isAdded;
			}
		} 
		catch (SQLException e) 
		{
			g_objLogger.error("SQL Error while adding user: " + pUser.getUserEmail(), e);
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
				g_objLogger.error("Error while closing resources in addUser", e);
			}
		}
		return false;
	}

	
	/**
	 * Checks whether a user exists with the given email or phone number.
	 *
	 * @param pUserEmail User email to validate
	 * @param pUserPhoneNumber User phone number to validate
	 * @return true if matching user exists, otherwise false
	 */
	public boolean checkUserByEmailPhoneNum(String pUserEmail, Long pUserPhoneNumber) 
	{
		Connection objDbConnection 	= null;
		PreparedStatement objPs 	= null;
		ResultSet objRs 			= null;
		
		g_objLogger.info("Checking user by Email: " + pUserEmail + " or Phone: " + pUserPhoneNumber);
		try 
		{
			objDbConnection = DBConnection.getDBConnection();
			objPs 			= objDbConnection.prepareStatement(g_sSELECT_USER_BY_EMAIL_PHONE_NUM_QUERY);
			objPs.setString(1, pUserEmail);
			objPs.setLong(2, pUserPhoneNumber);
			g_objLogger.debug("Executing query: " + g_sSELECT_USER_BY_EMAIL_PHONE_NUM_QUERY);
			objRs 	= objPs.executeQuery();
			if (objRs.next()) 
			{
				g_objLogger.info("User match found for Email/Phone provided.");
				return true;
			} 
			else 
			{
				g_objLogger.info("No user found with provided Email/Phone.");
				return false;
			}
		} 
		catch (Exception e) 
		{
			g_objLogger.error("Error in checkUserByEmailPhoneNum", e);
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
				g_objLogger.error("Error while closing resources in checkUserByEmailPhoneNum", e);
			}
		}

		return false;
	}

	
	/**
	 * Maps frontend sorting field names to corresponding database column names.
	 *
	 * @param pFrontendName Frontend sorting field name
	 * @return Corresponding database column name
	 */
	private String getDbColumnName(String pFrontendName) 
	{
		if (pFrontendName == null || pFrontendName.trim().isEmpty()) 
		{
			return "user_key";
		}

		switch (pFrontendName) 
		{
			case "userFirstName":
				return "user_first_name";
			case "userLastName":
				return "user_last_name";
			case "userEmail":
				return "user_email";
			case "userDob":
				return "user_dob";
			default:
				return "user_key";
		}
	}

	
	/**
	 * Fetches paginated and sorted user records created by the specified admin.
	 *
	 * @param pAdminId Admin ID for filtering users
	 * @param pPage Current page number
	 * @param pPageSize Number of records per page
	 * @param pSortBy Sorting field name
	 * @param pSortOrder Sorting order (ASC/DESC)
	 * @return List of paginated user records
	 */
	public List<User> getUsersWithPagination(String pAdminId, int pPage, int pPageSize, String pSortBy, String pSortOrder) 
	{
		Connection objDbConnection 	= null;
		PreparedStatement objPs 	= null;
		ResultSet objRs 			= null;
		
		g_objLogger.info("Fetching paginated users for AdminId: " + pAdminId + " (Page: " + pPage + ")");
		List<User> lsUsers 	= new ArrayList<>();
		int iOffSet 		 	= (pPage - 1) * pPageSize;
		String dbColumn 	= getDbColumnName(pSortBy);
		String direction 	= ("DESC".equalsIgnoreCase(pSortOrder)) ? "DESC" : "ASC";
		String finalQuery 	= g_sSELECT_USERS_BASE + " ORDER BY " + dbColumn + " " + direction + " LIMIT ? OFFSET ?";

		try 
		{
			objDbConnection = DBConnection.getDBConnection();
			objPs 			= objDbConnection.prepareStatement(finalQuery);
			objPs.setString(1, pAdminId);
			objPs.setInt(2, pPageSize);
			objPs.setInt(3, iOffSet);

			g_objLogger.debug("Executing Paginated Query: " + finalQuery);
			objRs = objPs.executeQuery();
			while (objRs.next()) 
			{
				User objUser = new User();
				objUser.setUserKey(objRs.getInt("user_key"));
				objUser.setUserFirstName(objRs.getString("user_first_name"));
				objUser.setUserMiddleName(objRs.getString("user_middle_name"));
				objUser.setUserLastName(objRs.getString("user_last_name"));
				objUser.setUserEmail(objRs.getString("user_email"));
				objUser.setUserPhoneNumber(objRs.getLong("user_phone_number"));
				objUser.setUserGender(objRs.getString("user_gender"));

				if (objRs.getDate("user_dob") != null) 
				{
					objUser.setUserDob(objRs.getDate("user_dob"));
				}

				objUser.setUserAddress(objRs.getString("user_address"));
				lsUsers.add(objUser);
			}
			g_objLogger.info("Successfully retrieved " + lsUsers.size() + " users for AdminId: " + pAdminId);
		} 
		catch (Exception e) 
		{
			g_objLogger.error("Error in getUsersWithPagination for AdminId: " + pAdminId, e);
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
				g_objLogger.error("Error while closing resources in getUsersWithPagination", e);
			}
		}
		return lsUsers;
	}

	
	/**
	 * Retrieves the total number of users created by the specified admin.
	 *
	 * @param pAdminId Admin ID for filtering users
	 * @return Total user count
	 */
	public int getTotalUserCount(String pAdminId) 
	{
		Connection objDbConnection 	= null;
		PreparedStatement objPs 	= null;
		ResultSet objRs 			= null;
		g_objLogger.info("Getting total user count for AdminId: " + pAdminId);
		int iCount = 0;
		try 
		{
			objDbConnection = DBConnection.getDBConnection();
			objPs 			= objDbConnection.prepareStatement(g_sSELECT_COUNT_OF_USERS);
			objPs.setString(1, pAdminId);
			objRs = objPs.executeQuery();
			if (objRs.next()) 
			{
				iCount = objRs.getInt(1);
			}
			g_objLogger.info("Total user count for AdminId " + pAdminId + ": " + iCount);
		} 
		catch (Exception e) 
		{
			g_objLogger.error("Error in getTotalUserCount for AdminId: " + pAdminId, e);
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
				g_objLogger.error("Error while closing resources in getTotalUserCount", e);
			}
		}
		return iCount;
	}

	
	/**
	 * Fetches filtered, sorted, and paginated user records based on the provided search criteria.
	 *
	 * @param pSearchFilter Object containing search, sorting, and pagination details
	 * @return List of matching user records
	 */
	public List<User> searchUsers(SearchFilter pSearchFilter)
	{
	    Connection objDbConnection	= null;
	    PreparedStatement objPs 	= null;
	    ResultSet objRs 			= null;

	    g_objLogger.info("Performing advanced search for AdminId: " + pSearchFilter.getAdminId());

	    List<User> lsUsers 	= new ArrayList<>();
	    int iOffSet 		= (pSearchFilter.getPage() - 1) * pSearchFilter.getPageSize();
	    String dbColumn 	= getDbColumnName(pSearchFilter.getSortBy());
	    String direction 	= (pSearchFilter.getSortOrder() != null && pSearchFilter.getSortOrder().equalsIgnoreCase("DESC")) ? "DESC" : "ASC";

	    try
	    {
	        objDbConnection = DBConnection.getDBConnection();
	        objPs = objDbConnection.prepareStatement(g_sSEARCH_USERS_WITH_PAGINATION);
	        objPs.setString(1, pSearchFilter.getAdminId());
	        objPs.setString(2, pSearchFilter.getFirstName());
	        objPs.setString(3, pSearchFilter.getFirstNameCondition());
	        objPs.setString(4, pSearchFilter.getLastName());
	        objPs.setString(5, pSearchFilter.getLastNameCondition());
	        objPs.setString(6, pSearchFilter.getEmail());
	        objPs.setString(7, pSearchFilter.getEmailCondition());
	        objPs.setString(8, pSearchFilter.getContact());
	        objPs.setString(9, pSearchFilter.getContactCondition());
	        objPs.setString(10, pSearchFilter.getAddress());
	        objPs.setString(11, pSearchFilter.getAddressCondition());
	        objPs.setString(12, pSearchFilter.getGender());
	        objPs.setInt(13, pSearchFilter.getPageSize());
	        objPs.setInt(14, iOffSet);
	        objPs.setString(15, dbColumn);
	        objPs.setString(16, direction);

	        objRs = objPs.executeQuery();

	        while (objRs.next())
	        {
	            User objUser = new User();
	            objUser.setUserKey(objRs.getInt("user_key"));
	            objUser.setUserFirstName(objRs.getString("user_first_name"));
	            objUser.setUserMiddleName(objRs.getString("user_middle_name"));
	            objUser.setUserLastName(objRs.getString("user_last_name"));
	            objUser.setUserEmail(objRs.getString("user_email"));
	            objUser.setUserPhoneNumber(objRs.getLong("user_phone_number"));
	            objUser.setUserGender(objRs.getString("user_gender"));

	            if (objRs.getDate("user_dob") != null)
	            {
	                objUser.setUserDob(objRs.getDate("user_dob"));
	            }

	            objUser.setUserAddress(objRs.getString("user_address"));
	            lsUsers.add(objUser);
	        }

	        g_objLogger.info("Search completed. Found " + lsUsers.size() + " users.");
	    }
	    catch (Exception e)
	    {
	        g_objLogger.error("Error in searchUsers for AdminId: " + pSearchFilter.getAdminId(), e);
	    }
	    finally
	    {
	        try
	        {
	            if (objRs != null) objRs.close();
	            if (objPs != null) objPs.close();
	            if (objDbConnection != null) objDbConnection.close();
	        }
	        catch (SQLException e)
	        {
	            g_objLogger.error("Error while closing resources in searchUsers", e);
	        }
	    }

	    return lsUsers;
	}

	
	/**
	 * Retrieves the total count of users matching the provided search filters.
	 *
	 * @param pSearchFilter Object containing search filter details
	 * @return Total count of matching users
	 */
	public int getSearchUserCount(SearchFilter pSearchFilter)
	{
	    Connection objDbConnection 	= null;
	    PreparedStatement objPs 	= null;
	    ResultSet objRs 			= null;

	    g_objLogger.info("Fetching search count for AdminId: " + pSearchFilter.getAdminId());

	    try
	    {
	        objDbConnection = DBConnection.getDBConnection();
	        objPs 	= objDbConnection.prepareStatement(g_sSEARCH_USERS_COUNT);

	        objPs.setString(1, pSearchFilter.getAdminId());
	        objPs.setString(2, pSearchFilter.getFirstName());
	        objPs.setString(3, pSearchFilter.getFirstNameCondition());
	        objPs.setString(4, pSearchFilter.getLastName());
	        objPs.setString(5, pSearchFilter.getLastNameCondition());
	        objPs.setString(6, pSearchFilter.getEmail());
	        objPs.setString(7, pSearchFilter.getEmailCondition());
	        objPs.setString(8, pSearchFilter.getContact());
	        objPs.setString(9, pSearchFilter.getContactCondition());
	        objPs.setString(10, pSearchFilter.getGender());
	        objPs.setString(11, pSearchFilter.getAddress());
	        objPs.setString(12, pSearchFilter.getAddressCondition());

	        g_objLogger.debug("Executing Stored Procedure: get_user_count_sp");

	        objRs = objPs.executeQuery();

	        if (objRs.next())
	        {
	            int iCount = objRs.getInt(1);
	            g_objLogger.info("Search count result: " + iCount);
	            return iCount;
	        }
	    }
	    catch (SQLException e)
	    {
	        g_objLogger.error("Error in getSearchUserCount for AdminId: " + pSearchFilter.getAdminId(), e);
	    }
	    finally
	    {
	        try
	        {
	            if (objRs != null) objRs.close();
	            if (objPs != null) objPs.close();
	            if (objDbConnection != null) objDbConnection.close();
	        }
	        catch (SQLException e)
	        {
	            g_objLogger.error("Error while closing resources in getSearchUserCount", e);
	        }
	    }

	    return 0;
	}

	
	/**
	 * Fetches complete user details using the provided email address.
	 *
	 * @param pUserEmail User email for fetching details
	 * @return User object containing complete user information
	 */
	public User showUserDetails(String pUserEmail) 
	{
		Connection objDbConnection 	= null;
		PreparedStatement objPs 	= null;
		ResultSet objRs	 			= null;
		
		g_objLogger.info("Fetching full details for user email: " + pUserEmail);
		try 
		{
			objDbConnection = DBConnection.getDBConnection();
			objPs 			= objDbConnection.prepareStatement(g_sSELECT_USER_QUERY);
			objPs.setString(1, pUserEmail);
			g_objLogger.debug("Executing query: " + g_sSELECT_USER_QUERY);
			objRs 			= objPs.executeQuery();
			User objUser 	= new User();
			while (objRs.next()) 
			{
				objUser.setUserKey(objRs.getInt("user_key"));
				objUser.setUserFirstName(objRs.getString("user_first_name"));
				objUser.setUserMiddleName(objRs.getString("user_middle_name"));
				objUser.setUserLastName(objRs.getString("user_last_name"));
				objUser.setUserEmail(objRs.getString("user_email"));
				objUser.setUserPhoneNumber(objRs.getLong("user_phone_number"));
				objUser.setUserGender(objRs.getString("user_gender"));
				if(objRs.getDate("user_dob") != null) 
				{
					objUser.setUserDob(objRs.getDate("user_dob"));
				}
				objUser.setUserAddress(objRs.getString("user_address"));
			}
			g_objLogger.info("User details retrieved successfully for: " + pUserEmail);
			return objUser;
		} 
		catch (SQLException e) 
		{
			g_objLogger.error("Error in showUserDetails for email: " + pUserEmail, e);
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

				if (objDbConnection != null && !objDbConnection.isClosed()) 
				{
					objDbConnection.close();
				}
			} 
			catch (SQLException e) 
			{
				g_objLogger.error("Error while closing resources", e);
			}
		}
		return null;
	}

	
	/**
	 * Updates the user details for the specified user key.
	 *
	 * @param pUserKey Unique key of the user
	 * @param objUser User object containing updated details
	 * @return true if update successful, otherwise false
	 */
	public boolean updateUserDetails(int pUserKey, User objUser)
	{
		Connection objDbConnection 	= null;
		PreparedStatement objPs 	= null;
		ResultSet objRs 			= null;
		
		g_objLogger.info("Updating user details for UserKey: " + pUserKey);
		try 
		{
			objDbConnection = DBConnection.getDBConnection();
			objPs = objDbConnection.prepareStatement(g_sUPDATE_USER_QUERY);
			objPs.setInt(1, pUserKey);
			objPs.setString(2, objUser.getUserFirstName());
			objPs.setString(3, objUser.getUserMiddleName());
			objPs.setString(4, objUser.getUserLastName());
			objPs.setString(5, objUser.getUserEmail());
			objPs.setLong(6, objUser.getUserPhoneNumber());
			objPs.setString(7, objUser.getUserGender());
			
			if (objUser.getUserDob() != null) {
				objPs.setDate(8, objUser.getUserDob());
			} else {
				objPs.setNull(8, java.sql.Types.DATE);
			}
			
			objPs.setString(9, objUser.getUserAddress());

			g_objLogger.debug("Executing Stored Procedure: update_user_details_sp for UserKey: " + pUserKey);
			objRs = objPs.executeQuery();
			if (objRs.next()) 
			{
				boolean isUpdated = objRs.getBoolean(1);
				g_objLogger.info("Update status for UserKey " + pUserKey + ": " + isUpdated);
				return isUpdated;
			}
		} 
		catch (SQLException e) 
		{
			g_objLogger.error("Error in updateUserDetails for UserKey: " + pUserKey, e);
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

				if (objDbConnection != null && !objDbConnection.isClosed()) 
				{
					objDbConnection.close();
				}
			} 
			catch (SQLException e) 
			{
				g_objLogger.error("Error while closing resources", e);
			}
		}
		return false;
	}

	/**
	 * Deletes one or more users from the database using the provided user keys.
	 *
	 * @param pUserKeys List of user keys to delete
	 * @return true if deletion successful, otherwise false
	 */
	public boolean deleteUsers(List<Integer> pUserKeys)
	{
		Connection objDbConnection 	= null;
		PreparedStatement objPs 	= null;

		if (pUserKeys == null || pUserKeys.isEmpty())
		{
			return false;
		}

		try
		{
			objDbConnection = DBConnection.getDBConnection();
			StringBuilder objSql = new StringBuilder(g_sDELETE_USER_QUERY);

			for (int i = 0; i < pUserKeys.size(); i++)
			{
				objSql.append("?");
				if (i < pUserKeys.size() - 1)
				{
					objSql.append(",");
				}
			}

			objSql.append(")");
			objPs = objDbConnection.prepareStatement(objSql.toString());

			for (int i = 0; i < pUserKeys.size(); i++)
			{
				objPs.setInt(i + 1, pUserKeys.get(i));
			}

			int rowsAffected = objPs.executeUpdate();

			g_objLogger.info("Deleted rows count: " + rowsAffected);

			return rowsAffected > 0;
		}
		catch (Exception e)
		{
			g_objLogger.error("Error while deleting users", e);
		}
		finally
		{
			try
			{
				if (objPs != null)
				{
					objPs.close();
				}

				if (objDbConnection != null && !objDbConnection.isClosed())
				{
					objDbConnection.close();
				}
			}
			catch (SQLException e)
			{
				g_objLogger.error("Error while closing resources", e);
			}
		}

		return false;
	}
}