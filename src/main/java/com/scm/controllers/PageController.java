package com.scm.controllers;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.ResponseBody;

import com.scm.entities.User;
import com.scm.forms.UserForm;
import com.scm.helpers.Message;
import com.scm.helpers.MessageType;
import com.scm.services.UserService;

import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;

@Controller
public class PageController {

    @Autowired
    private UserService userService;

    // Handler method for the home page
    @RequestMapping("/")
    public String index(Model model) {

        return "redirect:/home";
    }

    @PostMapping("/clear-toast-attributes")
    @ResponseBody
    public ResponseEntity<Void> clearToastAttributes(HttpSession session) {
        session.removeAttribute("toastMessage");
        session.removeAttribute("toastType");
        return ResponseEntity.ok().build();
    }

    @RequestMapping("/home")
    public String home(Model model) {
        System.out.println("Home Page");
        // Sending data to the view
        model.addAttribute("name", "This is our Home Page !");
        model.addAttribute("youtube", "learn anything from youtube in one place");
        model.addAttribute("githubrepo", "https://github.com/manishgupta72");
        return "home";
    }

    // Handler method for the about page
    @RequestMapping("/about")
    public String aboutPage(Model model) {
        System.out.println("About page loading");
        model.addAttribute("isLogin", false);
        return "about";
    }

    // Handler method for the services page
    @RequestMapping("/services")
    public String servicesPage() {
        System.out.println("services page loading");
        return "services";
    }

    // Handler method for the contact page
    @RequestMapping("/contact")
    public String contactPage() {
        System.out.println("contact page loading");
        return "contact";
    }

    // Handler method for the login page
    @RequestMapping("/login")
    public String loginPage() {
        System.out.println("login page loading");
        return "login";
    }

    // Handler method for the registration page
    @GetMapping("/register")
    public String registerPage(Model model) {
        UserForm userForm = new UserForm();
        model.addAttribute("userForm", userForm);
        return "register";
    }

    // Handler method for processing the registration form
    @RequestMapping(value = "/do-register", method = RequestMethod.POST)
    public String processRegister(@Valid @ModelAttribute UserForm userForm, BindingResult rBindingResult,
            HttpSession session) {

        if (rBindingResult.hasErrors()) {
            return "register";
        }
        try {
            // Creating a new User entity from the UserForm data
            User user = new User();
            user.setName(userForm.getName());
            user.setEmail(userForm.getEmail());
            user.setPassword(userForm.getPassword());
            user.setAbout(userForm.getAbout());
            user.setPhoneNumber(userForm.getPhoneNumber());
            user.setProfilePic("https://avatar.iran.liara.run/public/19");

            // Saving the user using the UserService
            User savedUser = userService.saveUser(user);

            // Add success message to session
            session.setAttribute("toastMessage", "Successfully Registered!");
            session.setAttribute("toastType", "success");
        } catch (Exception e) {
            // Add error message to session
            session.setAttribute("toastMessage", "Registration Failed! Please try again.");
            session.setAttribute("toastType", "error");
        }

        // Redirect to the desired page
        return "redirect:/login";
    }
}
