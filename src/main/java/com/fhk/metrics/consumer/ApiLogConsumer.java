package com.fhk.metrics.consumer;

import com.fhk.metrics.core.InMemoryApiCallAggregator;
import com.fhk.metrics.event.ApiLogEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class ApiLogConsumer {

    private final InMemoryApiCallAggregator apiCallAggregator;

    @KafkaListener(
            topics = "fhk.api.log.v1",
            groupId = "fhk-api-metrics",
            containerFactory = "apiLogKafkaListenerContainerFactory"
    )
    public void onMessage(ApiLogEvent event) {

        log.debug("Received ApiLogEvent: {}", event);

        apiCallAggregator.increase(
                event.serviceName(),
                event.httpMethod(),
                event.path(),
                event.status(),
                event.requestedAt(),
                event.memberId()
        );
    }
}
