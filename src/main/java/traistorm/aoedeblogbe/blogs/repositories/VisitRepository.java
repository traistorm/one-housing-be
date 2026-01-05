package traistorm.aoedeblogbe.blogs.repositories;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import traistorm.aoedeblogbe.blogs.models.Visit;
import traistorm.aoedeblogbe.core.CustomJpaRepository;
import traistorm.aoedeblogbe.dtos.VisitByCountryDTO;
import traistorm.aoedeblogbe.dtos.VisitCountDateDTO;
import traistorm.aoedeblogbe.sql.SQLVisit;

import java.util.List;

@Repository
public interface VisitRepository extends CustomJpaRepository<Visit, Long> {
    List<Visit> findAllByDateAndIpAndUserAgent(String date, String ip, String userAgent);

    @Query(value = SQLVisit.GET_VISIT_BY_COUNTRY, nativeQuery = true)
    List<VisitByCountryDTO> getVisitByCountry(String date);

    @Query(value = SQLVisit.GET_VISIT_COUNT_DATE, nativeQuery = true)
    List<VisitCountDateDTO> getVisitCountDate(Pageable pageable);
}
