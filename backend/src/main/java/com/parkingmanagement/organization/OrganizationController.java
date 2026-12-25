package com.parkingmanagement.organization;

import com.parkingmanagement.common.exception.ApiException;
import com.parkingmanagement.parking.dto.ParkingDtos.OrganizationRequest;
import com.parkingmanagement.parking.dto.ParkingDtos.OrganizationResponse;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/organizations")
public class OrganizationController {
    private final OrganizationRepository repository;
    public OrganizationController(OrganizationRepository repository){this.repository=repository;}

    @GetMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','PARKING_ADMIN')")
    public Page<OrganizationResponse> all(Pageable pageable){
        return repository.findAll(pageable).map(o->new OrganizationResponse(o.getId(),o.getName(),o.getCode(),o.getStatus()));
    }

    @PostMapping
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<OrganizationResponse> create(@Valid @RequestBody OrganizationRequest request){
        if(repository.existsByNameIgnoreCase(request.name())) throw new ApiException(HttpStatus.CONFLICT,"Organization name already exists");
        Organization organization=new Organization(); organization.setName(request.name().trim()); organization.setCode(request.code().trim().toUpperCase());
        organization=repository.save(organization);
        return ResponseEntity.status(HttpStatus.CREATED).body(new OrganizationResponse(organization.getId(),organization.getName(),organization.getCode(),organization.getStatus()));
    }
}
