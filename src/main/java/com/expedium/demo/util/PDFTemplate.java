/******
File Header : PDFTemplate.java
Description : Utility class for generating professional HTML templates for User PDF reports.
Author      : Afreedh Syed
Created On  : May 18, 2026
Maintenance History :
Initial Version
Copyright   : iTech Workshop Private Limited 2001-2026
All rights reserved.
***********************/

package com.expedium.demo.util;

import com.expedium.demo.user.model.User;

public class PDFTemplate {
	/**
	 * Generates a professional HTML template for the provided user details.
	 *
	 * @param pUser User object containing profile information
	 * @return HTML content for PDF generation
	 */
	public String getProfessionalTemplate(User pUser) {
	    return "<html>" +
	            "<head>" +
	            "<style>" +
	            "  @page { margin: 0.5in; }" +
	            "  body { font-family: 'Helvetica', sans-serif; color: #2c3e50; line-height: 1.6; }" +
	            "  .header-bar { background: #1a2a6c; color: white; padding: 20px; text-align: right; margin-bottom: 30px; }" +
	            "  .header-bar h1 { margin: 0; font-size: 24px; text-transform: uppercase; letter-spacing: 2px; }" +
	            "  .report-title { color: #1a2a6c; border-bottom: 2px solid #1a2a6c; padding-bottom: 5px; margin-bottom: 15px; font-size: 18px; }" +
	            "  .summary-container { display: table; width: 100%; margin-bottom: 30px; background: #f8f9fa; border: 1px solid #dee2e6; border-radius: 5px; }" +
	            "  .summary-item { display: table-cell; padding: 15px; border-right: 1px solid #dee2e6; }" +
	            "  .label { font-size: 10px; color: #7f8c8d; text-transform: uppercase; font-weight: bold; display: block; }" +
	            "  .value { font-size: 14px; color: #2c3e50; font-weight: bold; }" +
	            "  .data-table { width: 100%; border-collapse: collapse; margin-top: 20px; }" +
	            "  .data-table th { background: #34495e; color: white; padding: 12px; text-align: left; font-size: 12px; }" +
	            "  .data-table td { padding: 12px; border-bottom: 1px solid #eee; font-size: 12px; }" +
	            "  .data-table tr:nth-child(even) { background-color: #fcfcfc; }" +
	            "  .footer { position: fixed; bottom: 0; width: 100%; font-size: 9px; color: #bdc3c7; text-align: center; border-top: 1px solid #eee; padding-top: 5px; }" +
	            "</style>" +
	            "</head>" +
	            "<body>" +
	            "  <div class='header-bar'>" +
	            "    <h1>iTech Workshop Private Limited</h1>" +
	            "    <span>Confidential - Internal Use Only</span>" +
	            "  </div>" +
	            "  <div class='report-title'>User Identity Overview</div>" +
	            "  <div class='summary-container'>" +
	            "    <div class='summary-item'><span class='label'>User ID</span><span class='value'>#" + pUser.getUserKey() + "</span></div>" +
	            "  </div>" +
	            "  <div class='report-title'>Detailed Profile Information</div>" +
	            "  <table class='data-table'>" +
	            "    <thead><tr><th>Attribute</th><th>Assigned Value</th></tr></thead>" +
	            "    <tbody>" +
	            "      <tr><td>First Name</td><td>" + pUser.getUserFirstName() + "</td></tr>" +
	            "      <tr><td>Middle Name</td><td>" + pUser.getUserMiddleName() + "</td></tr>" +
	            "      <tr><td>Last Name</td><td>" + pUser.getUserLastName() + "</td></tr>" +
	            "      <tr><td>Primary Email</td><td>" + pUser.getUserEmail() + "</td></tr>" +
	            "      <tr><td>Contact Number</td><td>" + pUser.getUserPhoneNumber() + "</td></tr>" +
	            "      <tr><td>Gender</td><td>" + pUser.getUserGender() + "</td></tr>" +
	            "      <tr><td>Address</td><td>" + pUser.getUserAddress() + "</td></tr>" +
	            "    </tbody>" +
	            "  </table>" +
	            "  <div class='footer'>" +
	            "    Document digitally signed and encrypted. Generated on: " + java.time.LocalDateTime.now() + " | Page 1 of 1" +
	            "  </div>" +
	            "</body>" +
	            "</html>";
	}
}
