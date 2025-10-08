package com.teletrac.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.teletrac.entity.RecordEntity;
import com.teletrac.entity.dto.DevicePayload;
import com.teletrac.service.RecordService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
public class DeviceController {

    private final RecordService recordService;
    private final ObjectMapper mapper = new ObjectMapper();

    public DeviceController(RecordService recordService) {
        this.recordService = recordService;
    }

    @PostMapping("/**")
    public ResponseEntity<?> handleAll(HttpServletRequest request,
                                       @Valid @RequestBody DevicePayload payload,
                                       BindingResult bindingResult) throws Exception {

        String path = request.getRequestURI();
        String raw = mapper.writeValueAsString(payload);

        if (bindingResult.hasErrors()) {
            recordService.audit(path, 400, raw);
            return ResponseEntity.badRequest().body(Map.of("error", "Validation failed", "details", bindingResult.getAllErrors()));
        }

        try {
            RecordEntity saved = recordService.save(payload, raw);
        } catch (IllegalArgumentException ex) {
            recordService.audit(path, 400, raw);
            return ResponseEntity.badRequest().body(Map.of("error", ex.getMessage()));
        }

        if (path.endsWith("/nocontent")) {
            recordService.audit(path, 204, raw);
            return ResponseEntity.noContent().build();
        }

        if (path.equals("/echo")) {
            recordService.audit(path, 200, raw);
            return ResponseEntity.ok(payload);
        }

        if (path.equals("/device")) {
            recordService.audit(path, 200, raw);
            return ResponseEntity.ok(Map.of("deviceId", payload.getDeviceId()));
        }

        recordService.audit(path, 400, raw);
        return ResponseEntity.badRequest().body(Map.of("error", "Unsupported endpoint"));
    }
}
