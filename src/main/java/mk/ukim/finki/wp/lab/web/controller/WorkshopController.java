package mk.ukim.finki.wp.lab.web.controller;

import lombok.AllArgsConstructor;
import mk.ukim.finki.wp.lab.model.Workshop;
import mk.ukim.finki.wp.lab.service.InstructorService;
import mk.ukim.finki.wp.lab.service.WorkshopService;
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

    @GetMapping
    public String getWorkshopsPage(@RequestParam(required = false) String text,
                                   @RequestParam(required = false) Double maxPrice,
                                   @RequestParam(required = false) Long instructorId,
                                   @RequestParam(required = false) String errorMessage,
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
        return "listWorkshops";
    }

    @PostMapping("/add")
    public String saveWorkshop(@RequestParam String title,
                               @RequestParam String category,
                               @RequestParam Double price,
                               @RequestParam Integer capacity,
                               @RequestParam Long instructorId) {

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
                               @RequestParam Long instructorId) {
        try {
            this.workshopService.update(workshopId, title, category, price, capacity, instructorId);
        } catch (IllegalArgumentException e) {
            return "redirect:/workshops?errorMessage=" + URLEncoder.encode(e.getMessage(), StandardCharsets.UTF_8);
        }
        return "redirect:/workshops";
    }

    @GetMapping("/workshop-form/{id}")
    public String getEditWorkshopForm(@PathVariable Long id, Model model) {
        Workshop workshop = this.workshopService.findById(id).orElse(null);
        if (workshop == null) {
            return "redirect:/workshops?errorMessage=WorkshopNotFound";
        }
        model.addAttribute("workshop", workshop);
        model.addAttribute("instructors", this.instructorService.findAll());

        return "workshop-form";
    }

    @GetMapping("/workshop-form")
    public String getAddWorkshopPage(Model model) {
        model.addAttribute("instructors", this.instructorService.findAll());
        return "workshop-form";
    }

    @PostMapping("/delete/{id}")
    public String deleteWorkshop(@PathVariable Long id) {
        this.workshopService.deleteById(id);
        return "redirect:/workshops";
    }

}
