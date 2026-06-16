package com.Project.SmartHome.controller;

import com.Project.SmartHome.dto.UserDto;
import com.Project.SmartHome.entity.User;
import com.Project.SmartHome.entity.UserRole;
import com.Project.SmartHome.Reposatory.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/user")
@CrossOrigin(origins = "http://localhost:3000", allowedHeaders = "*", methods = {RequestMethod.GET, RequestMethod.POST, RequestMethod.DELETE, RequestMethod.PUT, RequestMethod.OPTIONS})
public class UserController {

    @Autowired
    private UserRepository userRepository;

    // ইমেজ সেভ করার ডিরেক্টরি পাথ (application.properties এ না থাকলে ডিফল্ট
    // "uploads/" এ যাবে)
    @Value("${file.upload-dir:uploads/}")
    private String uploadDir;

    // টেস্ট রুট: http://localhost:8080/user/test
    @GetMapping("/test")
    public String test() {
        return "User Controller is working!";
    }

    // সব ইউজার দেখতে: http://localhost:8080/user/all
    @GetMapping("/all")
    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    // আইডি দিয়ে ইউজার দেখতে: http://localhost:8080/user/find/{id}
    @GetMapping("/find/{id}")
    public User getUserById(@PathVariable Long id) {
        return userRepository.findById(id).orElse(null);
    }

    // ইমেইল দিয়ে ইউজার দেখতে: http://localhost:8080/user/email
    @GetMapping("/email")
    public User getUserByEmail(@RequestParam String email) {
        return userRepository.findByEmail(email).orElse(null);
    }

    // Param দিয়ে ইউজার যোগ করতে (GET): http://localhost:8080/user/add
    @GetMapping("/add")
    public User addUser(
            @RequestParam String firstName,
            @RequestParam String lastName,
            @RequestParam String email,
            @RequestParam String passwordHash,
            @RequestParam String phone,
            @RequestParam String role) {

        User newUser = new User();
        newUser.setFirstName(firstName);
        newUser.setLastName(lastName);
        newUser.setEmail(email);
        newUser.setPasswordHash(passwordHash);
        newUser.setPhone(phone);
        newUser.setRole(UserRole.valueOf(role.toUpperCase()));
        newUser.setIsEmailVerified(false);

        return userRepository.save(newUser);
    }

    // JSON Body (DTO) দিয়ে ইউজার সেভ করতে (POST): http://localhost:8080/user/save
    @PostMapping(value = "/save", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<?> saveUser(@ModelAttribute UserDto userDto) {
        try {
            // ১. ইমেইল অলরেডি রেজিস্টার্ড কিনা চেক (ভ্যালিডেশন)
            if (userRepository.findByEmail(userDto.getEmail()).isPresent()) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body(java.util.Map.of("message", "Email is already registered!"));
            }

            String imageFileName = null;

            // ২. ইমেজ ফাইল হ্যান্ডলিং এবং লোকাল স্টোরেজে সেভ করা
            MultipartFile file = userDto.getImageFile();
            if (file != null && !file.isEmpty()) {

                // আপলোড ডিরেক্টরি না থাকলে তৈরি করা
                File directory = new File(uploadDir);
                if (!directory.exists()) {
                    directory.mkdirs();
                }

                // ফাইলের নাম ইউনিক করা
                String originalFilename = file.getOriginalFilename();
                String extension = "";
                if (originalFilename != null && originalFilename.contains(".")) {
                    extension = originalFilename.substring(originalFilename.lastIndexOf("."));
                } else {
                    extension = ".jpg"; 
                }

                imageFileName = UUID.randomUUID().toString() + extension;

                // ফাইলটি নির্দিষ্ট ডিরেক্টরিতে সেভ করা
                Path filePath = Paths.get(uploadDir + imageFileName);
                Files.write(filePath, file.getBytes());
            }

            // ৩. DTO থেকে Entity-তে ডাটা কনভার্ট করে সেভ করা
            User newUser = new User();
            newUser.setFirstName(userDto.getFirstName());
            newUser.setLastName(userDto.getLastName());
            newUser.setEmail(userDto.getEmail());
            newUser.setPhone(userDto.getPhone());
            newUser.setRole(UserRole.valueOf(userDto.getRole().toUpperCase()));
            newUser.setPasswordHash(userDto.getPasswordHash());
            newUser.setIsEmailVerified(false);

            // 🌟 ফিক্স: আপনার বিদ্যমান ফিল্ড 'profilePictureUrl' এ ডাটা সেট করা হলো
            if (imageFileName != null) {
                newUser.setProfilePictureUrl("/uploads/" + imageFileName); 
            }

            // ডেটাবেজে ইউজার সেভ এবং সেভ হওয়া অবজেক্টটি রিটার্ন নেওয়া
            User savedUser = userRepository.save(newUser);

            // সফল রেসপন্সের সাথে নতুন তৈরি হওয়া ইউজারের ডাটা JSON আকারে ফ্রন্টএন্ডে পাঠানো
            return ResponseEntity.ok(java.util.Map.of(
                    "success", true,
                    "message", "User registered successfully!",
                    "user", savedUser // 👈 এখন এখান থেকে profilePictureUrl সহ সম্পূর্ণ JSON বের হবে
            ));

        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(java.util.Map.of("message", "Invalid Role provided!"));
        } catch (IOException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(java.util.Map.of("message", "Failed to upload image: " + e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(java.util.Map.of("message", "An unexpected error occurred: " + e.getMessage()));
        }
    }

    // ইউজার আপডেট করতে (PUT): http://localhost:8080/user/update/{id}
    @PutMapping("/update/{id}")
    public User updateUser(@PathVariable Long id, @RequestBody UserDto userDto) {
        User existingUser = userRepository.findById(id).orElse(null);
        if (existingUser != null) {
            existingUser.setFirstName(userDto.getFirstName());
            existingUser.setLastName(userDto.getLastName());
            existingUser.setEmail(userDto.getEmail());
            existingUser.setPhone(userDto.getPhone());
            return userRepository.save(existingUser);
        }
        return null;
    }

    // ইউজার ডিলিট করতে (DELETE): http://localhost:8080/user/delete/{id}
   @DeleteMapping("/delete/{id}")
    public ResponseEntity<?> deleteUser(@PathVariable Long id) {
        // আপনার ডিলিট লজিক
        return ResponseEntity.ok().build();
    }
}