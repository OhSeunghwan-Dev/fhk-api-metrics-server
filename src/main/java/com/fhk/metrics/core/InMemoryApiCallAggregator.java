package com.fhk.metrics.core;

import lombok.EqualsAndHashCode;
import lombok.Getter;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicReference;
import java.util.concurrent.atomic.LongAdder;

@Component
public class InMemoryApiCallAggregator {

//    private final ConcurrentHashMap<ApiKey, LongAdder> counters = new ConcurrentHashMap<>();
    private final AtomicReference<ConcurrentHashMap<ApiKey, LongAdder>> countersRef = new AtomicReference<>(new ConcurrentHashMap<>());

    private static final ZoneId ZONE = ZoneId.of("Asia/Seoul");


    public void increase(String serviceName, String httpMethod, String path, int status, LocalDateTime requestedAt, Long memberId) {

        ZonedDateTime zdt = requestedAt.atZone(ZONE);
        LocalDateTime date = zdt.toLocalDate().atStartOfDay();
        ApiKey key = new ApiKey(serviceName, httpMethod, path, status, date, memberId);

        countersRef.get()
                .computeIfAbsent(key, k -> new LongAdder())
                .increment();
    }

    public Map<ApiKey, Long> snapshotAndReset() {

        ConcurrentHashMap<ApiKey, LongAdder> oldMap = countersRef.getAndSet(new ConcurrentHashMap<>());
        Map<ApiKey, Long> snapshot = new HashMap<>(oldMap.size());

        oldMap.forEach((k, v) -> snapshot.put(k, v.sum()));

        return snapshot;
    }

    public void mergeBack(Map<ApiKey, Long> delta) {
        ConcurrentHashMap<ApiKey, LongAdder> current = countersRef.get();
        delta.forEach((key, count) -> {
            current.computeIfAbsent(key, k -> new LongAdder()).add(count);
        });
    }

    @Getter
    @EqualsAndHashCode
    public static class ApiKey {
        private final String serviceName;
        private final String httpMethod;
        private final String path;
        private final int status;
        private final LocalDateTime date;
        private final Long memberId;

        public ApiKey(String serviceName, String httpMethod, String path, int status, LocalDateTime date, Long memberId) {
            this.serviceName = serviceName;
            this.httpMethod = httpMethod;
            this.path = path;
            this.status = status;
            this.date = date;
            this.memberId = memberId;
        }
    }
}
