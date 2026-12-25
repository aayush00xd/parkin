package com.parkingmanagement.parking.floor;

import com.parkingmanagement.common.exception.ApiException;
import com.parkingmanagement.parking.dto.ParkingDtos.*;
import com.parkingmanagement.parking.location.ParkingLocationRepository;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/floors")
public class ParkingFloorController {
    private final ParkingFloorRepository floors;private final ParkingLocationRepository locations;
    public ParkingFloorController(ParkingFloorRepository floors,ParkingLocationRepository locations){this.floors=floors;this.locations=locations;}
    @GetMapping public List<FloorResponse> all(@RequestParam Long locationId){return floors.findByLocationIdOrderByFloorNumberAsc(locationId).stream().map(this::toResponse).toList();}
    @PostMapping @PreAuthorize("hasAnyRole('SUPER_ADMIN','PARKING_ADMIN')")
    public ResponseEntity<FloorResponse> create(@Valid @RequestBody FloorRequest r){
        var location=locations.findById(r.locationId()).orElseThrow(()->new ApiException(HttpStatus.NOT_FOUND,"Parking location not found"));
        if(floors.existsByLocationIdAndFloorNumber(r.locationId(),r.floorNumber())) throw new ApiException(HttpStatus.CONFLICT,"Floor number already exists");
        var floor=new ParkingFloor();floor.setLocation(location);floor.setFloorNumber(r.floorNumber());floor.setName(r.name());floor=floors.save(floor);
        return ResponseEntity.status(HttpStatus.CREATED).body(toResponse(floor));
    }
    private FloorResponse toResponse(ParkingFloor f){return new FloorResponse(f.getId(),f.getLocation().getId(),f.getFloorNumber(),f.getName(),f.getStatus());}
}
