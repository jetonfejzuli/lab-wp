package mk.ukim.finki.wp.lab.web.controller;

import lombok.AllArgsConstructor;
import mk.ukim.finki.wp.lab.model.Registration;
import mk.ukim.finki.wp.lab.model.Workshop;
import mk.ukim.finki.wp.lab.service.WorkshopService;
import mk.ukim.finki.wp.lab.service.RegistrationService;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
@AllArgsConstructor
@RequestMapping("/my-workshops")
public class InstructorDashboardController {

    private final WorkshopService workshopService;
    private final RegistrationService registrationService;

    @GetMapping
    public String showInstructorDashboard(Authentication authentication, Model model) {

        List<Workshop> workshops =
                workshopService.findAllByInstructorUsername(authentication.getName());

        Map<Long, Integer> registrationCounts = new HashMap<>();
        Map<Long, Integer> totalReservedSeats = new HashMap<>();

        for (Workshop workshop : workshops) {
            List<Registration> registrations =
                    registrationService.findAllByWorkshopId(workshop.getId());

            registrationCounts.put(workshop.getId(), registrations.size());

            int reservedSeats = registrations.stream()
                    .mapToInt(Registration::getNumberOfSeats)
                    .sum();

            totalReservedSeats.put(workshop.getId(), reservedSeats);
        }

        model.addAttribute("workshops", workshops);
        model.addAttribute("registrationCounts", registrationCounts);
        model.addAttribute("totalReservedSeats", totalReservedSeats);

        return "myWorkshops";
    }

    @GetMapping("/{id}/participants")
    public String getParticipants(@PathVariable Long id,
                                  Authentication authentication,
                                  Model model) {

        Workshop workshop = workshopService.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Workshop not found"));

        if (!workshopService.canEdit(id, authentication.getName(), false)) {
            throw new AccessDeniedException(
                    "You cannot view participants of this workshop.");
        }

        model.addAttribute("workshop", workshop);
        model.addAttribute("participants",
               this.registrationService.findAllByWorkshopId(id));

        return "workshop-participants";
    }
}