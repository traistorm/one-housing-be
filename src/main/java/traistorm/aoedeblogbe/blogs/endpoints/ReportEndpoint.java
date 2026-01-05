package traistorm.aoedeblogbe.blogs.endpoints;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import traistorm.aoedeblogbe.blogs.models.Report;
import traistorm.aoedeblogbe.blogs.services.ReportService;
import traistorm.aoedeblogbe.core.CrudApiEndpoint;

@RestController
@RequestMapping("/api/report")
public class ReportEndpoint extends CrudApiEndpoint<Report, Long> {
    private ReportService reportService;

    public ReportEndpoint(ReportService service) {
        super(service);
        this.reportService = service;
        this.baseUrl = "/api/report";
    }

    @PostMapping("/report-post")
    public void reportPost(@RequestParam Long postId) {
        reportService.reportPost(postId);
    }

    @PreAuthorize("hasAnyAuthority('ROLE_ADMIN')")
    @GetMapping("/get-reports")
    public ResponseEntity<Page<Report>> getReports(@RequestParam Integer page,
                                                   @RequestParam Integer size) {
        return new ResponseEntity<>(reportService.getReports(PageRequest.of(page, size)), HttpStatus.OK);
    }
}
