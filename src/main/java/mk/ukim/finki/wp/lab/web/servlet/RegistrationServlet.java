package mk.ukim.finki.wp.lab.web.servlet;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.AllArgsConstructor;
import mk.ukim.finki.wp.lab.model.Registration;
import mk.ukim.finki.wp.lab.service.RegistrationService;
import org.thymeleaf.context.WebContext;
import org.thymeleaf.spring6.SpringTemplateEngine;
import org.thymeleaf.web.IWebExchange;
import org.thymeleaf.web.servlet.JakartaServletWebApplication;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

@WebServlet(name = "registrationServlet",urlPatterns = "/registration")
@AllArgsConstructor
public class RegistrationServlet extends HttpServlet {
    private final RegistrationService registrationService;
    private final SpringTemplateEngine springTemplateEngine;

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String workshopTitle = req.getParameter("workshopTitle");
        String name = req.getParameter("participantName");
        String email = req.getParameter("participantEmail");

        Registration registration;
        try {
            int numSeats = Integer.parseInt(req.getParameter("numSeats"));
            registration = registrationService.register(workshopTitle, name, email, numSeats);
        } catch (IllegalArgumentException e) { // NumberFormatException is a subclass
            resp.sendRedirect("/?errorMessage="
                    + URLEncoder.encode(e.getMessage(), StandardCharsets.UTF_8));
            return;
        }

        IWebExchange webExchange = JakartaServletWebApplication
                .buildApplication(getServletContext())
                .buildExchange(req, resp);
        WebContext context = new WebContext(webExchange);

        context.setVariable("registration", registration);
        context.setVariable("ipAddress", req.getRemoteAddr());
        context.setVariable("browser", req.getHeader("User-Agent"));

        resp.setContentType("text/html; charset=UTF-8");
        springTemplateEngine.process("registrationConfirmation", context, resp.getWriter());
    }
}