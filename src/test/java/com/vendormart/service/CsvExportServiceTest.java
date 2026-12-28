package com.vendormart.service;

import com.vendormart.model.EventStatus;
import com.vendormart.model.FestivalEvent;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class CsvExportServiceTest {

    private final CsvExportService service = new CsvExportService();

    @Test
    void neutralizesSpreadsheetFormulaInjection() {
        assertEquals("'=SUM(A1:A2)", service.escapeCsv("=SUM(A1:A2)"));
        assertEquals("'+cmd", service.escapeCsv("+cmd"));
        assertEquals("'@evil", service.escapeCsv("@evil"));
        assertEquals("\"Jaipur, Rajasthan\"", service.escapeCsv("Jaipur, Rajasthan"));
    }

    @Test
    void exportsEventsWithUtf8BomAndHeaders() {
        FestivalEvent ev = new FestivalEvent();
        ev.setEventCode("BHF-2026-TEST");
        ev.setTitle("Diwali, Craft Fair");
        ev.setCategory("Handicrafts");
        ev.setThemeState("Rajasthan");
        ev.setCity("Jaipur");
        ev.setState("Rajasthan");
        ev.setStartDate(LocalDate.of(2026, 11, 1));
        ev.setEndDate(LocalDate.of(2026, 11, 5));
        ev.setTotalStalls(50);
        ev.setAvailableStalls(40);
        ev.setStallFee(new BigDecimal("3500"));
        ev.setTotalPasses(500);
        ev.setAvailablePasses(450);
        ev.setPassPrice(new BigDecimal("199"));
        ev.setStatus(EventStatus.OPEN);

        String csv = new String(service.exportEvents(List.of(ev)), StandardCharsets.UTF_8);
        assertTrue(csv.startsWith("\uFEFFEvent Code,Title,"));
        assertTrue(csv.contains("BHF-2026-TEST,\"Diwali, Craft Fair\""));
        assertTrue(csv.contains(",10,3500,500,50,199,OPEN,"));
    }
}
