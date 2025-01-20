package com.scm.controllers;

import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

import com.scm.entities.User;
import com.scm.helpers.Helper;
import com.scm.services.UserService;

@ControllerAdvice
public class RootController {

    private Logger logger = org.slf4j.LoggerFactory.getLogger(this.getClass());

    @Autowired
    private UserService userService;

    @ModelAttribute
    public void addLoggedInUserInformation(Model model, Authentication authentication) {

        if (authentication == null) {
            return;
        }
        System.out.println("Adding logged in user information");
        // String userName = principal.getName();
        String userName = Helper.getEmailOfLoggedInUser(authentication);
        logger.info("USERNAME: " + userName);
        // System.out.println("USERNAME: " + userName);
        User user = userService.getUserByEmail(userName);

        System.out.println("USER: " + user);
        // logger.info("email: " + user.getEmail());
        model.addAttribute("loggedInUser", user);

    }
}
