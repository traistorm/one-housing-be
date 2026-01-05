package traistorm.aoedeblogbe.blogs.services;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import traistorm.aoedeblogbe.blogs.models.Report;
import traistorm.aoedeblogbe.blogs.repositories.ReportRepository;
import traistorm.aoedeblogbe.constants.ReportType;
import traistorm.aoedeblogbe.core.CrudService;
import traistorm.aoedeblogbe.dtos.ReportCountDTO;
import traistorm.aoedeblogbe.dtos.ReportDataCountDTO;

import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Objects;

@Service
public class ReportService extends CrudService<Report, Long> {
    private ReportRepository reportRepository;

    public ReportService(ReportRepository reportRepository) {
        this.repository = this.reportRepository = reportRepository;
    }

    public void reportPost(Long postId) {
        Report report = new Report();
        report.setType(ReportType.REPORT_POST_TYPE);
        report.setParentId(postId);
        // Set date
        LocalDate currentDate = LocalDate.now(ZoneId.of("Asia/Ho_Chi_Minh"));

        // Định dạng theo dd/MM/yyyy
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        String formattedDate = currentDate.format(formatter);
        Report oldReport = reportRepository.findByTypeAndParentIdAndDate(ReportType.REPORT_POST_TYPE, postId, formattedDate);
        if (Objects.isNull(oldReport)) {
            report.setDate(formattedDate);
            create(report);
        }
    }

    public Page<Report> getReports(Pageable pageable) {
        return reportRepository.getReports(pageable);
    }

    public List<ReportDataCountDTO> getReportDataCount() {
        return reportRepository.getReportDataCount();
    }
}
