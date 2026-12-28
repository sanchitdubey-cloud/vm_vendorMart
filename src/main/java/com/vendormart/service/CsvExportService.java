package com.vendormart.service;

import com.vendormart.model.CustomerPass;
import com.vendormart.model.FestivalEvent;
import com.vendormart.model.User;
import com.vendormart.model.VendorRegistration;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.util.List;

/**
 * Generates RFC-4180 CSV reports with UTF-8 BOM (for Excel) and formula-injection neutralization.
 */
@Service
public class CsvExportService {

    private static final String UTF8_BOM = "\uFEFF";

    public byte[] exportEvents(List<FestivalEvent> events) {
        StringBuilder sb = new StringBuilder(UTF8_BOM);
        sb.append("Event Code,Title,Category,Theme State,City,State,Start Date,End Date,Total Stalls,Booked Stalls,Stall Fee,Total Passes,Sold Passes,Pass Price,Status,Organizer\n");
        for (FestivalEvent e : events) {
            appendRow(sb,
                    e.getEventCode(), e.getTitle(), e.getCategory(), e.getThemeState(),
                    e.getCity(), e.getState(), e.getStartDate(), e.getEndDate(),
                    e.getTotalStalls(), e.getBookedStallsCount(), e.getStallFee(),
                    e.getTotalPasses(), e.getSoldPassesCount(), e.getPassPrice(),
                    e.getStatus(), e.getOrganizer() != null ? e.getOrganizer().getEmail() : "");
        }
        return sb.toString().getBytes(StandardCharsets.UTF_8);
    }

    public byte[] exportUsers(List<User> users) {
        StringBuilder sb = new StringBuilder(UTF8_BOM);
        sb.append("User Code,Full Name,Email,Phone,Role,Main Admin,Organization/Business,Category,City,State,Pincode,Enabled,Created At\n");
        for (User u : users) {
            String orgOrBiz = u.getBusinessName() != null && !u.getBusinessName().isBlank()
                    ? u.getBusinessName() : (u.getOrganizationName() != null ? u.getOrganizationName() : "");
            appendRow(sb,
                    u.getUniqueUserCode(), u.getFullName(), u.getEmail(), u.getPhone(),
                    u.getRole(), u.isMainAdmin(), orgOrBiz, u.getBusinessCategory(),
                    u.getCity(), u.getState(), u.getPincode(), u.isEnabled(), u.getCreatedAt());
        }
        return sb.toString().getBytes(StandardCharsets.UTF_8);
    }

    public byte[] exportStalls(List<VendorRegistration> stalls) {
        StringBuilder sb = new StringBuilder(UTF8_BOM);
        sb.append("Registration Code,Event,Stall Name,Category,Size,Stall Number,Vendor Name,Vendor Email,Fee Amount,Status,Registered At\n");
        for (VendorRegistration s : stalls) {
            appendRow(sb,
                    s.getRegistrationCode(),
                    s.getEvent() != null ? s.getEvent().getTitle() : "",
                    s.getStallName(), s.getStallCategory(), s.getStallSize(), s.getStallNumber(),
                    s.getVendor() != null ? s.getVendor().getFullName() : "",
                    s.getVendor() != null ? s.getVendor().getEmail() : "",
                    s.getFeeAmount(), s.getStatus(), s.getRegisteredAt());
        }
        return sb.toString().getBytes(StandardCharsets.UTF_8);
    }

    public byte[] exportPasses(List<CustomerPass> passes) {
        StringBuilder sb = new StringBuilder(UTF8_BOM);
        sb.append("Pass ID,Event,Holder Name,Holder Email,Holder Phone,Holder City,Pass Type,Entry Gate,Amount Paid,Status,Issued At\n");
        for (CustomerPass p : passes) {
            appendRow(sb,
                    p.getUniquePassId(),
                    p.getEvent() != null ? p.getEvent().getTitle() : "",
                    p.getHolderName(), p.getHolderEmail(), p.getHolderPhone(), p.getHolderCity(),
                    p.getPassType(), p.getEntryGate(), p.getAmountPaid(), p.getStatus(), p.getIssuedAt());
        }
        return sb.toString().getBytes(StandardCharsets.UTF_8);
    }

    private void appendRow(StringBuilder sb, Object... values) {
        for (int i = 0; i < values.length; i++) {
            if (i > 0) sb.append(',');
            sb.append(escapeCsv(values[i] == null ? "" : values[i].toString()));
        }
        sb.append('\n');
    }

    /**
     * Escapes quotes/commas/newlines and prefixes dangerous spreadsheet formula characters (=, +, -, @).
     */
    String escapeCsv(String raw) {
        String val = raw == null ? "" : raw;
        if (!val.isEmpty()) {
            char first = val.charAt(0);
            if (first == '=' || first == '+' || first == '-' || first == '@' || first == '\t' || first == '\r') {
                val = "'" + val;
            }
        }
        if (val.contains(",") || val.contains("\"") || val.contains("\n") || val.contains("\r")) {
            return "\"" + val.replace("\"", "\"\"") + "\"";
        }
        return val;
    }
}
