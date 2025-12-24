package com.fhk.metrics.api;

import com.fhk.metrics.domain.ApiCallStatRepository;
import com.fhk.metrics.dto.ApiCallStatResponseDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

@RestController
@RequestMapping("/admin/api-stats")
@RequiredArgsConstructor
public class ApiCallStatsController {

    private final ApiCallStatRepository apiCallStatRepository;

    @GetMapping("/daily")
    public List<ApiCallStatResponseDTO> getStats(@DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from, @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to, String serviceName, String pathPrefix) {
        LocalDateTime fromDateTime = from.atStartOfDay();
        LocalDateTime toDateTime = to.atTime(LocalTime.MAX);

        return apiCallStatRepository.findStatsForPeriod(fromDateTime, toDateTime, serviceName, pathPrefix);
    }
}
