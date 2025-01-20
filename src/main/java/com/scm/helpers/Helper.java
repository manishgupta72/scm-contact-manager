package com.scm.helpers;

import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.security.oauth2.core.user.OAuth2User;

public class Helper {

    public static String getEmailOfLoggedInUser(Authentication authentication) {

        // agar email id passwrod se login kiya hai to : email kaise nikalenge

        if (authentication instanceof OAuth2AuthenticationToken) {

            var aOAuth2AuthenticationToken = (OAuth2AuthenticationToken) authentication;
            var clientId = aOAuth2AuthenticationToken.getAuthorizedClientRegistrationId();

            var oauth2User = (OAuth2User) authentication.getPrincipal();

            String username="";
            if (clientId.equalsIgnoreCase("google")) {
                // google se login kiya hai
                // sign with google

                System.out.println("Google se login kiya hai");
                username=oauth2User.getAttribute("email").toString();

            } else if (clientId.equalsIgnoreCase("github")) {
                // github se login kiya hai
                // sign with github
                System.out.println("Github se login kiya hai");
                username=oauth2User.getAttribute("login").toString();
            }
            return username;

        } else {
            System.out.println("Getting data from local database");
            return authentication.getName();
        }

    }
}
