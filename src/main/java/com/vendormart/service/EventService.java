package com.vendormart.service;

import com.vendormart.dto.EventForm;
import com.vendormart.dto.PassBookingForm;
import com.vendormart.dto.StallRegistrationForm;
import com.vendormart.model.*;
import com.vendormart.repository.CustomerPassRepository;
import com.vendormart.repository.FestivalEventRepository;
import com.vendormart.repository.VendorRegistrationRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.security.SecureRandom;
import java.time.Year;
import java.util.List;
import java.util.Optional;

@Service
public class EventService {

    private static final SecureRandom RANDOM = new SecureRandom();
    private static final String ALPHANUM = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";

    private final FestivalEventRepository eventRepository;
    private final VendorRegistrationRepository vendorRegistrationRepository;
    private final CustomerPassRepository customerPassRepository;
    private final EmailService emailService;

    @Value("${app.base-url:http://localhost:8080}")
    private String appBaseUrl;

    public EventService(FestivalEventRepository eventRepository,
                        VendorRegistrationRepository vendorRegistrationRepository,
                        CustomerPassRepository customerPassRepository,
                        EmailService emailService) {
        this.eventRepository = eventRepository;
        this.vendorRegistrationRepository = vendorRegistrationRepository;
        this.customerPassRepository = customerPassRepository;
        this.emailService = emailService;
    }

    public List<FestivalEvent> getAllEvents() {
        return eventRepository.findAllByOrderByStartDateAsc();
    }

    public List<FestivalEvent> searchEvents(String q, String category, String state) {
        return eventRepository.searchEvents(
                q == null ? "" : q.trim(),
                category == null ? "" : category.trim(),
                state == null ? "" : state.trim()
        );
    }

    public Page<FestivalEvent> searchEventsPaged(String q, String category, String state,
                                                 int page, int size, String sortKey) {
        Sort sort = switch (sortKey == null ? "date_asc" : sortKey) {
            case "price_asc" -> Sort.by(Sort.Direction.ASC, "passPrice");
            case "price_desc" -> Sort.by(Sort.Direction.DESC, "passPrice");
            case "title_asc" -> Sort.by(Sort.Direction.ASC, "title");
            case "newest" -> Sort.by(Sort.Direction.DESC, "createdAt");
            default -> Sort.by(Sort.Direction.ASC, "startDate");
        };
        int safePage = Math.max(0, page);
        int safeSize = Math.min(Math.max(1, size), 48);
        Pageable pageable = PageRequest.of(safePage, safeSize, sort);
        return eventRepository.searchEventsPaged(
                q == null ? "" : q.trim(),
                category == null ? "" : category.trim(),
                state == null ? "" : state.trim(),
                pageable
        );
    }

    public Optional<FestivalEvent> findById(Long id) {
        return eventRepository.findById(id);
    }

    public List<FestivalEvent> findByOrganizer(User organizer) {
        return eventRepository.findByOrganizerOrderByStartDateAsc(organizer);
    }

    public List<String> getDistinctCategories() {
        return eventRepository.findDistinctCategories();
    }

    public List<String> getDistinctStates() {
        return eventRepository.findDistinctStates();
    }

    @Transactional
    public FestivalEvent createEvent(EventForm form, User organizer) {
        if (form.getEndDate().isBefore(form.getStartDate())) {
            throw new IllegalArgumentException("End date cannot be before start date.");
        }

        FestivalEvent event = new FestivalEvent();
        event.setEventCode(generateEventCode());
        applyFormToEvent(form, event);
        event.setAvailableStalls(form.getTotalStalls());
        event.setAvailablePasses(form.getTotalPasses());
        event.setOrganizer(organizer);
        FestivalEvent saved = eventRepository.save(event);
        emailService.sendEventCreatedEmail(
                organizer.getEmail(), organizer.getFullName(),
                saved.getEventCode(), saved.getTitle(),
                saved.getCity() + ", " + saved.getState(),
                saved.getStartDate() + " to " + saved.getEndDate()
        );
        return saved;
    }

