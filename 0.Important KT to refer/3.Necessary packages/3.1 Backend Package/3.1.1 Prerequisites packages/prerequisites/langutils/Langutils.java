package kw.kng.prerequisites.langutils;

import jakarta.servlet.http.HttpServletRequest;

import org.springframework.stereotype.Component;
import org.springframework.web.util.UriComponentsBuilder;


@Component 
public class Langutils {

	
	public String createUrlWithLang(HttpServletRequest request, String lang) {
	    UriComponentsBuilder uriBuilder = UriComponentsBuilder.fromUriString(request.getRequestURL().toString());
	    
	    // Add all current parameters, excluding 'lang'
	    request.getParameterMap().forEach((key, values) -> {
	        if (!"lang".equals(key)) {
	            for (String value : values) {
	                uriBuilder.queryParam(key, value);
	            }
	        }
	    });
	    
	    // Add or replace the 'lang' parameter
	    uriBuilder.queryParam("lang", lang);
	    
	    return uriBuilder.build().encode().toString(); // Ensure encoding in case of special characters
	}
	
	
}


/*
 * ====================================================================================================
 * ABOUT THIS FILE
 * ====================================================================================================
 *
 * PURPOSE
 *   Builds a link to the CURRENT page with a different language, keeping every other query parameter.
 *       request: /patients?page=2&lang=en      createUrlWithLang(request, "ar")
 *       result : http://host/patients?page=2&lang=ar
 *
 * HOW IT WORKS
 *   - UriComponentsBuilder (Spring) builds URLs safely instead of string concatenation.
 *   - All existing parameters except "lang" are copied, then lang is added with the new value.
 *   - build().encode() percent-encodes special characters (spaces, Arabic letters) so the link is valid.
 *
 * SPRING 6 / 7 NOTE
 *   UriComponentsBuilder.fromHttpUrl(...) was removed in Spring Framework 7; this class correctly
 *   uses fromUriString(...).
 *
 * USED BY
 *   LangutilService (server-rendered pages only).
 */
