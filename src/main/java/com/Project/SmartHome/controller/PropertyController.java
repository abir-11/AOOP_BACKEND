package com.Project.SmartHome.controller;

import com.Project.SmartHome.dto.PropertyDto;
import com.Project.SmartHome.entity.Property;
import com.Project.SmartHome.entity.PropertyImage;
import com.Project.SmartHome.entity.PropertyStatus;
import com.Project.SmartHome.Reposatory.PropertyRepository;
import com.Project.SmartHome.Reposatory.PropertyImageRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@CrossOrigin(origins = "http://localhost:3000", allowedHeaders = "*", methods = { RequestMethod.POST, RequestMethod.GET,
        RequestMethod.PUT, RequestMethod.DELETE })
public class PropertyController {

    @Autowired
    private PropertyRepository propertyRepository;

    @Autowired
    private PropertyImageRepository propertyImageRepository;

    @GetMapping("/property-test")
    public ResponseEntity<String> test() {
        return ResponseEntity.ok("Property Controller is working perfectly!");
    }

    @GetMapping("/properties")
    public ResponseEntity<List<Property>> getAllProperties() {
        return ResponseEntity.ok(propertyRepository.findAll());
    }

    @GetMapping("/property/{id}")
    public ResponseEntity<Property> getPropertyById(@PathVariable Long id) {
        Property property = propertyRepository.findById(id).orElse(null);
        if (property != null) {
            return ResponseEntity.ok(property);
        }
        return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
    }

    @GetMapping("/properties/vendor/{vendorId}")
    public ResponseEntity<List<Property>> getPropertiesByVendor(@PathVariable Long vendorId) {
        return ResponseEntity.ok(propertyRepository.findByVendorId(vendorId));
    }

    @GetMapping("/properties/city")
    public ResponseEntity<List<Property>> getPropertiesByCity(@RequestParam String city) {
        List<Property> properties = propertyRepository.findAll().stream()
                .filter(p -> city.equalsIgnoreCase(p.getCity()))
                .collect(Collectors.toList());
        return ResponseEntity.ok(properties);
    }

    // 👈 Pure JSON এবং একাধিক ইমেজের URL সাপোর্ট করার জন্য আপডেটেড মেথড
    @PostMapping("/saveProperty")
    public ResponseEntity<?> saveProperty(
            @RequestBody PropertyDto propertyDto,
            Principal principal // Spring Security থেকে লগ-ইন করা ইউজার অটোমেটিক আসবে
    ) {
        try {
            Property newProperty = new Property();

            // ১. ভেন্ডর আইডি সেট করা (লগ-ইন থাকলে)
            if (principal != null) {
                // String loggedInUsername = principal.getName();
                // 💡 প্রো টিপ: এখানে UserRepository ব্যবহার করে ইউজারের ID বের করে নিতে পারেন।
                // User user = userRepository.findByUsername(loggedInUsername);
                // newProperty.setVendorId(user.getId());

                // সাময়িক ফলব্যাক হিসেবে Dto থেকে নিচ্ছি
                newProperty.setVendorId(propertyDto.getVendorId());
            } else {
                // যদি টেস্টিংয়ের জন্য সিকিউরিটি অফ থাকে
                newProperty.setVendorId(propertyDto.getVendorId());
            }

            // ২. প্রপার্টি ডেটা সেট করা
            newProperty.setTitle(propertyDto.getTitle());
            newProperty.setSlug(
                    propertyDto.getTitle().toLowerCase().trim().replaceAll("[^a-z0-9\\s]", "").replaceAll("\\s+", "-"));
            newProperty.setDescription(propertyDto.getDescription());
            newProperty.setPropertyType(propertyDto.getPropertyType());
            newProperty.setAddress(propertyDto.getAddress());
            newProperty.setCity(propertyDto.getCity());
            newProperty.setZipCode(propertyDto.getZipCode());
            newProperty.setLatitude(propertyDto.getLatitude());
            newProperty.setLongitude(propertyDto.getLongitude());
            newProperty.setPricePerNight(propertyDto.getPricePerNight());
            newProperty.setMaxGuests(propertyDto.getMaxGuests());
            newProperty.setStatus(PropertyStatus.active);

            // ডাটাবেসে প্রথমে প্রপার্টি সেভ করা (যাতে ID তৈরি হয়)
            Property savedProperty = propertyRepository.save(newProperty);

            // ৩. JSON থেকে পাওয়া একাধিক ইমেজের URL ডাটাবেসে সেভ করা
            List<String> imageUrls = propertyDto.getImageUrls();

            if (imageUrls != null && !imageUrls.isEmpty()) {
                boolean isPrimary = true; // প্রথম ছবিটিকে প্রাইমারি হিসেবে মার্ক করা হবে

                for (String url : imageUrls) {
                    if (url != null && !url.trim().isEmpty()) {
                        PropertyImage propertyImage = new PropertyImage();
                        propertyImage.setProperty(savedProperty);
                        propertyImage.setImageUrl(url); // JSON থেকে পাওয়া সরাসরি URL বসানো হচ্ছে
                        propertyImage.setIsPrimary(isPrimary);

                        propertyImageRepository.save(propertyImage);
                        isPrimary = false; // পরের ছবিগুলো আর প্রাইমারি হবে না
                    }
                }
            }

            return ResponseEntity.status(HttpStatus.CREATED).body(savedProperty);

        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error saving property: " + e.getMessage());
        }
    }

    @PutMapping("/updateProperty/{id}")
    public ResponseEntity<Property> updateProperty(@PathVariable Long id, @RequestBody PropertyDto propertyDto) {
        Property existingProperty = propertyRepository.findById(id).orElse(null);
        if (existingProperty != null) {
            existingProperty.setTitle(propertyDto.getTitle());
            existingProperty.setDescription(propertyDto.getDescription());
            existingProperty.setPricePerNight(propertyDto.getPricePerNight());
            existingProperty.setMaxGuests(propertyDto.getMaxGuests());
            existingProperty.setZipCode(propertyDto.getZipCode());
            existingProperty.setLatitude(propertyDto.getLatitude());
            existingProperty.setLongitude(propertyDto.getLongitude());
            // If PropertyDto does not expose a status field, keep existing status.
            // If a status needs to be updated in future, add a getter in PropertyDto and
            // convert appropriately to PropertyStatus here.
            return ResponseEntity.ok(propertyRepository.save(existingProperty));
        }
        return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
    }

    @DeleteMapping("/deleteProperty/{id}")
    public ResponseEntity<String> deleteProperty(@PathVariable Long id) {
        if (propertyRepository.existsById(id)) {
            propertyRepository.deleteById(id);
            return ResponseEntity.ok("Property deleted successfully");
        }
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Property not found");
    }

    // ঐচ্ছিক: আলাদাভাবে একটি ইমেজ অ্যাড করার জন্য
    @PostMapping("/addPropertyImage")
    public ResponseEntity<PropertyImage> addPropertyImage(
            @RequestParam Long propertyId,
            @RequestParam String imageUrl,
            @RequestParam Boolean isPrimary) {

        Property property = propertyRepository.findById(propertyId).orElse(null);
        if (property == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }

        PropertyImage newImage = new PropertyImage();
        newImage.setProperty(property);
        newImage.setImageUrl(imageUrl);
        newImage.setIsPrimary(isPrimary);

        return ResponseEntity.ok(propertyImageRepository.save(newImage));
    }
}