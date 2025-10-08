package com.teletrac.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.teletrac.entity.AuditEntity;
import com.teletrac.entity.RecordEntity;
import com.teletrac.entity.dto.DevicePayload;
import com.teletrac.repository.AuditRepository;
import com.teletrac.repository.RecordRepository;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.format.DateTimeParseException;

@Service
public class RecordService {
    private final RecordRepository recordRepository;
    private final AuditRepository auditRepository;
    private final ObjectMapper mapper = new ObjectMapper();

    public RecordService(RecordRepository recordRepository, AuditRepository auditRepository) {
        this.recordRepository = recordRepository;
        this.auditRepository = auditRepository;
    }

    public RecordEntity save(DevicePayload payload, String raw) throws IllegalArgumentException {
        RecordEntity r = new RecordEntity();
        r.setRecordType(payload.getRecordType());
        r.setDeviceId(payload.getDeviceId());

        try {
            Instant instant = Instant.parse(payload.getEventDateTime());
            r.setEventDateTime(instant);
        } catch (DateTimeParseException ex) {
            throw new IllegalArgumentException("EventDateTime must be ISO-8601");
        }

        r.setFieldA(payload.getFieldA());
        r.setFieldB(payload.getFieldB());
        r.setFieldC(payload.getFieldC());
        r.setRawPayload(raw);
        r.setCreatedAt(Instant.now());
        RecordEntity saved = recordRepository.save(r);

        // Audit
        AuditEntity audit = new AuditEntity();
        audit.setPath("/"); // caller can set exact path if needed
        audit.setStatus(200);
        audit.setPayload(raw);
        audit.setTimestamp(Instant.now());
        auditRepository.save(audit);

        return saved;
    }

    public void audit(String path, int status, String payload) {
        AuditEntity audit = new AuditEntity();
        audit.setPath(path);
        audit.setStatus(status);
        audit.setPayload(payload);
        audit.setTimestamp(Instant.now());
        auditRepository.save(audit);
    }
}