    @Transactional
    public FestivalEvent updateEvent(FestivalEvent event, EventForm form) {
        if (form.getEndDate().isBefore(form.getStartDate())) {
            throw new IllegalArgumentException("End date cannot be before start date.");
        }
        int bookedStalls = event.getBookedStallsCount();
        int soldPasses = event.getSoldPassesCount();
        if (form.getTotalStalls() < bookedStalls) {
            throw new IllegalArgumentException("Total stalls cannot be less than already booked stalls (" + bookedStalls + ").");
        }
        if (form.getTotalPasses() < soldPasses) {
            throw new IllegalArgumentException("Total passes cannot be less than already issued passes (" + soldPasses + ").");
        }

        applyFormToEvent(form, event);
        event.setAvailableStalls(form.getTotalStalls() - bookedStalls);
        event.setAvailablePasses(form.getTotalPasses() - soldPasses);
        return eventRepository.save(event);
    }

    @Transactional
    public VendorRegistration registerVendorStall(FestivalEvent event, User vendor, StallRegistrationForm form) {
        if (event.getStatus() != EventStatus.OPEN && event.getStatus() != EventStatus.UPCOMING) {
            throw new IllegalArgumentException("Stall registrations are closed for this event.");
        }
        if (event.getAvailableStalls() <= 0) {
            throw new IllegalArgumentException("Sorry, all stalls for this festival are currently booked.");
        }
        if (vendorRegistrationRepository.existsByEventAndVendor(event, vendor)) {
            throw new IllegalArgumentException("You have already registered a stall for this festival.");
        }

        int nextIndex = event.getBookedStallsCount() + 1;
        String zone = switch (form.getStallSize()) {
            case STANDARD_10x10 -> "A";
            case CORNER_12x12 -> "B";
            case PAVILION_15x15 -> "P";
        };
        String stallNumber = zone + "-" + String.format("%02d", nextIndex);

        BigDecimal fee = event.getStallFee()
                .multiply(BigDecimal.valueOf(form.getStallSize().getFeeMultiplier()))
                .setScale(2, RoundingMode.HALF_UP);

        VendorRegistration reg = new VendorRegistration();
        reg.setRegistrationCode("STL-" + Year.now().getValue() + "-" + randomCode(5));
        reg.setEvent(event);
        reg.setVendor(vendor);
        reg.setStallName(form.getStallName().trim());
        reg.setStallCategory(form.getStallCategory().trim());
        reg.setStallSize(form.getStallSize());
        reg.setStallNumber(stallNumber);
        reg.setProductsShowcase(form.getProductsShowcase().trim());
        reg.setSpecialRequirements(form.getSpecialRequirements() == null ? null : form.getSpecialRequirements().trim());
        reg.setFeeAmount(fee);
        reg.setStatus("CONFIRMED");

        event.setAvailableStalls(event.getAvailableStalls() - 1);
        eventRepository.save(event);

        VendorRegistration savedReg = vendorRegistrationRepository.save(reg);
        emailService.sendVendorStallConfirmationEmail(
                vendor.getEmail(), vendor.getFullName(),
                event.getTitle(), savedReg.getStallName(),
                savedReg.getStallNumber(), savedReg.getRegistrationCode(),
                savedReg.getStallSize().getLabel(), savedReg.getFeeAmount().toPlainString()
        );
        if (event.getOrganizer() != null) {
            emailService.sendOrganizerStallAlertEmail(
                    event.getOrganizer().getEmail(), event.getOrganizer().getFullName(),
                    event.getTitle(), vendor.getFullName(),
                    savedReg.getStallName(), savedReg.getStallNumber(), savedReg.getRegistrationCode()
            );
        }
        return savedReg;
    }

