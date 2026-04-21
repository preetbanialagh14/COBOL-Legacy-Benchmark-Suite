package com.clbs.reporting.service;

import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * In-memory registry for asynchronous report-generation jobs triggered via
 * {@code POST /api/reports/generate}. Replaces the JCL-based batch trigger
 * of the legacy {@code RPTPOS}, {@code RPTAUD}, and {@code RPTSTA} jobs.
 */
@Component
public class ReportJobRegistry {

    private final Map<String, Job> jobs = new ConcurrentHashMap<>();

    public Job submit(String kind) {
        String id = UUID.randomUUID().toString();
        Job job = new Job(id, kind, Status.QUEUED, Instant.now(), null, null);
        jobs.put(id, job);
        return job;
    }

    public Job running(String id) {
        return update(id, j -> new Job(j.id(), j.kind(), Status.RUNNING, j.submitted(),
                Instant.now(), null));
    }

    public Job complete(String id) {
        return update(id, j -> new Job(j.id(), j.kind(), Status.COMPLETED, j.submitted(),
                j.started(), Instant.now()));
    }

    public Job fail(String id, String message) {
        return update(id, j -> new Job(j.id(), j.kind(), Status.FAILED, j.submitted(),
                j.started(), Instant.now(), message));
    }

    public Optional<Job> find(String id) {
        return Optional.ofNullable(jobs.get(id));
    }

    private Job update(String id, java.util.function.UnaryOperator<Job> mutator) {
        Job updated = jobs.computeIfPresent(id, (key, existing) -> mutator.apply(existing));
        if (updated == null) {
            throw new IllegalArgumentException("Unknown job id: " + id);
        }
        return updated;
    }

    public enum Status {
        QUEUED, RUNNING, COMPLETED, FAILED
    }

    public record Job(String id, String kind, Status status, Instant submitted,
                      Instant started, Instant finished, String error) {
        public Job(String id, String kind, Status status, Instant submitted,
                   Instant started, Instant finished) {
            this(id, kind, status, submitted, started, finished, null);
        }
    }
}
