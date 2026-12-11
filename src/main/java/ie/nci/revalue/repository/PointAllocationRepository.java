package ie.nci.revalue.repository;

import ie.nci.revalue.entity.PointAllocation;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PointAllocationRepository
        extends JpaRepository<PointAllocation, Long> {

    // Retrieve the 50 most recent point allocations
    List<PointAllocation> findTop50ByOrderByCreatedAtDesc();
}
