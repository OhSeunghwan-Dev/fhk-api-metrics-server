package com.fhk.metrics.core;

import com.fhk.metrics.domain.ApiCallStatRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;

@Component
@RequiredArgsConstructor
@Slf4j
public class ApiCallStatsFlusher {

    private final InMemoryApiCallAggregator inMemoryApiCallAggregator;

    private final ApiCallStatRepository apiCallStatRepository;

    /** 5초마다 flush */
    @Scheduled(fixedDelay = 5000)
    @Transactional
    public void flush() {

        Map<InMemoryApiCallAggregator.ApiKey, Long> snapshot = inMemoryApiCallAggregator.snapshotAndReset();

        if (snapshot.isEmpty()) {
            return;
        }

        log.debug("Flushing {} api call stats", snapshot.size());

        try {
            snapshot.forEach((key, delta) -> {
                apiCallStatRepository.increaseBulk(
                        key.getDate(),
                        key.getServiceName(),
                        key.getHttpMethod(),
                        key.getPath(),
                        key.getStatus(),
                        key.getMemberId(),
                        delta
                );
            });
        } catch (Exception e) {
            // DB 쓰기 실패 시, 스냅샷 내용을 다시 메모리에 되돌려 넣기
            log.error("Failed to flush api call stats. Merging snapshot back to memory.", e);
            inMemoryApiCallAggregator.mergeBack(snapshot);

            // 트랜잭션 롤백을 위해 예외를 다시 던짐 (선택)
            throw e;
        }
    }
}
