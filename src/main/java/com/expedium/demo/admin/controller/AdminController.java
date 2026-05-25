/******
File Header: AdminController.java
Description: Controller for handling Admin actions like login, registration, and profile management.
Author : Afreedh Syed
Created On : March 03, 2026
Maintenance History: Initial Version
Copyright : iTech Workshop Private Limited 2001-2026
All rights reserved.
***********************/

package com.expedium.demo.admin.controller;

import java.io.IOException;
import java.sql.Date;
import java.time.format.DateTimeParseException;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import org.apache.log4j.Logger;

import com.expedium.demo.admin.model.Admin;
import com.expedium.demo.admin.service.AdminService;
import com.expedium.demo.exception.AdminEmailExistsException;
import com.expedium.demo.exception.AdminIdExistsException;
import com.expedium.demo.exception.AdminNotFoundException;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

@WebServlet("/admin")
public class AdminController extends HttpServlet 
{
    private static final Logger g_objLogger 	= 	Logger.getLogger(AdminController.class);

    /**
     * Handles POST requests for various Admin actions such as login, 
     * registration, and password management.
     */
    protected void doPost(HttpServletRequest pRequest, HttpServletResponse pResponse)
            throws ServletException, IOException 
    {
        String sAction 	= pRequest.getParameter("action");

        if ("login".equals(sAction)) 
        {   
            String sAdminId 		= pRequest.getParameter("AdminId");
            g_objLogger.info("Login request received for AdminId: " + sAdminId);
            String sRequestedWith 	= pRequest.getHeader("X-Requested-With");
            boolean bIsAjax 		= "XMLHttpRequest".equals(sRequestedWith);

            try 
            {
                g_objLogger.debug("Validating user: " + sAdminId);
                boolean bIsAdminPresent = loginAdmin(pRequest, pResponse);
                
                if (bIsAdminPresent) 
                {
                    g_objLogger.info("Login success for AdminId: " + sAdminId);
                    
                    if (bIsAjax) 
                    {
                        pResponse.setStatus(HttpServletResponse.SC_OK);
                    } 
                    else 
                    {
                        pResponse.sendRedirect("pages/Dashboard.jsp");
                    }
                } 
                else 
                {
                    g_objLogger.warn("Login failed: Invalid credentials for AdminId: " + sAdminId);
                    pResponse.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                    
                    if (!bIsAjax) 
                    {
                        pResponse.sendRedirect("login.html?error=invalid");
                    }
                }
            }
            catch(AdminNotFoundException e) 
            {
                g_objLogger.error("Login failed: Admin not found for AdminId: " + sAdminId, e);
                pResponse.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                
                if (!bIsAjax) 
                {
                    pResponse.sendRedirect("performLogin.html");
                }
            }
        }
        else if ("register".equals(sAction)) 
        {
            String sAdminId 	= pRequest.getParameter("AdminId");
            g_objLogger.info("Register request received for AdminId: " + sAdminId);
            
            try 
            {
                boolean bIsAdminRegistered = registerAdmin(pRequest, pResponse);
                
                if (bIsAdminRegistered) 
                {
                    pResponse.setStatus(HttpServletResponse.SC_OK);
                    g_objLogger.info("Registration success for AdminId: " + sAdminId);
                } 
                else 
                {
                    pResponse.setStatus(HttpServletResponse.SC_BAD_GATEWAY);
                    g_objLogger.warn("Registration failed for AdminId: " + sAdminId);
                }
            } 
            catch(AdminIdExistsException e) 
            {
                pResponse.getWriter().write("Admin Id already exists");
                pResponse.setStatus(HttpServletResponse.SC_BAD_GATEWAY);
                g_objLogger.warn("Registration failed: AdminId " + sAdminId + " already exists");
            }
            catch(AdminEmailExistsException e) 
            {
                pResponse.getWriter().write("Admin Email already exists");
                pResponse.setStatus(HttpServletResponse.SC_BAD_GATEWAY);
                g_objLogger.warn("Registration failed: Email already exists for AdminId: " + sAdminId);
            }
            catch (RuntimeException e) 
            {
                if ("EMAIL_USED_BY_USER".equals(e.getMessage())) 
                {
                    pResponse.getWriter().write("USER_EMAIL_CONFLICT");
                    pResponse.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                    g_objLogger.warn("Registration conflict: Email used by user for AdminId: " + sAdminId);
                }
            }
        }
        else if("checkEmail".equals(sAction)) 
        {
            String sEmail 	= pRequest.getParameter("Email") == null ? "" : pRequest.getParameter("Email").trim();
            g_objLogger.info("Password recovery: Checking email existence for: " + sEmail);

            AdminService objAdminService 	= new AdminService();
            Admin objAdmin 					= objAdminService.getAdminByEmail(sEmail);

            if (objAdmin != null && objAdmin.getAdminForgotPasswordQuestion() != null) 
            {
                g_objLogger.info("Email found. Returning security question for: " + sEmail);
                pResponse.setContentType("application/json");
                pResponse.setCharacterEncoding("UTF-8");
                String objJson = "{\"status\":\"success\", \"question\":\"" + objAdmin.getAdminForgotPasswordQuestion() + "\"}";
                pResponse.getWriter().write(objJson);
            } 
            else 
            {
                g_objLogger.warn("Password recovery failed: Email not found for: " + sEmail);
                pResponse.sendError(HttpServletResponse.SC_NOT_FOUND, "Email not found");
            }
        }
        else if("verifyAnswer".equals(sAction)) 
        {
            String sEmail 		= pRequest.getParameter("Email") == null ? "" : pRequest.getParameter("Email").trim();
            String sAnswer 		= pRequest.getParameter("Answer") == null ? "" : pRequest.getParameter("Answer").trim();
            g_objLogger.info("Attempting to verify security answer for email: " + sEmail);
            AdminService objAdminService = new AdminService();
            
            if(objAdminService.verifySecurityAnswer(sEmail, sAnswer)) 
            {
                g_objLogger.info("Security answer verified successfully for email: " + sEmail);
                pResponse.setStatus(HttpServletResponse.SC_OK);
            } 
            else 
            {
                g_objLogger.warn("Security answer verification failed for email: " + sEmail);
                pResponse.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                pResponse.getWriter().write("Incorrect answer");
            }
        }
        else if("getAdmin".equals(sAction)) 
        {
            String sAdminId 	= pRequest.getParameter("AdminId");
            g_objLogger.info("Fetching admin details for AdminId: " + sAdminId);
            Admin objAdmin 		= getAdminById(pRequest, pResponse);
            Gson objGson 		= new GsonBuilder().setDateFormat("yyyy-MM-dd").create();

            String objJson 		= objGson.toJson(objAdmin);
            pResponse.setContentType("application/json");
            pResponse.setCharacterEncoding("UTF-8");
            pResponse.getWriter().print(objJson);
            g_objLogger.debug("Successfully fetched admin details for AdminId: " + sAdminId);
        }
        else if("updateAdmin".equals(sAction)) 
        {
            String sAdminId 	= pRequest.getParameter("AdminId");
            g_objLogger.info("Update request received for AdminId: " + sAdminId);
            boolean bIsUpdated 	= updateAdmin(pRequest,pResponse);
            
            if(bIsUpdated) 
            {
                pResponse.setStatus(HttpServletResponse.SC_OK);
                g_objLogger.info("Update success for AdminId: " + sAdminId);
            }
            else 
            {
                pResponse.setStatus(HttpServletResponse.SC_BAD_GATEWAY);
                g_objLogger.warn("Update failed for AdminId: " + sAdminId);
            }
        }
        else if("changePassword".equals(sAction))
        {
            String sAdminId 			= pRequest.getParameter("AdminId");
            g_objLogger.info("Password change request for AdminId: " + sAdminId);
            boolean bIsPasswordUpdated 	= updatePassword(pRequest,pResponse);
            
            if(bIsPasswordUpdated) 
            {
                pResponse.setStatus(HttpServletResponse.SC_OK);
                g_objLogger.info("Password change success for AdminId: " + sAdminId);
            }
            else 
            {
                pResponse.getWriter().print("wrong password");
                pResponse.setStatus(HttpServletResponse.SC_BAD_GATEWAY);
                g_objLogger.warn("Password change failed for AdminId: " + sAdminId);
            }
        }
        else if ("logout".equals(sAction)) 
        {
            g_objLogger.info("Logout request received");
            boolean bIsAdminLoggedOut = logoutAdmin(pRequest, pResponse);
            
            if (bIsAdminLoggedOut) 
            {
                pResponse.setStatus(HttpServletResponse.SC_OK);
                g_objLogger.info("Logout success");
            } 
            else 
            {
                pResponse.setStatus(HttpServletResponse.SC_BAD_GATEWAY);
                g_objLogger.warn("Logout failed: No active session");
            }
        }
        else if("checkSession".equals(sAction)) 
        {
            HttpSession objSession 	= pRequest.getSession(false);
            
            if(objSession == null || "".equals(objSession.getAttribute("adminId"))) 
            {
                pResponse.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            }
            else 
            {
                pResponse.setStatus(HttpServletResponse.SC_OK);
            }
        }
        else if ("resetPasswordFinal".equals(sAction)) 
        {
            String sEmail 			= pRequest.getParameter("Email") == null ? "" : pRequest.getParameter("Email").trim();
            String sNewPassword 	= pRequest.getParameter("NewPassword") == null ? "" : pRequest.getParameter("NewPassword");
            g_objLogger.info("Final password reset request for Email: " + sEmail);
            AdminService objAdminService = new AdminService();
            boolean bSuccess 			 = objAdminService.resetPassword(sNewPassword, sEmail); 

            if (bSuccess) 
            {
                pResponse.setStatus(HttpServletResponse.SC_OK);
                g_objLogger.info("Password reset success for: " + sEmail);
            } 
            else 
            {
                pResponse.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                g_objLogger.error("Password reset failed for: " + sEmail);
            }
        }
    }


