package com.Project.SmartHome.controller;

import com.Project.SmartHome.dto.BookingDto;
import com.Project.SmartHome.entity.Booking;
import com.Project.SmartHome.entity.BookingStatus;
import com.Project.SmartHome.entity.Property;
import com.Project.SmartHome.entity.User;
import com.Project.SmartHome.Reposatory.BookingRepository;
import com.Project.SmartHome.Reposatory.PropertyRepository;
import com.Project.SmartHome.Reposatory.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@CrossOrigin(origins = "http://localhost:3000", allowedHeaders = "*", methods = { RequestMethod.POST, RequestMethod.GET,
        RequestMethod.PUT, RequestMethod.DELETE })
public class BookingController {

    @Autowired
    private BookingRepository bookingRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PropertyRepository propertyRepository;

    @GetMapping("/booking-test")
    public String test() {
        return "Booking Controller is working!";
    }

    @GetMapping("/bookings")
    public List<Booking> getAllBookings() {
        return bookingRepository.findAll();
    }

    @GetMapping("/booking/{id}")
    public Booking getBookingById(@PathVariable Long id) {
        return bookingRepository.findById(id).orElse(null);
    }

    @GetMapping("/booking/reference")
    public Booking getBookingByReference(@RequestParam String reference) {
        return bookingRepository.findAll().stream()
                .filter(b -> reference.equals(b.getBookingReference()))
                .findFirst()
                .orElse(null);
    }

    @GetMapping("/bookings/customer/{customerId}")
    public List<Booking> getBookingsByCustomer(@PathVariable Long customerId) {
        return bookingRepository.findByCustomerId(customerId);
    }

    @GetMapping("/bookings/property/{propertyId}")
    public List<Booking> getBookingsByProperty(@PathVariable Long propertyId) {
        return bookingRepository.findByPropertyId(propertyId);
    }

    @GetMapping("/addBooking")
    public Booking addBooking(
            @RequestParam Long customerId,
            @RequestParam Long propertyId,
            @RequestParam String checkInDate,
            @RequestParam String checkOutDate,
            @RequestParam Integer guestCount,
            @RequestParam BigDecimal totalPrice) {

        User customer = userRepository.findById(customerId).orElse(null);
        Property property = propertyRepository.findById(propertyId).orElse(null);
        if (customer == null || property == null) {
            return null;
        }

        Booking newBooking = new Booking();
        newBooking.setCustomer(customer);
        newBooking.setProperty(property);
        newBooking.setCheckInDate(LocalDate.parse(checkInDate));
        newBooking.setCheckOutDate(LocalDate.parse(checkOutDate));
        newBooking.setGuestCount(guestCount);
        newBooking.setTotalPrice(totalPrice);
        newBooking.setStatus(BookingStatus.pending);
        newBooking.setBookingReference("BK" + System.currentTimeMillis());

        return bookingRepository.save(newBooking);
    }

    @PostMapping("/saveBooking")
    public ResponseEntity<?> saveBooking(@RequestBody BookingDto bookingDto) {

        User customer = userRepository.findById(bookingDto.getCustomerId()).orElse(null);
        Property property = propertyRepository.findById(bookingDto.getPropertyId()).orElse(null);

        // ❌ null রিটার্ন না করে ফ্রন্টএন্ডের জন্য সুন্দর JSON এরর মেসেজ পাঠানো হচ্ছে
        if (customer == null || property == null) {
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("error", "Customer or Property not found in database!");
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse);
        }

        Booking newBooking = new Booking();
        newBooking.setCustomer(customer);
        newBooking.setProperty(property);
        newBooking.setCheckInDate(bookingDto.getCheckInDate());
        newBooking.setCheckOutDate(bookingDto.getCheckOutDate());
        newBooking.setGuestCount(bookingDto.getGuestCount());
        newBooking.setBasePrice(bookingDto.getBasePrice());
        newBooking.setPlatformFee(bookingDto.getPlatformFee());
        newBooking.setTotalPrice(bookingDto.getTotalPrice());
        newBooking.setSpecialRequests(bookingDto.getSpecialRequests());
        newBooking.setStatus(BookingStatus.pending);
        newBooking.setBookingReference("BK" + System.currentTimeMillis());

        Booking savedBooking = bookingRepository.save(newBooking);

        // সরাসরি অবজেক্ট রিটার্ন করা হচ্ছে (যা স্বয়ংক্রিয়ভাবে JSON হয়ে যাবে)
        return ResponseEntity.ok(savedBooking);
    }

    @GetMapping("/bookings/vendor/{vendorId}")
    public ResponseEntity<List<Booking>> getBookingsByVendor(@PathVariable Long vendorId) {
        List<Booking> vendorBookings = bookingRepository.findByProperty_VendorIdOrderByCreatedAtDesc(vendorId);
        if (vendorBookings.isEmpty()) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.ok(vendorBookings);
    }

    @PutMapping("/updateBookingStatus/{id}")
    public Booking updateBookingStatus(@PathVariable Long id, @RequestParam String status) {
        Booking existingBooking = bookingRepository.findById(id).orElse(null);
        if (existingBooking != null) {
            existingBooking.setStatus(BookingStatus.valueOf(status));
            return bookingRepository.save(existingBooking);
        }
        return null;
    }

    @DeleteMapping("/cancelBooking/{id}")
    public String cancelBooking(@PathVariable Long id) {
        Booking booking = bookingRepository.findById(id).orElse(null);
        if (booking != null) {
            booking.setStatus(BookingStatus.cancelled);
            bookingRepository.save(booking);
            return "Booking cancelled successfully";
        }
        return "Booking not found";
    }
}
