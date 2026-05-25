/******
File Header : UserController.java
Description : Controller for handling User operations such as add, update, fetch, delete, and PDF download.
Author      : Afreedh Syed
Created On  : March 03, 2026
Maintenance History : 
Initial Version
Copyright   : iTech Workshop Private Limited 2001-2026
All rights reserved.
***********************/
package com.expedium.demo.user.controller;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.sql.Date;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.apache.log4j.Logger;

import com.expedium.demo.user.model.User;
import com.expedium.demo.user.service.UserService;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.itextpdf.html2pdf.HtmlConverter;
import java.io.OutputStream;
import com.expedium.demo.util.PDFTemplate;


@WebServlet("/user")
public class UserController extends HttpServlet {

	private static final Logger g_objLogger = Logger.getLogger(UserController.class);

	
	/**
	 * Handles all POST requests for user-related operations such as
	 * fetch, add, update, delete, and PDF download.
	 */
	@Override
	protected void doPost(HttpServletRequest pRequest, HttpServletResponse pResponse) throws ServletException, IOException 
	{
		String sAction = pRequest.getParameter("action");
		
		if ("getUser".equals(sAction)) 
		{
			String sUserEmail = pRequest.getParameter("UserEmail");
			g_objLogger.info("Fetch user request received for Email: " + sUserEmail);
			
			User objUser = getUser(pRequest, pResponse);
			if (objUser != null) 
			{
				Gson objGson 	= new GsonBuilder().setDateFormat("yyyy-MM-dd").create();
				String json 	= objGson.toJson(objUser);
				pResponse.setContentType("application/json");
				pResponse.setCharacterEncoding("UTF-8");
				pResponse.getWriter().print(json);
			}
			else 
			{
				g_objLogger.warn ("User object is null " + sUserEmail);
			}
			g_objLogger.debug("Successfully fetched details for User: " + sUserEmail);
		}
		
		if ("addUser".equals(sAction)) 
		{
			String sUserEmail = pRequest.getParameter("UserEmail");
			g_objLogger.info("Add user request received for Email: " + sUserEmail);
			try 
			{
				boolean isAdded = addUser(pRequest, pResponse);
				if (isAdded) 
				{
					pResponse.setStatus(HttpServletResponse.SC_OK);
					g_objLogger.info("User added successfully: " + sUserEmail);
				} 
				else 
				{
					pResponse.setStatus(HttpServletResponse.SC_BAD_GATEWAY);
					g_objLogger.warn("Failed to add user: " + sUserEmail);
				}
			} 
			catch (RuntimeException e) 
			{
				if ("EMAIL_USED_BY_ADMIN".equals(e.getMessage())) 
				{
					pResponse.getWriter().write("ADMIN_EMAIL_CONFLICT");
					pResponse.setStatus(HttpServletResponse.SC_BAD_REQUEST);
					g_objLogger.warn("Add user conflict: Email " + sUserEmail + " belongs to an Admin");
				}
			}
		} 
		
		else if ("updateUser".equals(sAction)) 
		{
			String sUserKey 	= pRequest.getParameter("UserKey");
			g_objLogger.info("Update request received for UserKey: " + sUserKey);
			
			boolean isUpdated 	= updateUser(pRequest, pResponse);
			if (isUpdated) 
			{
				pResponse.setStatus(HttpServletResponse.SC_OK);
				g_objLogger.info("Update success for UserKey: " + sUserKey);
			} 
			else 
			{
				pResponse.setStatus(HttpServletResponse.SC_BAD_REQUEST);
				g_objLogger.warn("Update failed for UserKey: " + sUserKey);
			}
		} 
		
		else if ("deleteUsers".equals(sAction)) 
		{
			g_objLogger.info("Delete request received");
			boolean areDeleted = deleteUsers(pRequest, pResponse);
			if (areDeleted) 
			{
				pResponse.setStatus(HttpServletResponse.SC_OK);
				g_objLogger.info("Delete successful");
			} 
			else 
			{
				pResponse.setStatus(HttpServletResponse.SC_BAD_REQUEST);
				g_objLogger.warn("Delete failed or no keys provided");
			}
		}
		else if ("download".equals(sAction)) 
		{
			g_objLogger.info("Download user request received");
			downloadUserProfile(pRequest,pResponse);
		}
		
	}