    /**
     * Invalidates the current user session for logout.
     */
    private boolean logoutAdmin(HttpServletRequest pRequest, HttpServletResponse pResponse) 
    {
        boolean bReturnFlag = false;

        if(pRequest.getSession(false) != null) 
        {
            pRequest.getSession().invalidate();
            bReturnFlag = true;
        }

        return bReturnFlag;
    }


    /**
     * Validates current credentials and updates to a new password.
     */
    private boolean updatePassword(HttpServletRequest pRequest, HttpServletResponse pResponse) 
    {   
		AdminService objAdminService = new AdminService();
		boolean bReturnFlag 		 = false;
		try 
		{
			if (pRequest.getSession(false) != null) 
			{
				String sCurrentPassword = pRequest.getParameter("CurrentPassword")!=null? pRequest.getParameter("CurrentPassword"):"";
				String sNewPassword 	= pRequest.getParameter("NewPassword")!=null? pRequest.getParameter("NewPassword"):"";
				String sAdminId 		= pRequest.getParameter("AdminId")!=null? pRequest.getParameter("AdminId").trim():"";
				g_objLogger.debug("Updating password for AdminId: " + sAdminId);
				bReturnFlag 			= objAdminService.updatePassword(sCurrentPassword, sNewPassword, sAdminId);
			}

		} 
		catch (Exception e) 
		{
			g_objLogger.error("Error occured in update password method");
		}
		return bReturnFlag;
    }


