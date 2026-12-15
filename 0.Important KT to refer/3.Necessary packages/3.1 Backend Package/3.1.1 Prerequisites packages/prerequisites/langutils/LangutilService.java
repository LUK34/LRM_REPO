package kw.kng.prerequisites.langutils;

import jakarta.servlet.http.HttpServletRequest;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.ui.Model;

@Service
public class LangutilService {
    private final Langutils langutils;
    private static final Logger log = LoggerFactory.getLogger(LangutilService.class);

    @Autowired
    public LangutilService(Langutils langutils) {
        this.langutils = langutils;
    }

    public void configureLanguage(HttpServletRequest request, Model model) 
    {
    	
        String lang = request.getParameter("lang");
        if (lang != null && !lang.isEmpty()) {
            // Directly use and set the 'lang' parameter if it's provided in the request
      
        	request.getSession().setAttribute("lang", lang);
            
        } else {
            // Retrieve from session if not provided in the current request
            lang = (String) request.getSession().getAttribute("lang");
            if (lang == null) {
                lang = "#"; // Default to English if not found
            	//lang = "ar";
            }
        }

        String urlWithArabic = langutils.createUrlWithLang(request, "ar");
        String urlWithEnglish = langutils.createUrlWithLang(request, "en");

        model.addAttribute("urlWithArabic", urlWithArabic);
        model.addAttribute("urlWithEnglish", urlWithEnglish);
        model.addAttribute("currentLang", lang); // Ensure 'currentLang' is updated based on the logic above

        log.info("Language set to: {}", lang);
    }
}


/*
 * ====================================================================================================
 * ABOUT THIS FILE
 * ====================================================================================================
 *
 * PURPOSE
 *   For SERVER-RENDERED pages (Thymeleaf / JSP): decides the page language from a "lang" request
 *   parameter or the HTTP session, remembers it in the session, and adds to the Spring MVC Model:
 *       urlWithArabic, urlWithEnglish   links to the same page with lang=ar / lang=en
 *       currentLang                     the chosen language ("#" when none was chosen yet)
 *
 * HOW TO USE (in a @Controller that returns a view)
 *       @GetMapping("/patients")
 *       public String list(HttpServletRequest request, Model model) {
 *           langutilService.configureLanguage(request, model);
 *           return "patients/list";
 *       }
 *
 * WHEN NOT TO USE
 *   This project's backend is a stateless REST API (JWT tokens, no HTTP session) with a React frontend
 *   that handles the language itself. request.getSession() CREATES a session, which a stateless API
 *   should avoid; do not call this from @RestController classes.
 *
 * NOTES
 *   - Constructor injection with @Autowired: since Spring 4.3 @Autowired is optional when a class has a
 *     single constructor.
 *   - The "lang" value comes from the user: only compare it with known values ("ar", "en"); never write
 *     it unchecked into HTML or SQL.
 */
