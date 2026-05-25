/******
File Header : AdminSessionFilter.java
Description : Servlet Filter for protecting secured pages and actions using Admin session validation.
Author      : Afreedh Syed
Created On  : May 18, 2026
Maintenance History : Initial Version
Copyright   : iTech Workshop Private Limited 2001-2026
All rights reserved.
***********************/
package com.expedium.demo.filter;

import javax.servlet.*;
import javax.servlet.annotation.WebFilter;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import org.apache.log4j.Logger;
import java.io.IOException;
import java.util.Arrays;
import java.util.List;

@WebFilter("/*")
public class AdminSessionFilter implements Filter 
{
    private static final Logger g_objLogger = Logger.getLogger(AdminSessionFilter.class);
    
    private static final List<String> PROTECTED_ACTIONS = Arrays.asList(
        "getAdmin", "updateAdmin", "changePassword", "logout", "checkSession",
        "getUser", "addUser", "updateUser", "deleteUser", "deleteUsers","download"
    );

    
    /**
     * Filters incoming requests and validates admin session access
     * for protected pages and secured actions.
     */
    @Override
    public void doFilter(ServletRequest pRequest, ServletResponse pResponse, FilterChain pChain)
            throws IOException, ServletException 
    {
        HttpServletRequest objHttpRequest 		= (HttpServletRequest) pRequest;
        HttpServletResponse objHttpResponse 	= (HttpServletResponse) pResponse;
        
        String sUri 	= objHttpRequest.getRequestURI();
        String sAction 	= objHttpRequest.getParameter("action");
        String sMethod 	= objHttpRequest.getMethod();

        boolean bIsProtectedPage 	= sUri.contains("/pages/");
        boolean bIsProtectedAction 	= (sAction != null && PROTECTED_ACTIONS.contains(sAction));

        if (bIsProtectedPage || bIsProtectedAction) 
        {
            if (g_objLogger.isDebugEnabled()) 
            {
                g_objLogger.debug("Intercepted protected request - URI: " + sUri + " | Action: " + sAction);
            }

            HttpSession objSession 	= objHttpRequest.getSession(false);
            boolean bIsLoggedIn 	= (objSession != null && objSession.getAttribute("AdminId") != null);

            if (!bIsLoggedIn) 
            {
                g_objLogger.warn(String.format("UNAUTHORIZED ACCESS BLOCKED: Method [%s] | URI [%s] | Action [%s] | Remote IP [%s]", 
                                 sMethod, sUri, (sAction != null ? sAction : "N/A"), objHttpRequest.getRemoteAddr()));
                
                String sAjaxHeader 	= objHttpRequest.getHeader("X-Requested-With");
                
                if ("XMLHttpRequest".equals(sAjaxHeader)) 
                {
                    g_objLogger.debug("Responding with 401 Unauthorized for AJAX request");
                    objHttpResponse.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                    objHttpResponse.getWriter().write("SESSION_EXPIRED");
                } 
                else 
                {
                    g_objLogger.debug("Redirecting browser request to sessionExpired.html");
                    objHttpResponse.sendRedirect(objHttpRequest.getContextPath() + "/sessionExpired.html");
                }
                return; 
            }
            
            if (g_objLogger.isDebugEnabled()) 
            {
                g_objLogger.debug("Authorized access granted for Admin: " + objSession.getAttribute("AdminId"));
            }
        }
        else 
        {
            if (g_objLogger.isTraceEnabled()) 
            {
                g_objLogger.trace("Public access allowed to: " + sUri);
            }
        }

        pChain.doFilter(pRequest, pResponse);
    }

    /**
     * Initializes the AdminSessionFilter during application startup.
     */
    @Override 
    public void init(FilterConfig pFilterConfig) 
    { 
        g_objLogger.info("AdminSessionFilter successfully initialized in Targeted Protection mode."); 
    }

    /**
     * Cleans up filter resources during application shutdown.
     */
    @Override 
    public void destroy() 
    { 
        g_objLogger.info("AdminSessionFilter destroyed."); 
    }
}