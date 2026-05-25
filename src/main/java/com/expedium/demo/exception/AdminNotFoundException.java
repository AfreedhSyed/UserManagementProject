package com.expedium.demo.exception;

public class AdminNotFoundException extends RuntimeException 
{
	/**
	 * Custom exception thrown when the requested admin record is not found.
	 *
	 * @param pMessage Exception message describing the error
	 */
	public AdminNotFoundException(String pMessage)
	{
		super(pMessage);
	}
}