package traistorm.aoedeblogbe.blogs.services;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import traistorm.aoedeblogbe.blogs.models.Visit;
import traistorm.aoedeblogbe.blogs.repositories.VisitRepository;
import traistorm.aoedeblogbe.core.CrudService;
import traistorm.aoedeblogbe.dtos.VisitByCountryDTO;
import traistorm.aoedeblogbe.dtos.VisitCountDTO;
import traistorm.aoedeblogbe.dtos.VisitCountDateDTO;

import javax.servlet.http.HttpServletRequest;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;

@Service
public class VisitService extends CrudService<Visit, Long> {
    @Value("${python-utils-service-base-url}")
    private String pythonUtilsServiceBaseUrl;

    private VisitRepository visitRepository;

    @Autowired
    public void setVisitRepository(VisitRepository visitRepository) {
        this.repository = this.visitRepository = visitRepository;
    }

    public void countVisit(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        String userAgent = request.getHeader("User-Agent");
        LocalDate currentDate = LocalDate.now(ZoneId.of("Asia/Ho_Chi_Minh"));

        // Định dạng theo dd/MM/yyyy
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        String formattedDate = currentDate.format(formatter);

        List<Visit> visits = visitRepository.findAllByDateAndIpAndUserAgent(formattedDate, ip, userAgent);
        if (Objects.nonNull(visits) && visits.isEmpty()) {
            Visit visit = new Visit(formattedDate, ip, null, userAgent);
            if (Objects.nonNull(ip)) {
                // Call API get country from IP
                String country = getCountryByIp(ip);
                if (Objects.nonNull(country)) {
                    visit.setCountry(country);
                } else {
                    visit.setCountry("Unknown");
                }
            }
            create(visit);
        }
    }

    public String getCountryByIp(String ipAddress) {
        RestTemplate restTemplate = new RestTemplate();
        String url = pythonUtilsServiceBaseUrl + "/api/get-country?ip=" + ipAddress;
        ResponseEntity<String> response = restTemplate.getForEntity(url, String.class);

        try {
            ObjectMapper objectMapper = new ObjectMapper();
            JsonNode jsonNode = objectMapper.readTree(response.getBody());

            if (response.getStatusCode().is2xxSuccessful()) {
                String country = jsonNode.get("country").asText();
                return country;
            } else {
                return null;
            }
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    public List<VisitByCountryDTO> getVisitByCountry(String date) {
        return visitRepository.getVisitByCountry(date);
    }

    public VisitCountDTO getVisitCountDate() {
        VisitCountDTO visitCountDTO = new VisitCountDTO();
        Pageable pageable = PageRequest.of(0, 10);
        List<VisitCountDateDTO> visitCountDateDTOS = visitRepository.getVisitCountDate(pageable);
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        visitCountDateDTOS.sort(Comparator.comparing(dto -> LocalDate.parse(dto.getDate(), formatter)));
        visitCountDTO.setVisitCountDates(visitCountDateDTOS);
        visitCountDTO.setTotalVisit(visitRepository.count());
        return visitCountDTO;
    }
}
