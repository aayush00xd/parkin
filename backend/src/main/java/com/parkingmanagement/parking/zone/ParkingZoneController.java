package com.parkingmanagement.parking.zone;

import com.parkingmanagement.common.exception.ApiException;
import com.parkingmanagement.parking.dto.ParkingDtos.*;
import com.parkingmanagement.parking.floor.ParkingFloorRepository;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/zones")
public class ParkingZoneController {
    private final ParkingZoneRepository zones;private final ParkingFloorRepository floors;
    public ParkingZoneController(ParkingZoneRepository zones,ParkingFloorRepository floors){this.zones=zones;this.floors=floors;}
    @GetMapping public List<ZoneResponse> all(@RequestParam Long floorId){return zones.findByFloorIdOrderByCodeAsc(floorId).stream().map(this::toResponse).toList();}
    @PostMapping @PreAuthorize("hasAnyRole('SUPER_ADMIN','PARKING_ADMIN')")
    public ResponseEntity<ZoneResponse> create(@Valid @RequestBody ZoneRequest r){
        var floor=floors.findById(r.floorId()).orElseThrow(()->new ApiException(HttpStatus.NOT_FOUND,"Parking floor not found"));
        if(zones.existsByFloorIdAndCodeIgnoreCase(r.floorId(),r.code())) throw new ApiException(HttpStatus.CONFLICT,"Zone code already exists");
        var zone=new ParkingZone();zone.setFloor(floor);zone.setCode(r.code().trim().toUpperCase());zone.setName(r.name());zone=zones.save(zone);
        return ResponseEntity.status(HttpStatus.CREATED).body(toResponse(zone));
    }
    private ZoneResponse toResponse(ParkingZone z){return new ZoneResponse(z.getId(),z.getFloor().getId(),z.getCode(),z.getName(),z.getStatus());}
}
