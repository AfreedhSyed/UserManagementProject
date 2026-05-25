/******
File Header : PasswordEncryption.java
Description : Utility class for handling password encryption and decryption
              using AES encryption algorithm with CBC mode and PKCS5 padding.
Author      : Afreedh Syed
Created On  : May 2026
Maintenance History : Added AES-based encryption utility for secure password handling.
Copyright   : iTech Workshop Private Limited 2001-2026
All rights reserved.
*******/
package com.expedium.demo.util;

import javax.crypto.Cipher;
import javax.crypto.spec.SecretKeySpec;
import javax.crypto.spec.IvParameterSpec;
import java.util.Base64;

public class PasswordEncryption {

	private static final String g_ALGORITHM 	= "AES/CBC/PKCS5Padding";
	private static final String g_KEY 			= "mysecretkey12345"; 
	private static final String g_IV 			= "abcdefghijklmnop"; 

	
	/**
	 * Encrypts the provided password string using AES encryption algorithm.
	 *
	 * @param pData Plain text password to encrypt
	 * @return Encrypted password as byte array
	 * @throws Exception if encryption process fails
	 */
	public static byte[] encrypt(String pData) throws Exception 
	{
		Cipher objCipher 			= Cipher.getInstance(g_ALGORITHM);
		SecretKeySpec objKeySpec 	= new SecretKeySpec(g_KEY.getBytes(), "AES");
		IvParameterSpec objIvSpec 	= new IvParameterSpec(g_IV.getBytes());
		objCipher.init(Cipher.ENCRYPT_MODE, objKeySpec, objIvSpec);
		return objCipher.doFinal(pData.getBytes());
	}
}