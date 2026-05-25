package com.expedium.demo.exception;

public class AdminEmailExistsException extends RuntimeException 
{
	/**
	 * Custom exception thrown when an admin email already exists.
	 *
	 * @param pMessage Exception message describing the error
	 */
	public AdminEmailExistsException(String pMessage) 
	{
		super(pMessage);
	}
}