	/**
	 * Generates and downloads a PDF profile report for the specified user.
	 */
	private void downloadUserProfile(HttpServletRequest pRequest, HttpServletResponse pResponse) {
	    String sUserEmail 			= pRequest.getParameter("UserEmail");
	    UserService objUserService 	= new UserService();
	    User objUser 				= objUserService.showUserDetails(sUserEmail);
	    PDFTemplate objPdfTemplate	= new PDFTemplate();

	    if (objUser != null) 
	    {
	        pResponse.setContentType("application/pdf");
	        pResponse.setHeader("Content-Disposition", "attachment; filename=UserReport_" + objUser.getUserLastName() + ".pdf");
	        StringBuilder sbHtml = new StringBuilder();
	        sbHtml.append(objPdfTemplate.getProfessionalTemplate(objUser));
	        try (OutputStream objOut = pResponse.getOutputStream()) {
	            HtmlConverter.convertToPdf(sbHtml.toString(), objOut);
	            objOut.flush();
	        } 
	        catch (Exception e) 
	        {
	            g_objLogger.error("Error during PDF conversion for user: " + sUserEmail, e);
	        }
	    } 
	    else 
	    {
	        g_objLogger.warn("PDF Download failed: User with email " + sUserEmail + " not found.");
	    }
	}

	
	/**
	 * Fetches and returns user details based on the provided email.
	 */
	private User getUser(HttpServletRequest pRequest, HttpServletResponse pResponse) 
	{
		UserService objUserService 	= new UserService();
		String sUserEmail 			= pRequest.getParameter("UserEmail") == null ? "" : pRequest.getParameter("UserEmail").trim();
		return objUserService.showUserDetails(sUserEmail);
	}

	
	/**
	 * Creates a new user record using request parameter values.
	 */
	private boolean addUser(HttpServletRequest pRequest, HttpServletResponse pResponse) 
	{
		UserService objUserService 	= new UserService();
		User objUser 				= populateUserModel(pRequest);
		String sAdminId 			= pRequest.getParameter("AdminId") != null ? pRequest.getParameter("AdminId") : "";
		
		g_objLogger.debug("Executing addUser in service for: " + objUser.getUserEmail());
		return objUserService.addUser(objUser, sAdminId);
	}

	
	/**
	 * Updates an existing user record using request parameter values.
	 */
	private boolean updateUser(HttpServletRequest pRequest, HttpServletResponse pResponse) 
	{
		try 
		{
			UserService objUserService 	= new UserService();
			int iUserKey 				= (pRequest.getParameter("UserKey") != null && !pRequest.getParameter("UserKey").isEmpty()) ? 
											Integer.parseInt(pRequest.getParameter("UserKey")) : 0;
			User objUser 				= populateUserModel(pRequest);
			g_objLogger.debug("Executing updateUser in service for UserKey: " + iUserKey);
			return objUserService.updateUserDetails(iUserKey, objUser);
		} 
		catch (NumberFormatException e) 
		{
			g_objLogger.error("Number format Exception for User Key", e);
		}
		return false;
	}

	
	/**
	 * Deletes single or multiple users based on the provided user keys.
	 */
	private boolean deleteUsers(HttpServletRequest pRequest, HttpServletResponse pResponse)
	{
		try
		{
			List<Integer> lsUserKeys 	= new ArrayList<>();
			String[] sUserKeys 			= pRequest.getParameterValues("userKeys");

			if (sUserKeys != null)
			{
				for (String key : sUserKeys)
				{
					if (key != null && !key.isEmpty())
					{
						lsUserKeys.add(Integer.parseInt(key));
					}
				}
			}
			else
			{
				String sUserKey = pRequest.getParameter("UserKey");

				if (sUserKey != null && !sUserKey.isEmpty())
				{
					lsUserKeys.add(Integer.parseInt(sUserKey));
				}
			}

			if (!lsUserKeys.isEmpty())
			{
				UserService objUserService = new UserService();
				return objUserService.deleteUsers(lsUserKeys);
			}
		}
		catch(NumberFormatException e) 
		{
			g_objLogger.error("Number format Exception occured" + e.getMessage());
		}
		catch (Exception e)
		{
			g_objLogger.error("Error while deleting users", e);
		}

		return false;
	}

	/**
	 * Populates and returns a User model object using request parameters.
	 */
	private User populateUserModel(HttpServletRequest request) 
	{
		User objUser = new User();
		try {
		objUser.setUserFirstName(request.getParameter("UserFirstName") != null ? request.getParameter("UserFirstName").trim() : "");
		objUser.setUserMiddleName(request.getParameter("UserMiddleName") != null ? request.getParameter("UserMiddleName").trim() : "");
		objUser.setUserLastName(request.getParameter("UserLastName") != null ? request.getParameter("UserLastName").trim() : "");
		objUser.setUserEmail(request.getParameter("UserEmail") != null ? request.getParameter("UserEmail").trim() : "");
		String contact = request.getParameter("UserPhoneNumber") != null ? request.getParameter("UserPhoneNumber") : request.getParameter("UserContact");
		objUser.setUserPhoneNumber((contact != null && !contact.isEmpty()) ? Long.parseLong(contact.trim()) : 0L);
		objUser.setUserGender(request.getParameter("UserGender") != null ? request.getParameter("UserGender").trim() : "");
		objUser.setUserAddress(request.getParameter("UserAddress") != null ? request.getParameter("UserAddress").trim() : "");
		objUser.setCreatedBy(request.getParameter("CreatedBy") != null ? request.getParameter("CreatedBy").trim() : "");
		String sDate = request.getParameter("UserDOB");
		if (sDate != null && !sDate.isEmpty()) 
		{
			objUser.setUserDob(Date.valueOf(sDate));
		}
		}
		catch (NumberFormatException e) 
		{
		    g_objLogger.warn("Invalid number input: " + e.getMessage());

		} 
		catch (IllegalArgumentException  e) 
		{
		    g_objLogger.warn("Invalid date input: " + e.getMessage());

		} 
		
		return objUser;
	}
}