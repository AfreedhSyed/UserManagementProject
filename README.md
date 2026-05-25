--------------------------------------------------------------------------------------------------------------------------------------------------------
 
Introduction :
 
        Project Name    : UserManagementProject
        Version         : 1.0
        Description     : This project is built for Admins to manage user records through a secure web application.
                          The Admin can login using valid credentials and perform CRUD operations on users.
                          The application supports advanced features like filtering, sorting, pagination, profile management,
                          password management, PDF generation, and session handling using an optimized backend architecture.
 
        Released Date   : 2026
 
--------------------------------------------------------------------------------------------------------------------------------------------------------
 
Features :
 
    -> Admin Login authentication.
    -> Session management and session expiration handling.
    -> Edit Admin profile.
    -> Change password functionality.
    -> Add new users.
    -> Edit existing users.
    -> Delete single user.
    -> Delete multiple users.
    -> Display users in tabular format.
    -> Search and filter users using a unified Userfilter object container.
    -> Sorting of user records dynamically by column headers.
    -> Pagination of records (State-aware to prevent redundant server reloads).
    -> Go to specific page functionality with client-side invalid-input error handling.
    -> Rows per page selection via dynamic dropdown modifications.
    -> PDF generation for individual user profiles using iText.
    -> Dynamic table loading using asynchronous JQuery AJAX.
    -> Client-side validation handling in form modules.
    -> Live time display in dashboard.
    -> Custom logout confirmation popup overlay built into logout.js.
 
--------------------------------------------------------------------------------------------------------------------------------------------------------
 
System Requirements :
 
    -> Eclipse IDE Version      : 2023-12 (4.30.0)
    -> WildFly Server Version   : 20.0.1
    -> PostgreSQL Version       : 42.7.9 (JDBC Driver) / Core Server 10.15
    -> Java Version             : JDK 8
 
--------------------------------------------------------------------------------------------------------------------------------------------------------
 
Installation :
 
    -> Install Eclipse IDE.
    -> Configure WildFly Server in Eclipse.
    -> Configure PostgreSQL Database.
    -> Import the project into Eclipse workspace.
    -> Configure database connection settings inside DBConnection.java.
    -> Deploy the project on WildFly server.
 
--------------------------------------------------------------------------------------------------------------------------------------------------------
 
Tools / Technologies Used :
 
    -> HTML
    -> CSS
    -> Bootstrap
    -> JavaScript
    -> jQuery
    -> AJAX
    -> Java (JDK 8)
    -> JDBC
    -> JSP & Servlet
    -> PostgreSQL
    -> WildFly Server
    -> MVC Architecture
    -> iText PDF Library
    -> Gson Library
    -> Log4j
 
--------------------------------------------------------------------------------------------------------------------------------------------------------
 
Configurations :
 
    -> Configure standalone-full.xml in WildFly server.
    -> Configure datasource connection pooling.
    -> Configure Log4j for debug, info, warn and error logs via log4j.properties.
    -> Add required external JAR files in build path (PostgreSQL driver, iText, Gson, Log4j).
 
--------------------------------------------------------------------------------------------------------------------------------------------------------
 
Loading Project In Eclipse :
 
    -> Open Eclipse IDE.
    -> Go to File -> Import -> Existing Projects into Workspace.
    -> Browse and select the project folder (UserManagementProject).
    -> Configure WildFly server runtime environment.
    -> Add project to server deployments view and start the server.
    -> Export the .war file to the deployments folder in WildFly if deploying outside Eclipse tool suites.
 
--------------------------------------------------------------------------------------------------------------------------------------------------------
 
Operation Procedure :
 
    -> Run the PostgreSQL database scripts required for tables and stored procedures (search_users_sp, get_user_count_sp).
    -> Start WildFly server using standalone-full.bat.
    -> Open browser and access :
 
           http://localhost:8080/UserManagementProject/performLogin.html
 
    -> Login using valid Admin credentials.
    -> After successful login, Admin Dashboard will be displayed.
    -> Perform operations like :
 
           - Add User
           - Edit User
           - Delete User
           - Multiple Delete
           - Search / Filter Users (Utilizes optimized multi-conditional input streams)
           - Sort Records (Handles programmatic toggles across columns)
           - Generate User PDF
           - Pagination Handling (Guarded against edge cases via explicit page boundaries)
 
    -> Use Logout option to securely end the session via the custom confirmation overlay dialogue box.
 
--------------------------------------------------------------------------------------------------------------------------------------------------------
 
Project Modules :
 
    -> Admin Management (AdminController.java, AdminService.java, AdminDAO.java)
    -> User Management (User.jsp, Userfilter.java model wrapper)
    -> Pagination & Filtering (dashboard.js async controller routines)
    -> Session Handling (Integrated validation controls and state resets)
    -> PDF Generation (iText integration modules)
    -> Validation Handling (Client-side alerts & Bootstrap form state highlights)
    -> Logging System (log4j.properties configuration logging output logs)
 
--------------------------------------------------------------------------------------------------------------------------------------------------------
 
Copyright :
 
         iTech Workshop Private Limited 2001-2026, All Rights Reserved.
 
--------------------------------------------------------------------------------------------------------------------------------------------------------