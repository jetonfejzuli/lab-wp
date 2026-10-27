package mk.ukim.finki.wp.lab.web.servlet;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.AllArgsConstructor;
import mk.ukim.finki.wp.lab.model.Registration;
import mk.ukim.finki.wp.lab.model.Workshop;
import mk.ukim.finki.wp.lab.service.RegistrationService;
import mk.ukim.finki.wp.lab.service.WorkshopService;
import org.thymeleaf.context.WebContext;
import org.thymeleaf.spring6.SpringTemplateEngine;
import org.thymeleaf.web.IWebExchange;
import org.thymeleaf.web.servlet.JakartaServletWebApplication;

import java.io.IOException;
import java.util.List;
import java.util.Optional;


@WebServlet(name = "workshopServlet", urlPatterns = "")
@AllArgsConstructor
public class WorkshopListServlet extends HttpServlet {
    private final WorkshopService workshopService;
    private final RegistrationService registrationService;
    private final SpringTemplateEngine springTemplateEngine;

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        IWebExchange webExchange = JakartaServletWebApplication
                .buildApplication(getServletContext())
                .buildExchange(req, resp);

        WebContext context = new WebContext(webExchange);

        String text = req.getParameter("text");
        String maxPriceParam = req.getParameter("maxPrice");

        if (text != null && text.isBlank()) {
            text = null;
        }
        Double maxPrice = null;
        if (maxPriceParam != null && !maxPriceParam.isBlank()) {
            maxPrice = Double.parseDouble(maxPriceParam);
        }

        List<Workshop> workshops = (text != null || maxPrice != null)
                ? workshopService.search(text, maxPrice)
                : workshopService.listAll();

        context.setVariable("workshops", workshops);
        context.setVariable("errorMessage", req.getParameter("errorMessage"));

        resp.setContentType("text/html;charset=UTF-8");
        springTemplateEngine.process("listWorkshops", context, resp.getWriter());
    }

}