    /**
     * Updates admin profile details in the database.
     */
    private boolean updateAdmin(HttpServletRequest pRequest, HttpServletResponse pResponse) 
    {   
        AdminService objAdminService = new AdminService();
        boolean bReturnFlag			 = false;

        if (pRequest.getSession(false) != null) 
        {
            HttpSession objSession = pRequest.getSession(false);
            Admin objAdmin = new Admin();

            objAdmin.setAdminId(pRequest.getParameter("AdminId") != null ? pRequest.getParameter("AdminId").trim() : "");
            objAdmin.setAdminFirstName(pRequest.getParameter("FirstName") != null ? pRequest.getParameter("FirstName").trim() : "");
            objAdmin.setAdminMiddleName(pRequest.getParameter("MiddleName") != null ? pRequest.getParameter("MiddleName").trim() : "");
            objAdmin.setAdminLastName(pRequest.getParameter("LastName") != null ? pRequest.getParameter("LastName").trim() : "");
            objAdmin.setAdminEmail(pRequest.getParameter("Email") != null ? pRequest.getParameter("Email").trim() : "");
            objAdmin.setAdminAddress(pRequest.getParameter("Address") != null ? pRequest.getParameter("Address").trim() : "");
            objAdmin.setAdminGender(pRequest.getParameter("Gender") != null ? pRequest.getParameter("Gender").trim() : "");
            objAdmin.setAdminForgotPasswordQuestion(pRequest.getParameter("ForgotPasswordQuestion") != null ? pRequest.getParameter("ForgotPasswordQuestion").trim() : "");
            objAdmin.setAdminForgotPasswordAnswer(pRequest.getParameter("ForgotPasswordAnswer") != null ? pRequest.getParameter("ForgotPasswordAnswer").trim() : "");
            
            try {
				String sContactStr = pRequest.getParameter("Contact");
				objAdmin.setAdminContact((sContactStr != null && !sContactStr.isEmpty()) ? Long.parseLong(sContactStr) : 0L);

				String sDateString = pRequest.getParameter("DOB");
				objAdmin.setAdminDob((sDateString != null && !sDateString.isEmpty())? Date.valueOf(sDateString): null);
			} 
            catch (NumberFormatException e) {
            	g_objLogger.warn("Invalid number input: " + e.getMessage());

            } catch (DateTimeParseException e) {
            	g_objLogger.warn("Invalid date input: " + e.getMessage());

            } 
            
            g_objLogger.debug("Executing update for AdminId: " + objAdmin.getAdminId());
            
            if (objAdminService.updateAdmin(objAdmin)) 
            {
                if (objSession != null) 
                {
                    Admin objNewAdmin 	= objAdminService.getAdmin(objAdmin.getAdminId());
                    objSession.setAttribute("AdminFirstName", objNewAdmin.getAdminFirstName());
                    objSession.setAttribute("AdminLastName", objNewAdmin.getAdminLastName());
                    objSession.setAttribute("AdminEmail", objNewAdmin.getAdminEmail());
                    bReturnFlag = true;
                }
            }
        } 

        return bReturnFlag;
    }


