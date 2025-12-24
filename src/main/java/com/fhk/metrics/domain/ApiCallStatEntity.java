package com.fhk.metrics.domain;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(
        name = "api_call_stats",
        uniqueConstraints = @UniqueConstraint(
                columnNames = {"stat_date", "service_name", "http_method", "path", "status"}
        )
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ApiCallStatEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "stat_date", nullable = false)
    private LocalDateTime statDate;

    @Column(name = "service_name", nullable = false, length = 50)
    private String serviceName;

    @Column(name = "http_method", nullable = false, length = 10)
    private String httpMethod;

    @Column(name = "path", nullable = false, length = 255)
    private String path;

    @Column(name = "status", nullable = false)
    private Integer status;

    @Column(name = "member_id")
    private Long memberId;

    @Column(name = "count", nullable = false)
    private Long count;
}
