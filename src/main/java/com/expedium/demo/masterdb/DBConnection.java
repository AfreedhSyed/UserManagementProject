/******
File Header : DBConnection.java
Description : Utility class for managing PostgreSQL database connections using JNDI DataSource and JDBC fallback connection.
Author      : Afreedh Syed
Created On  : March 03, 2026
Maintenance History : Initial Version
Copyright   : iTech Workshop Private Limited 2001-2026
All rights reserved.
***********************/
package com.expedium.demo.masterdb;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

import javax.naming.Context;
import javax.naming.InitialContext;
import javax.sql.DataSource;

import org.apache.log4j.Logger;

import com.expedium.demo.filter.AdminSessionFilter;

public class DBConnection 
{
	final static String DB_URL 			= "jdbc:postgresql://localhost:5432/user_management";
	final static String DB_USER_NAME 	= "postgres";
	final static String DB_PASSWORD 	= "postgres";
	static Connection c_DbConnection;
	private static final Logger g_objLogger = Logger.getLogger(DBConnection.class);
	
	/**
	 * Establishes and returns a database connection using JNDI DataSource configuration.
	 */
	public static Connection getDBConnection()  
	{
		try
		{
			String sJndiName 	= "java:jboss/PostgresXADS";
			Context initContext = new InitialContext();
			DataSource dseCP 	= (DataSource) initContext.lookup(sJndiName);
			c_DbConnection 		= dseCP.getConnection();
 
		}
		catch (Exception e)
		{
			
			g_objLogger.error(e);
			e.printStackTrace();
		}
		    	
    	return c_DbConnection;
    }
	
	
	/**
	 * Establishes and returns a direct JDBC database connection using DriverManager.
	 */
	public static Connection getDBConnection1() 
	{
		try 
		{
			Class.forName("org.postgresql.Driver");
			c_DbConnection = DriverManager.getConnection(DB_URL, DB_USER_NAME, DB_PASSWORD);
			return c_DbConnection;

		} 
		catch (ClassNotFoundException e) 
		{
			e.printStackTrace();
		} 
		catch (SQLException e) 
		{
			e.printStackTrace();
		}
		return c_DbConnection;
	}

	
}