    @Transactional
    public CustomerPass issueCustomerPass(FestivalEvent event, User customer, PassBookingForm form) {
        if (event.getStatus() != EventStatus.OPEN && event.getStatus() != EventStatus.UPCOMING) {
            throw new IllegalArgumentException("Pass booking is closed for this event.");
        }
        if (event.getAvailablePasses() <= 0) {
            throw new IllegalArgumentException("Sorry, passes are sold out for this event.");
        }

        String uniquePassId = "VM-PASS-" + Year.now().getValue() + "-" + randomCode(6);
        BigDecimal price = event.getPassPrice()
                .multiply(BigDecimal.valueOf(form.getPassType().getPriceMultiplier()))
                .setScale(2, RoundingMode.HALF_UP);

        String verifyUrl = appBaseUrl + "/verify/" + uniquePassId;

        CustomerPass pass = new CustomerPass();
        pass.setUniquePassId(uniquePassId);
        pass.setEvent(event);
        pass.setCustomer(customer);
        pass.setHolderName(form.getHolderName().trim());
        pass.setHolderEmail(form.getHolderEmail().trim());
        pass.setHolderPhone(form.getHolderPhone().trim());
        pass.setHolderCity(form.getHolderCity().trim());
        pass.setPassType(form.getPassType());
        pass.setAmountPaid(price);
        pass.setEntryGate(form.getPassType().getEntryGate());
        pass.setQrPayload(verifyUrl);
        pass.setStatus("ACTIVE");

        event.setAvailablePasses(event.getAvailablePasses() - 1);
        eventRepository.save(event);

        CustomerPass savedPass = customerPassRepository.save(pass);
        String passUrl = appBaseUrl + "/passes/" + savedPass.getUniquePassId();
        emailService.sendCustomerPassConfirmationEmail(
                savedPass.getHolderEmail(), savedPass.getHolderName(),
                event.getTitle(), savedPass.getUniquePassId(),
                savedPass.getPassType().getLabel(), savedPass.getEntryGate(),
                event.getStartDate() + " to " + event.getEndDate(),
                event.getVenueName() + ", " + event.getCity(),
                savedPass.getAmountPaid().toPlainString(), passUrl
        );
        if (event.getOrganizer() != null) {
            emailService.sendOrganizerPassAlertEmail(
                    event.getOrganizer().getEmail(), event.getOrganizer().getFullName(),
                    event.getTitle(), savedPass.getHolderName(),
                    savedPass.getUniquePassId(), savedPass.getPassType().getLabel()
            );
        }
        return savedPass;
    }

    public Optional<CustomerPass> findPassByUniqueId(String uniquePassId) {
        return customerPassRepository.findByUniquePassId(uniquePassId);
    }

    public List<VendorRegistration> getVendorRegistrations(User vendor) {
        return vendorRegistrationRepository.findByVendorOrderByRegisteredAtDesc(vendor);
    }

    public List<VendorRegistration> getEventVendorRegistrations(FestivalEvent event) {
        return vendorRegistrationRepository.findByEventOrderByRegisteredAtDesc(event);
    }

    public List<CustomerPass> getCustomerPasses(User customer) {
        return customerPassRepository.findByCustomerOrderByIssuedAtDesc(customer);
    }

    public List<CustomerPass> getEventCustomerPasses(FestivalEvent event) {
        return customerPassRepository.findByEventOrderByIssuedAtDesc(event);
    }

    public boolean isVendorRegisteredForEvent(FestivalEvent event, User vendor) {
        return vendorRegistrationRepository.existsByEventAndVendor(event, vendor);
    }

    private void applyFormToEvent(EventForm form, FestivalEvent event) {
        event.setTitle(form.getTitle().trim());
        event.setTagline(form.getTagline().trim());
        event.setDescription(form.getDescription().trim());
        event.setCategory(form.getCategory().trim());
        event.setThemeState(form.getThemeState().trim());
        event.setVenueName(form.getVenueName().trim());
        event.setAddress(form.getAddress().trim());
        event.setCity(form.getCity().trim());
        event.setState(form.getState().trim());
        event.setPincode(form.getPincode().trim());
        event.setStartDate(form.getStartDate());
        event.setEndDate(form.getEndDate());
        event.setDailyTimings(form.getDailyTimings().trim());
        event.setTotalStalls(form.getTotalStalls());
        event.setStallFee(form.getStallFee());
        event.setTotalPasses(form.getTotalPasses());
        event.setPassPrice(form.getPassPrice());
        event.setBannerImage(form.getBannerImage() == null || form.getBannerImage().isBlank()
                ? "/images/hero-bazaar.jpg" : form.getBannerImage().trim());
        event.setHighlights(form.getHighlights() == null ? "" : form.getHighlights().trim());
        event.setMakeInIndiaCertified(form.isMakeInIndiaCertified());
        event.setStatus(form.getStatus() == null ? EventStatus.OPEN : form.getStatus());
    }

    private String generateEventCode() {
        return "BHF-" + Year.now().getValue() + "-" + randomCode(4);
    }

    private String randomCode(int len) {
        StringBuilder sb = new StringBuilder(len);
        for (int i = 0; i < len; i++) {
            sb.append(ALPHANUM.charAt(RANDOM.nextInt(ALPHANUM.length())));
        }
        return sb.toString();
    }
}
