package com.scm.config;

import java.io.IOException;
import java.util.List;
import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.security.oauth2.core.user.DefaultOAuth2User;
import org.springframework.security.web.DefaultRedirectStrategy;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import com.scm.entities.Providers;
import com.scm.entities.User;
import com.scm.helpers.AppConstants;
import com.scm.repositories.UserRepo;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class OAuthAuthenticationSuccessHandler implements AuthenticationSuccessHandler {

    Logger logger = LoggerFactory.getLogger(OAuthAuthenticationSuccessHandler.class);

    @Autowired
    private UserRepo userRepo;

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response,
            Authentication authentication) throws IOException, ServletException {

        logger.info("OAuthAuthenicationSuccessHandler");

        // identify the provider

        var oauth2AuthenticationToken = (OAuth2AuthenticationToken) authentication;

        String providerClientId = oauth2AuthenticationToken.getAuthorizedClientRegistrationId();

        logger.info("Provider: " + providerClientId);

        var oauth2User = (DefaultOAuth2User) authentication.getPrincipal();

        oauth2User.getAttributes().forEach((key, value) -> {
            logger.info("{}=>{}", key, value);
        });
        User user = new User();
        user.setUserId(UUID.randomUUID().toString());
        user.setRoles(List.of(AppConstants.ROLE_USER));
        user.setEmailVerified(true);
        user.setEnabled(true);
        user.setPassword("dummy");
        if (providerClientId.equals("google")) {
            // google attributes

            user.setEmail(oauth2User.getAttribute("email").toString());
            user.setName(oauth2User.getAttribute("name").toString());
            user.setProfilePic(oauth2User.getAttribute("picture").toString());
            user.setPassword("password");
            user.setProviderId(oauth2User.getName());
            user.setProvider(Providers.GOOGLE);
            user.setAbout("This is created using google oauth2");

            userRepo.findByEmail(oauth2User.getAttribute("email")).ifPresentOrElse(user2 -> {
                logger.info("User already exists");
            }, () -> {
                userRepo.save(user);
                logger.info("user saved", user.getEmail());
            });

        } else if (providerClientId.equals("github")) {
            // github attributes
            user.setEmail(oauth2User.getAttribute("login").toString());
            user.setName(oauth2User.getAttribute("name").toString());
            user.setProfilePic(oauth2User.getAttribute("avatar_url").toString());
            user.setPassword("password");
            user.setProviderId(oauth2User.getName());
            user.setProvider(Providers.GITHUB);
            user.setAbout(oauth2User.getAttribute("bio").toString());
            userRepo.findByEmail(oauth2User.getAttribute("login")).ifPresentOrElse(user2 -> {
                logger.info("User already exists");
            }, () -> {
                userRepo.save(user);
                logger.info("user saved", user.getEmail());
            });
        } else {
            // if error occurs
            logger.info("OAuth2 Unknown provider");
            request.getSession().setAttribute("toastMessage", "Unknown OAuth2 provider");
            request.getSession().setAttribute("toastType", "error");
        }
        // Set a success toast message
        request.getSession().setAttribute("toastMessage", "Authentication successful!");
        request.getSession().setAttribute("toastType", "success");

        // facebook
        // facebook attributes

        new DefaultRedirectStrategy().sendRedirect(request, response, "/user/profile");

    }

}
