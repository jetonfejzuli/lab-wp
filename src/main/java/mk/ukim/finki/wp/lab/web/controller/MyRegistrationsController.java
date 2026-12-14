package mk.ukim.finki.wp.lab.web.controller;

import lombok.AllArgsConstructor;
import mk.ukim.finki.wp.lab.service.RegistrationService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@AllArgsConstructor
@RequestMapping("/my-registrations")
public class MyRegistrationsController {

    private final RegistrationService registrationService;

    @GetMapping
    public String getMyRegistrations(Authentication authentication, Model model) {
        model.addAttribute("registrations",
                registrationService.findAllByUsername(authentication.getName()));

        return "my-registrations";
    }
}