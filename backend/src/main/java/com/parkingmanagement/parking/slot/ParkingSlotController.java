package com.parkingmanagement.parking.slot;

import com.parkingmanagement.common.exception.ApiException;
import com.parkingmanagement.parking.dto.ParkingDtos.*;
import com.parkingmanagement.parking.zone.ParkingZoneRepository;
import jakarta.validation.Valid;
import java.util.ArrayList;
import java.util.List;
import org.springframework.http.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/slots")
public class ParkingSlotController {
    private final ParkingSlotRepository slots;
    private final ParkingZoneRepository zones;

    public ParkingSlotController(ParkingSlotRepository slots, ParkingZoneRepository zones){this.slots=slots;this.zones=zones;}

    @GetMapping
    public List<SlotResponse> all(@RequestParam(required=false)Long zoneId,
                                  @RequestParam(required=false)String status,
                                  @RequestParam(required=false)String type){
        var result=zoneId==null?slots.findAll():slots.findByZoneIdOrderBySlotNumberAsc(zoneId);
        return result.stream()
            .filter(s->status==null||status.isBlank()||status.equalsIgnoreCase(s.getStatus()))
            .filter(s->type==null||type.isBlank()||type.equalsIgnoreCase(s.getSlotType()))
            .map(this::toResponse).toList();
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','PARKING_ADMIN')")
    public ResponseEntity<SlotResponse> create(@Valid @RequestBody SlotRequest r){
        var zone=zones.findById(r.zoneId()).orElseThrow(()->new ApiException(HttpStatus.NOT_FOUND,"Parking zone not found"));
        if(slots.existsByZoneIdAndSlotNumberIgnoreCase(r.zoneId(),r.slotNumber())) throw new ApiException(HttpStatus.CONFLICT,"Slot number already exists");
        var slot=new ParkingSlot();slot.setZone(zone);slot.setSlotNumber(r.slotNumber().trim().toUpperCase());slot.setSlotType(r.slotType().trim().toUpperCase());slot.setPricingCategory(r.pricingCategory()==null||r.pricingCategory().isBlank()?"STANDARD":r.pricingCategory().trim().toUpperCase());
        slot=slots.save(slot);
        return ResponseEntity.status(HttpStatus.CREATED).body(toResponse(slot));
    }

    @PostMapping("/bulk")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','PARKING_ADMIN')")
    @Transactional
    public List<SlotResponse> bulkCreate(@Valid @RequestBody BulkSlotRequest r){
        var zone=zones.findById(r.zoneId()).orElseThrow(()->new ApiException(HttpStatus.NOT_FOUND,"Parking zone not found"));
        List<SlotResponse> created=new ArrayList<>();
        for(int i=r.start();i<r.start()+r.count();i++){
            String number=r.prefix().trim().toUpperCase()+i;
            if(slots.existsByZoneIdAndSlotNumberIgnoreCase(r.zoneId(),number)) continue;
            var slot=new ParkingSlot();slot.setZone(zone);slot.setSlotNumber(number);slot.setSlotType(r.slotType().trim().toUpperCase());slot.setPricingCategory(r.pricingCategory()==null||r.pricingCategory().isBlank()?"STANDARD":r.pricingCategory().trim().toUpperCase());
            created.add(toResponse(slots.save(slot)));
        }
        return created;
    }

    @PatchMapping("/{id}/status")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','PARKING_ADMIN','PARKING_OPERATOR')")
    public SlotResponse changeStatus(@PathVariable Long id,@RequestParam String status){
        var slot=slots.findById(id).orElseThrow(()->new ApiException(HttpStatus.NOT_FOUND,"Parking slot not found"));
        if(!List.of("AVAILABLE","RESERVED","OCCUPIED","BLOCKED","MAINTENANCE").contains(status.toUpperCase())) throw new ApiException(HttpStatus.BAD_REQUEST,"Invalid slot status");
        slot.setStatus(status.toUpperCase());return toResponse(slots.save(slot));
    }

    private SlotResponse toResponse(ParkingSlot s){return new SlotResponse(s.getId(),s.getZone().getId(),s.getSlotNumber(),s.getSlotType(),s.getStatus(),s.getPricingCategory());}
}
