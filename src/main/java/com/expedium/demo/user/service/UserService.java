/******
File Header : UserService.java
Description : Service layer for handling user management operations including add, update,
              delete, pagination, search, and user detail retrieval.
Author      : Afreedh Syed
Created On  : May 2026
Maintenance History : Added pagination, advanced search, bulk delete,
                      and validation handling improvements.
Copyright   : iTech Workshop Private Limited 2001-2026
All rights reserved.
*******/
package com.expedium.demo.user.service;

import java.util.List;
import org.apache.log4j.Logger;

import com.expedium.demo.admin.service.AdminService;
import com.expedium.demo.user.dao.UserDAO;
import com.expedium.demo.user.model.SearchFilter;
import com.expedium.demo.user.model.User;

public class UserService 
{
	private static final Logger g_objLogger = Logger.getLogger(UserService.class);

	
	/**
	 * Adds a new user after validating admin existence and duplicate user details.
	 *
	 * @param pUser User object containing user details
	 * @param pAdminId Admin ID creating the user
	 * @return true if user added successfully, otherwise false
	 */
	public boolean addUser(User pUser, String pAdminId) 
	{
		g_objLogger.info("Request to add user for email: " + pUser.getUserEmail() + " by Admin: " + pAdminId);
		AdminService objAdminService 	= new AdminService();
		UserDAO objUserDao 				= new UserDAO();

		g_objLogger.debug("Validating Admin existence for ID: " + pAdminId);
		if (objAdminService.getAdmin(pAdminId) != null) 
		{
			g_objLogger.debug("Checking if email " + pUser.getUserEmail() + " is already used by an Admin");
			if (objAdminService.checkAdminByEmail(pUser.getUserEmail())) 
			{
				g_objLogger.warn("AddUser Failed: Email " + pUser.getUserEmail() + " is already registered as an Admin");
				throw new RuntimeException("EMAIL_USED_BY_ADMIN");
			}

			g_objLogger.debug("Checking if user already exists with Email or Phone Number");
			if (!objUserDao.checkUserByEmailPhoneNum(pUser.getUserEmail(), pUser.getUserPhoneNumber())) 
			{
				boolean result = objUserDao.addUser(pUser, pAdminId);
				g_objLogger.info("addUser result for " + pUser.getUserEmail() + " is: " + result);
				return result;
			} 
			else 
			{
				g_objLogger.warn("AddUser Failed: User already exists with email: " + pUser.getUserEmail() + " or phone: " + pUser.getUserPhoneNumber());
				return false;
			}
		} 
		else 
		{
			g_objLogger.error("AddUser Failed: Admin ID " + pAdminId + " not found");
			return false;
		}
	}

	
	/**
	 * Fetches paginated and sorted user records for the specified admin.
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
		g_objLogger.info("Fetching paginated users for Admin: " + pAdminId + " (Page: " + pPage + ")");
		UserDAO objUserDao = new UserDAO();
		return objUserDao.getUsersWithPagination(pAdminId, pPage, pPageSize, pSortBy, pSortOrder);
	}

	/**
	 * Retrieves the total number of users created by the specified admin.
	 *
	 * @param pAdminId Admin ID for filtering users
	 * @return Total user count
	 */
	public int getTotalUserCount(String pAdminId) 
	{
		g_objLogger.info("Request for total user count for Admin: " + pAdminId);
		UserDAO objUserDao = new UserDAO();
		return objUserDao.getTotalUserCount(pAdminId);
	}
	
	
	/**
	 * Fetches complete user details using the provided email address.
	 *
	 * @param pUserEmail User email for fetching details
	 * @return User object containing complete user information
	 */
	public User showUserDetails(String pUserEmail) 
	{
		g_objLogger.info("Requesting details for user email: " + pUserEmail);
		UserDAO objUserDao = new UserDAO();
		return objUserDao.showUserDetails(pUserEmail);
	}

	
	/**
	 * Retrieves the total count of users matching the provided search filters.
	 *
	 * @param pSearchFilter Object containing search filter details
	 * @return Total count of matching users
	 */
	public int getSearchUserCount(SearchFilter pSearchFilter)
	{
	    g_objLogger.info("Requesting search user count for Admin: " + pSearchFilter.getAdminId());
	    UserDAO objUserDao = new UserDAO();
	    return objUserDao.getSearchUserCount(pSearchFilter);
	}

	/**
	 * Fetches filtered, sorted, and paginated user records based on the provided search criteria.
	 *
	 * @param pSearchFilter Object containing search, sorting, and pagination details
	 * @return List of matching user records
	 */
	public List<User> searchUsersByPagination(SearchFilter pSearchFilter)
	{
	    g_objLogger.info("Executing paginated search for Admin: " + pSearchFilter.getAdminId());
	    UserDAO objUserDao = new UserDAO();
	    return objUserDao.searchUsers(pSearchFilter);
	}

	/**
	 * Updates the user details for the specified user key.
	 *
	 * @param pUserKey Unique key of the user
	 * @param pUser User object containing updated details
	 * @return true if update successful, otherwise false
	 */
	public boolean updateUserDetails(int pUserKey, User pUser) 
	{
		g_objLogger.info("Request to update details for UserKey: " + pUserKey);
		UserDAO objUserDao 	= new UserDAO();
		boolean result 		= objUserDao.updateUserDetails(pUserKey, pUser);
		g_objLogger.info("updateUserDetails result for UserKey " + pUserKey + ": " + result);
		return result;
	}

	/**
	 * Deletes one or more users using the provided user keys.
	 *
	 * @param pUserKeys List of user keys to delete
	 * @return true if deletion successful, otherwise false
	 */
	public boolean deleteUsers(List<Integer> pUserKeys)
	{
		UserDAO objUserDao = new UserDAO();
		
		return objUserDao.deleteUsers(pUserKeys);
	}
		
}