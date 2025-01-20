package com.scm.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
// Import statements
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

import com.scm.services.impl.SecurityCustomUserDetailService;

@Configuration
public class SecurityConfig {

    @Autowired
    private SecurityCustomUserDetailService userDetailService;

    @Autowired
    private OAuthAuthenticationSuccessHandler handler;

  
    @Bean
    public DaoAuthenticationProvider authenticationProvider() {

        DaoAuthenticationProvider daoAuthenticationProvider = new DaoAuthenticationProvider();
        // user detaisl ka object pass karna hai
        daoAuthenticationProvider.setUserDetailsService(userDetailService);

        // password encoder ka object pass karna hai
        daoAuthenticationProvider.setPasswordEncoder(passwordEncoder());
        return daoAuthenticationProvider;
    }

    /**
     * Configures the security filter chain.
     * 
     * @param httpSecurity the HttpSecurity object
     * @return the SecurityFilterChain
     * @throws Exception if an error occurs
     */
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity httpSecurity) throws Exception {
        httpSecurity.authorizeHttpRequests(authorize -> {
            authorize.requestMatchers("/user/**").authenticated();
            authorize.anyRequest().permitAll();
        });

        httpSecurity.formLogin(formLogin -> {
            formLogin.loginPage("/login")
                    .loginProcessingUrl("/authenticate")
                    .successHandler((request, response, authentication) -> {
                        request.getSession().setAttribute("toastMessage", "Login successfully!");
                        request.getSession().setAttribute("toastType", "success");
                        response.sendRedirect("/user/profile");
                    })
                    .failureHandler((request, response, exception) -> {
                        request.getSession().setAttribute("toastMessage", "Invalid username or password.");
                        request.getSession().setAttribute("toastType", "error");
                        response.sendRedirect("/login?error=true");
                    })
                    .usernameParameter("email")
                    .passwordParameter("password");
        });

        httpSecurity.csrf(AbstractHttpConfigurer::disable);
        httpSecurity.logout(logout -> {
            logout.logoutUrl("/logout")
                    .logoutSuccessHandler((request, response, authentication) -> {
                        request.getSession().setAttribute("toastMessage", "You have been logged out.");
                        request.getSession().setAttribute("toastType", "success");
                        response.sendRedirect("/login?logout=true");
                    });
        });

        //oauth login configuration

        httpSecurity.oauth2Login(oauth->{
            oauth.loginPage("/login");
            oauth.successHandler(handler);
        } );

        return httpSecurity.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
