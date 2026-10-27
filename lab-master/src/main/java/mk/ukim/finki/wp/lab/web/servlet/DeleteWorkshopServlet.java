package mk.ukim.finki.wp.lab.web.servlet;


import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.AllArgsConstructor;
import mk.ukim.finki.wp.lab.model.Workshop;
import mk.ukim.finki.wp.lab.service.RegistrationService;
import mk.ukim.finki.wp.lab.service.WorkshopService;
import org.thymeleaf.spring6.SpringTemplateEngine;

import java.io.IOException;
import java.util.Optional;

@WebServlet(name="DeleteWorkshopServlet",urlPatterns = "/delete")
@AllArgsConstructor
public class DeleteWorkshopServlet extends HttpServlet {

    private final WorkshopService workshopService;
    private final RegistrationService registrationService;

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String title = req.getParameter("title");

        Optional<Workshop> workshop = workshopService.listAll().stream()
                .filter(w -> w.getTitle().equals(title)).findAny();

        if (workshop.isPresent()) {
            this.workshopService.delete(title);
            this.registrationService.delete(title);
            resp.sendRedirect("/");
        }

    }
}
