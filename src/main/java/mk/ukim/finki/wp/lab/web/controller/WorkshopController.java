package mk.ukim.finki.wp.lab.web.controller;

import jakarta.servlet.http.HttpServletRequest;
import lombok.AllArgsConstructor;
import mk.ukim.finki.wp.lab.model.Instructor;
import mk.ukim.finki.wp.lab.model.Workshop;
import mk.ukim.finki.wp.lab.service.InstructorService;
import mk.ukim.finki.wp.lab.service.WorkshopService;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;

@Controller
@RequestMapping("/workshops")
@AllArgsConstructor
public class WorkshopController {
    private final WorkshopService workshopService;
    private final InstructorService instructorService;

    private void checkEditPermission(Long id, Authentication authentication) {
        String username = authentication.getName();

        boolean isAdmin = authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));

        if (!workshopService.canEdit(id, username, isAdmin)) {
            throw new AccessDeniedException("You cannot edit this workshop.");
        }
    }

    @GetMapping
    public String getWorkshopsPage(@RequestParam(required = false) String text,
                                   @RequestParam(required = false) Double maxPrice,
                                   @RequestParam(required = false) Long instructorId,
                                   @RequestParam(required = false) String errorMessage,
                                   HttpServletRequest request,
                                   Model model) {
        List<Workshop> workshops;

        if (instructorId != null) {
            workshops = this.workshopService.findAllByInstructor(instructorId);
        } else if (text != null || maxPrice != null) {
            workshops = this.workshopService.search(text, maxPrice);
        } else {
            workshops = this.workshopService.listAll();
        }

        if (errorMessage != null) {
            model.addAttribute("errorMessage", errorMessage);
        }
        model.addAttribute("workshops", workshops);
        model.addAttribute("maxPrice", maxPrice);
        model.addAttribute("instructors", this.instructorService.findAll());
        model.addAttribute("currentUsername", request.getRemoteUser());
        return "listWorkshops";
    }

    @PostMapping("/add")
    public String saveWorkshop(@RequestParam String title,
                               @RequestParam String category,
                               @RequestParam Double price,
                               @RequestParam Integer capacity,
                               @RequestParam(required = false) Long instructorId,
                               Authentication authentication) {

        boolean isAdmin = authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));

        if (!isAdmin) {
            instructorId = instructorService.findByUsername(authentication.getName())
                    .orElseThrow(() -> new IllegalArgumentException("Instructor not found"))
                    .getId();
        }

        try {
            this.workshopService.create(title, category, price, capacity, instructorId);
        } catch (IllegalArgumentException e) {
            return "redirect:/workshops?errorMessage=" + URLEncoder.encode(e.getMessage(), StandardCharsets.UTF_8);
        }
        return "redirect:/workshops";
    }

    @PostMapping("/edit/{workshopId}")
    public String editWorkshop(@PathVariable Long workshopId,
                               @RequestParam String title,
                               @RequestParam String category,
                               @RequestParam Double price,
                               @RequestParam Integer capacity,
                               @RequestParam(required = false) Long instructorId,
                               Authentication authentication) {
        checkEditPermission(workshopId, authentication);

        boolean isAdmin = authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));

        if (!isAdmin) {
            instructorId = instructorService.findByUsername(authentication.getName())
                    .orElseThrow(() -> new IllegalArgumentException("Instructor not found"))
                    .getId();
        }
        try {
            this.workshopService.update(workshopId, title, category, price, capacity, instructorId);
        } catch (IllegalArgumentException e) {
            return "redirect:/workshops?errorMessage=" + URLEncoder.encode(e.getMessage(), StandardCharsets.UTF_8);
        }
        return "redirect:/workshops";
    }

    @GetMapping("/workshop-form/{id}")
    public String getEditWorkshopForm(@PathVariable Long id,
                                      Authentication authentication,
                                      Model model) {

        checkEditPermission(id, authentication);

        Workshop workshop = this.workshopService.findById(id).orElse(null);
        if (workshop == null) {
            return "redirect:/workshops?errorMessage=WorkshopNotFound";
        }

        model.addAttribute("workshop", workshop);
        model.addAttribute("instructors", this.instructorService.findAll());

        boolean isInstructor = authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_INSTRUCTOR"));

        if (isInstructor) {
            Instructor currentInstructor = instructorService
                    .findByUsername(authentication.getName())
                    .orElseThrow(() -> new IllegalArgumentException("Instructor not found"));

            model.addAttribute("currentInstructor", currentInstructor);
        }

        return "workshop-form";
    }

    @GetMapping("/workshop-form")
    public String getAddWorkshopPage(Model model,
                                     Authentication authentication) {
        model.addAttribute("instructors", this.instructorService.findAll());
        this.instructorService.findByUsername(authentication.getName())
                .ifPresent(instructor -> model.addAttribute("currentInstructor", instructor));
        return "workshop-form";
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/delete/{id}")
    public String deleteWorkshop(@PathVariable Long id) {
        this.workshopService.deleteById(id);
        return "redirect:/workshops";
    }

}
