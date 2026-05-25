package com.expedium.demo.exception;

public class AdminIdExistsException extends RuntimeException 
{
	/**
	 * Custom exception thrown when an admin ID already exists.
	 *
	 * @param pMessage Exception message describing the error
	 */
	public AdminIdExistsException(String pMessage) 
	{
		super(pMessage);
	}
}
