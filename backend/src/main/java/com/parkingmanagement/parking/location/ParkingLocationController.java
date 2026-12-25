package com.parkingmanagement.parking.location;

import com.parkingmanagement.common.exception.ApiException;
import com.parkingmanagement.organization.OrganizationRepository;
import com.parkingmanagement.parking.dto.ParkingDtos.*;
import jakarta.validation.Valid;
import java.util.stream.Collectors;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/parking-locations")
public class ParkingLocationController {
    private final ParkingLocationRepository locations;
    private final OrganizationRepository organizations;
    public ParkingLocationController(ParkingLocationRepository locations,OrganizationRepository organizations){this.locations=locations;this.organizations=organizations;}

    @GetMapping
    public Page<LocationResponse> search(@RequestParam(required=false)String city,@RequestParam(required=false)String status,Pageable pageable){
        org.springframework.data.jpa.domain.Specification<ParkingLocation> spec = (root, query, builder) -> null;
        if(city!=null&&!city.isBlank()) spec=spec.and((root,q,b)->b.equal(root.get("city"),city));
        if(status!=null&&!status.isBlank()) spec=spec.and((root,q,b)->b.equal(root.get("status"),status));
        return locations.findAll(spec,pageable).map(this::toResponse);
    }

    @GetMapping("/{id}")
    public LocationResponse get(@PathVariable Long id){return toResponse(find(id));}

    @PostMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','PARKING_ADMIN')")
    public ResponseEntity<LocationResponse> create(@Valid @RequestBody LocationRequest request){
        var organization=organizations.findById(request.organizationId()).orElseThrow(()->new ApiException(HttpStatus.NOT_FOUND,"Organization not found"));
        if(locations.existsByNameIgnoreCaseAndOrganizationId(request.name(),request.organizationId())) throw new ApiException(HttpStatus.CONFLICT,"Location name already exists");
        var location=new ParkingLocation(); apply(location,request,organization);
        location=locations.save(location);
        return ResponseEntity.status(HttpStatus.CREATED).body(toResponse(location));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','PARKING_ADMIN')")
    public LocationResponse update(@PathVariable Long id,@Valid @RequestBody LocationRequest request){
        var location=find(id);var organization=organizations.findById(request.organizationId()).orElseThrow(()->new ApiException(HttpStatus.NOT_FOUND,"Organization not found"));
        apply(location,request,organization);return toResponse(locations.save(location));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','PARKING_ADMIN')")
    public ResponseEntity<Void> deactivate(@PathVariable Long id){var location=find(id);location.setStatus("INACTIVE");locations.save(location);return ResponseEntity.noContent().build();}

    private ParkingLocation find(Long id){return locations.findById(id).orElseThrow(()->new ApiException(HttpStatus.NOT_FOUND,"Parking location not found"));}
    private void apply(ParkingLocation location,LocationRequest r,com.parkingmanagement.organization.Organization organization){
        location.setOrganization(organization);location.setName(r.name().trim());location.setAddress(r.address().trim());location.setCity(r.city().trim());location.setState(r.state().trim());location.setPinCode(r.pinCode().trim());
        location.setLatitude(r.latitude());location.setLongitude(r.longitude());location.setDescription(r.description());location.setOpeningTime(r.openingTime());location.setClosingTime(r.closingTime());location.setContactPhone(r.contactPhone());location.setContactEmail(r.contactEmail());
        location.setParkingType(r.parkingType().trim());location.setTimezone(r.timezone()==null||r.timezone().isBlank()?"Asia/Kolkata":r.timezone());location.setTotalCapacity(r.totalCapacity());location.setAvailableCapacity(r.totalCapacity());
        location.setSupportedVehicleTypes(r.supportedVehicleTypes()==null?null:"["+r.supportedVehicleTypes().stream().map(v->"\""+v.replace("\"","\\\"")+"\"").collect(java.util.stream.Collectors.joining(","))+"]");
        location.setFacilities(r.facilities()==null?null:"["+r.facilities().stream().map(v->"\""+v.replace("\"","\\\"")+"\"").collect(java.util.stream.Collectors.joining(","))+"]");
    }
    private LocationResponse toResponse(ParkingLocation l){return new LocationResponse(l.getId(),l.getOrganization().getId(),l.getName(),l.getAddress(),l.getCity(),l.getState(),l.getPinCode(),l.getLatitude(),l.getLongitude(),l.getDescription(),l.getOpeningTime(),l.getClosingTime(),l.getContactPhone(),l.getContactEmail(),l.getParkingType(),l.getStatus(),l.getTotalCapacity(),l.getAvailableCapacity());}
}
