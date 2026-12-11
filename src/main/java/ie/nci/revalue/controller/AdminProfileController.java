
package ie.nci.revalue.controller;

import ie.nci.revalue.dto.PointAllocationRequest;
import ie.nci.revalue.service.AdminProfileService;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin")
public class AdminProfileController {

    private final AdminProfileService adminProfileService;

    public AdminProfileController(
            AdminProfileService adminProfileService) {

        this.adminProfileService = adminProfileService;
    }

    // Retrieve registered users

    @GetMapping("/users")
    public ResponseEntity<List<AdminProfileService.UserResponse>>
    getUsers(Authentication authentication) {

        return ResponseEntity.ok(
                adminProfileService.getUsers(
                        authentication.getName()
                )
        );
    }

    // Retrieve active loyalty providers

    @GetMapping("/providers")
    public ResponseEntity<List<AdminProfileService.ProviderResponse>>
    getProviders(Authentication authentication) {

        return ResponseEntity.ok(
                adminProfileService.getProviders(
                        authentication.getName()
                )
        );
    }

    // Allocate loyalty points to a selected user

    @PostMapping("/points/allocate")
    public ResponseEntity<AdminProfileService.AllocationResponse>
    allocatePoints(
            @RequestBody PointAllocationRequest request,
            Authentication authentication) {

        AdminProfileService.AllocationResponse response =
                adminProfileService.allocatePoints(
                        authentication.getName(),
                        request
                );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    // Retrieve recent point allocation history

    @GetMapping("/allocations")
    public ResponseEntity<List<AdminProfileService.AllocationResponse>>
    getAllocations(Authentication authentication) {

        return ResponseEntity.ok(
                adminProfileService.getAllocations(
                        authentication.getName()
                )
        );
    }
}

