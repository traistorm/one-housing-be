package traistorm.aoedeblogbe.blogs.endpoints;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.*;
import traistorm.aoedeblogbe.blogs.models.Visit;
import traistorm.aoedeblogbe.blogs.services.VisitService;
import traistorm.aoedeblogbe.core.CrudApiEndpoint;
import traistorm.aoedeblogbe.dtos.VisitByCountryDTO;

import javax.servlet.http.HttpServletRequest;
import java.util.List;

@RestController
@RequestMapping("/api/visit")
public class VisitEndpoint extends CrudApiEndpoint<Visit, Long> {
    Logger logger = LoggerFactory.getLogger(VisitEndpoint.class);

    private VisitService visitService;

    public VisitEndpoint(VisitService service) {
        super(service);
        this.visitService = service;
        this.baseUrl = "/api/visit";
    }

    @PostMapping("/count-visit")
    public void countVisit(HttpServletRequest request) {
        visitService.countVisit(request);
    }

    @GetMapping("/get-visit-by-country")
    public List<VisitByCountryDTO> getVisitByCountry(@RequestParam String date) {
        return visitService.getVisitByCountry(date);
    }
}
