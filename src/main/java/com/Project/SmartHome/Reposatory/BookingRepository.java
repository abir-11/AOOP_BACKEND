package com.Project.SmartHome.Reposatory;

import com.Project.SmartHome.entity.Booking;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface BookingRepository extends JpaRepository<Booking, Long> {
    List<Booking> findByCustomerId(Long customerId);
    List<Booking> findByPropertyId(Long propertyId);
    List<Booking> findByProperty_VendorIdOrderByCreatedAtDesc(Long vendorId);
}