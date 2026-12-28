package com.vendormart.controller;

import com.vendormart.model.CustomerPass;
import com.vendormart.model.FestivalEvent;
import com.vendormart.service.EventService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1")
@Tag(name = "MelaMitra Public API", description = "Read-only public REST endpoints for festival discovery and QR pass verification")
public class PublicApiController {

    private final EventService eventService;

    public PublicApiController(EventService eventService) {
        this.eventService = eventService;
    }

    @GetMapping("/health")
    @Operation(summary = "API health check", description = "Lightweight liveness probe for external monitors.")
    public Map<String, Object> health() {
        return Map.of("status", "UP", "service", "MelaMitra", "apiVersion", "v1");
    }

    @GetMapping("/events")
    @Operation(summary = "List & search festival events", description = "Supports keyword search, category/state filters, sorting, and pagination.")
    public Map<String, Object> listEvents(
            @RequestParam(required = false) String q,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String state,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "12") int size,
            @RequestParam(defaultValue = "date_asc") String sort) {
        Page<FestivalEvent> eventPage = eventService.searchEventsPaged(q, category, state, page, size, sort);
        List<EventSummary> items = eventPage.getContent().stream().map(EventSummary::from).toList();

        Map<String, Object> res = new LinkedHashMap<>();
        res.put("items", items);
        res.put("page", eventPage.getNumber());
        res.put("size", eventPage.getSize());
        res.put("totalElements", eventPage.getTotalElements());
        res.put("totalPages", eventPage.getTotalPages());
        return res;
    }

    @GetMapping("/events/{id}")
    @Operation(summary = "Get festival event details", description = "Returns public details for a single festival event.")
    public ResponseEntity<EventSummary> getEvent(@PathVariable Long id) {
        return eventService.findById(id)
                .map(EventSummary::from)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @GetMapping("/passes/{uniquePassId}/verify")
    @Operation(summary = "Verify a customer QR ID pass", description = "Returns non-sensitive verification metadata for a pass ID.")
    public ResponseEntity<Map<String, Object>> verifyPass(@PathVariable String uniquePassId) {
        CustomerPass pass = eventService.findPassByUniqueId(uniquePassId).orElse(null);
        if (pass == null) {
            return ResponseEntity.status(404).body(Map.of(
                    "valid", false,
                    "passId", uniquePassId,
                    "message", "Pass ID not found."
            ));
        }
        Map<String, Object> res = new LinkedHashMap<>();
        res.put("valid", "ACTIVE".equalsIgnoreCase(pass.getStatus()));
        res.put("passId", pass.getUniquePassId());
        res.put("status", pass.getStatus());
        res.put("holderName", pass.getHolderName());
        res.put("passType", pass.getPassType().name());
        res.put("entryGate", pass.getEntryGate());
        res.put("eventTitle", pass.getEvent() != null ? pass.getEvent().getTitle() : "");
        res.put("eventCode", pass.getEvent() != null ? pass.getEvent().getEventCode() : "");
        return ResponseEntity.ok(res);
    }

    public record EventSummary(
            Long id,
            String eventCode,
            String title,
            String tagline,
            String category,
            String themeState,
            String venueName,
            String city,
            String state,
            LocalDate startDate,
            LocalDate endDate,
            Integer availableStalls,
            Integer totalStalls,
            BigDecimal stallFee,
            Integer availablePasses,
            Integer totalPasses,
            BigDecimal passPrice,
            String status,
            String bannerImage
    ) {
        static EventSummary from(FestivalEvent e) {
            return new EventSummary(
                    e.getId(), e.getEventCode(), e.getTitle(), e.getTagline(),
                    e.getCategory(), e.getThemeState(), e.getVenueName(),
                    e.getCity(), e.getState(), e.getStartDate(), e.getEndDate(),
                    e.getAvailableStalls(), e.getTotalStalls(), e.getStallFee(),
                    e.getAvailablePasses(), e.getTotalPasses(), e.getPassPrice(),
                    e.getStatus().name(), e.getBannerImage()
            );
        }
    }
}