    /**
     * Authenticates an Admin user and sets up session attributes.
     */
    private boolean loginAdmin(HttpServletRequest pRequest, HttpServletResponse pResponse) 
    {
        AdminService objAdminService 	= new AdminService();
        boolean bReturnFlag 		 	= false;
        String sAdminId 			 	= pRequest.getParameter("AdminId") == null ? "" : pRequest.getParameter("AdminId").trim();
        String sAdminPassword 			= pRequest.getParameter("Password") == null ? "" : pRequest.getParameter("Password");
        
        boolean bIsAdmin 				= objAdminService.validateAdmin(sAdminId, sAdminPassword);

        if (bIsAdmin) 
        {
            HttpSession objSession 	= pRequest.getSession(); 
            objSession.setMaxInactiveInterval(6000);
            Admin objAdmin 			= objAdminService.getAdmin(sAdminId);
            objSession.setAttribute("AdminId", sAdminId);
            objSession.setAttribute("AdminFirstName", objAdmin.getAdminFirstName());
            objSession.setAttribute("AdminLastName", objAdmin.getAdminLastName());
            bReturnFlag	= true;
        } 

        return bReturnFlag;
    }


    /**
     * Registers a new admin account with provided details.
     */
    private boolean registerAdmin(HttpServletRequest pRequest, HttpServletResponse pResponse) 
    {
        Admin objAdmin 					= new Admin();
        AdminService objAdminService 	= new AdminService();
        boolean bReturnFlag 			= false;

        objAdmin.setAdminId(pRequest.getParameter("AdminId") == null ? "" : pRequest.getParameter("AdminId").trim());
        objAdmin.setAdminFirstName(pRequest.getParameter("FirstName") == null ? "" : pRequest.getParameter("FirstName").trim());
        objAdmin.setAdminMiddleName(pRequest.getParameter("MiddleName") == null ? "" : pRequest.getParameter("MiddleName").trim());
        objAdmin.setAdminLastName(pRequest.getParameter("LastName") == null ? "" : pRequest.getParameter("LastName").trim());
        objAdmin.setAdminEmail(pRequest.getParameter("Email") == null ? "" : pRequest.getParameter("Email").trim());
        objAdmin.setAdminPassword(pRequest.getParameter("Password") == null ? "" : pRequest.getParameter("Password"));
        objAdmin.setAdminAddress(pRequest.getParameter("Address") == null ? "" : pRequest.getParameter("Address").trim());
        objAdmin.setAdminGender(pRequest.getParameter("Gender") == null ? "" : pRequest.getParameter("Gender").trim());
        objAdmin.setAdminForgotPasswordQuestion(pRequest.getParameter("ForgotPasswordQuestion") == null ? "" : pRequest.getParameter("ForgotPasswordQuestion").trim());
        objAdmin.setAdminForgotPasswordAnswer(pRequest.getParameter("ForgotPasswordAnswer") == null ? "" : pRequest.getParameter("ForgotPasswordAnswer").trim());
        
        String sContactStr 		= pRequest.getParameter("Contact");
		try 
		{
			objAdmin.setAdminContact(sContactStr == null || sContactStr.isEmpty() ? 0L : Long.parseLong(sContactStr));

			String sDateString 	= pRequest.getParameter("DOB");
			objAdmin.setAdminDob(sDateString == null || sDateString.isEmpty() ? null : Date.valueOf(sDateString));
		} 
		catch (NumberFormatException e) 
		{
			g_objLogger.warn("Invalid number input: " + e.getMessage());

		} 
		catch (DateTimeParseException e) 
		{
			g_objLogger.warn("Invalid date input: " + e.getMessage());

		} 
		catch (Exception e) 
		{
			g_objLogger.warn("Exception occured" + e.getMessage());
		}

        g_objLogger.debug("Executing registration for AdminId: " + objAdmin.getAdminId());
        bReturnFlag 	= objAdminService.registerAdmin(objAdmin);
        objAdminService = null;

        return bReturnFlag;
    }


    /**
     * Fetches admin object details using the AdminId.
     */
    private Admin getAdminById(HttpServletRequest pRequest, HttpServletResponse pResponse) 
    {   
        AdminService objAdminService 	= new AdminService();
        Admin objAdmin 	= null;

        if (pRequest.getSession(false) != null) 
        {
            String sAdminId = pRequest.getParameter("AdminId") == null ? "" : pRequest.getParameter("AdminId").trim();
            objAdmin 		= objAdminService.getAdmin(sAdminId);
        } 

        return objAdmin;
    }


    /**
     * Explicitly defined destructor for releasing Objects and 
     * cleaning up resources.
     */
    public void destroy()
    {
        g_objLogger.info("Destroying AdminController and cleaning up resources");
    }

}