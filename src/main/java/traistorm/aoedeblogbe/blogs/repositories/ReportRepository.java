package traistorm.aoedeblogbe.blogs.repositories;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import traistorm.aoedeblogbe.blogs.models.Report;
import traistorm.aoedeblogbe.core.CustomJpaRepository;
import traistorm.aoedeblogbe.dtos.ReportDataCountDTO;
import traistorm.aoedeblogbe.sql.SQL_REPORT;

import java.util.List;

@Repository
public interface ReportRepository extends CustomJpaRepository<Report, Long> {
    Report findByTypeAndParentIdAndDate(Integer type, Long parentId, String date);

    @Query("Select new Report (r.id, r.type, r.parentId, r.date) from Report r")
    Page<Report> getReports(Pageable pageable);

    @Query(value = SQL_REPORT.GET_REPORT_Data_COUNT, nativeQuery = true)
    List<ReportDataCountDTO> getReportDataCount();
}
