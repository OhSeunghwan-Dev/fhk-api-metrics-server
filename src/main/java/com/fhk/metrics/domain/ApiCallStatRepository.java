package com.fhk.metrics.domain;

import com.fhk.metrics.dto.ApiCallStatResponseDTO;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface ApiCallStatRepository extends JpaRepository<ApiCallStatEntity, Long> {

    @Modifying
    @Query(value = """
        INSERT INTO api_call_stats (stat_date, service_name, http_method, path, status, count)
        VALUES (:statDate, :serviceName, :httpMethod, :path, :status, :delta)
        ON DUPLICATE KEY UPDATE count = count + :delta
        """, nativeQuery = true)
    void increaseBulk(
            @Param("statDate") LocalDateTime statDate,
            @Param("serviceName") String serviceName,
            @Param("httpMethod") String httpMethod,
            @Param("path") String path,
            @Param("status") int status,
            @Param("memberId") Long memberId,
            @Param("delta") long delta
    );

    @Query("""
        select new com.fhk.metrics.dto.ApiCallStatResponseDTO(
            s.statDate,
            s.serviceName,
            s.httpMethod,
            s.path,
            s.status,
            s.memberId,
            s.count
        )
        from ApiCallStatEntity s
        where s.statDate between :from and :to
          and (:serviceName is null or s.serviceName = :serviceName)
          and (:pathPrefix is null or s.path like concat(:pathPrefix, '%'))
          and (:memberId is null or s.memberId = :memberId)
        order by s.statDate desc, s.serviceName asc, s.httpMethod asc, s.path asc
        """)
    List<ApiCallStatResponseDTO> findStatsForPeriod(
            @Param("from") LocalDateTime from,
            @Param("to") LocalDateTime to,
            @Param("serviceName") String serviceName,
            @Param("pathPrefix") String pathPrefix
    );
}
