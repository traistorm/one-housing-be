package traistorm.aoedeblogbe.blogs.endpoints;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import traistorm.aoedeblogbe.blogs.models.Post;
import traistorm.aoedeblogbe.blogs.services.CommentService;
import traistorm.aoedeblogbe.blogs.services.PostService;
import traistorm.aoedeblogbe.blogs.services.ReportService;
import traistorm.aoedeblogbe.blogs.services.VisitService;
import traistorm.aoedeblogbe.dtos.*;

import java.util.List;

@RestController
@RequestMapping("/api/dashboard")
public class DashboardEndpoint {
    Logger logger = LoggerFactory.getLogger(DashboardEndpoint.class);

    private VisitService visitService;

    private PostService postService;

    private ReportService reportService;

    public DashboardEndpoint(VisitService visitService, PostService postService, ReportService reportService) {
        this.visitService = visitService;
        this.postService = postService;
        this.reportService = reportService;
    }

    @PreAuthorize("hasAnyAuthority('ROLE_ADMIN')")
    @GetMapping("/get-visit-by-country")
    public List<VisitByCountryDTO> getVisitByCountry(@RequestParam String date) {
        return visitService.getVisitByCountry(date);
    }

    @PreAuthorize("hasAnyAuthority('ROLE_ADMIN')")
    @GetMapping("/get-top-article-view-count")
    public ArticleViewCountDTO getTopArticleViewCount() {
        return postService.getTopArticleViewCount();
    }

    @PreAuthorize("hasAnyAuthority('ROLE_ADMIN')")
    @GetMapping("/get-visit-count-date")
    public VisitCountDTO getVisitCountDate() {
        return visitService.getVisitCountDate();
    }

    @PreAuthorize("hasAnyAuthority('ROLE_ADMIN')")
    @GetMapping("/get-report-data-count")
    public List<ReportDataCountDTO> getReportDataCount() {
        return reportService.getReportDataCount();
    }
}
