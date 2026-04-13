package com.v2.portalnewversion;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * Controller for handling login page requests
 */
@Controller
public class LoginController {

    /**
     * Serves the login page at the root path
     */
    @GetMapping("/")
    public String index() {
        return "redirect:/login.html";
    }

    /**
     * Serves the login page at /login path
     */
    @GetMapping("/login")
    public String login() {
        return "redirect:/login.html";
    }
}
