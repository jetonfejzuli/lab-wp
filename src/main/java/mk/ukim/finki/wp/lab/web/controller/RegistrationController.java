package mk.ukim.finki.wp.lab.web.controller;

import jakarta.servlet.http.HttpServletRequest;
import lombok.AllArgsConstructor;
import mk.ukim.finki.wp.lab.model.Registration;
import mk.ukim.finki.wp.lab.service.RegistrationService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

@Controller
@RequestMapping("/registration")
@AllArgsConstructor
public class RegistrationController {
    private final RegistrationService registrationService;

    @PostMapping
    public String addRegistration(@RequestParam String workshopTitle,
                                  @RequestParam String participantName,
                                  @RequestParam String participantEmail,
                                  @RequestParam int numSeats,
                                  Authentication authentication,
                                  HttpServletRequest request,
                                  @RequestHeader("User-Agent") String userAgent,
                                  Model model) {

        try {
            Registration registration = this.registrationService.register(workshopTitle,authentication.getName(), participantName, participantEmail, numSeats);
            model.addAttribute("registration", registration);
            model.addAttribute("ipAddress", request.getRemoteAddr());
            model.addAttribute("browser",userAgent);
        } catch (IllegalArgumentException e) {
            return "redirect:/workshops?errorMessage=" + URLEncoder.encode(e.getMessage(), StandardCharsets.UTF_8);
        }
        return "registrationConfirmation";
    }

    @PostMapping("/cancel")
    public String cancelRegistration(
            @RequestParam Long registrationId,
            Authentication authentication) {

        registrationService.cancel(registrationId, authentication.getName());

        return "redirect:/my-registrations";
    }
}
