package com.parkingmanagement.vehicle;

import com.parkingmanagement.auth.CurrentUserService;
import com.parkingmanagement.common.exception.ApiException;
import com.parkingmanagement.vehicle.VehicleDtos.*;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/vehicles")
public class VehicleController {
    private final VehicleRepository vehicles;
    private final CurrentUserService currentUsers;

    public VehicleController(VehicleRepository vehicles, CurrentUserService currentUsers){
        this.vehicles=vehicles;this.currentUsers=currentUsers;
    }

    @GetMapping("/me")
    public List<VehicleResponse> myVehicles(Authentication authentication){
        var owner=currentUsers.get(authentication);
        return vehicles.findByOwnerIdAndStatusOrderByIdDesc(owner.getId(),"ACTIVE").stream().map(this::toResponse).toList();
    }

    @PostMapping
    @PreAuthorize("hasRole('CUSTOMER')")
    @Transactional
    public ResponseEntity<VehicleResponse> create(Authentication authentication,@Valid @RequestBody VehicleRequest request){
        var owner=currentUsers.get(authentication);
        String registration=normalize(request.registrationNumber());
        if(vehicles.existsByRegistrationNumberIgnoreCase(registration)) throw new ApiException(HttpStatus.CONFLICT,"Vehicle registration number already exists");
        Vehicle vehicle=apply(new Vehicle(),request,registration);vehicle.setOwner(owner);
        if(request.primary()){
            vehicles.findByOwnerIdAndStatusOrderByIdDesc(owner.getId(),"ACTIVE").forEach(v->{v.setPrimary(false);vehicles.save(v);});
        }else if(vehicles.countByOwnerIdAndStatus(owner.getId(),"ACTIVE")==0){
            vehicle.setPrimary(true);
        }
        vehicle=vehicles.save(vehicle);
        return ResponseEntity.status(HttpStatus.CREATED).body(toResponse(vehicle));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('CUSTOMER')")
    @Transactional
    public VehicleResponse update(Authentication authentication,@PathVariable Long id,@Valid @RequestBody VehicleRequest request){
        var owner=currentUsers.get(authentication);
        Vehicle vehicle=vehicles.findByIdAndOwnerId(id,owner.getId()).orElseThrow(()->new ApiException(HttpStatus.NOT_FOUND,"Vehicle not found"));
        String registration=normalize(request.registrationNumber());
        var existing=vehicles.findByRegistrationNumberIgnoreCase(registration);
        if(existing.isPresent()&&!existing.get().getId().equals(id)) throw new ApiException(HttpStatus.CONFLICT,"Vehicle registration number already exists");
        vehicle=apply(vehicle,request,registration);
        if(request.primary()) vehicles.findByOwnerIdAndStatusOrderByIdDesc(owner.getId(),"ACTIVE").forEach(v->{if(!v.getId().equals(id)){v.setPrimary(false);vehicles.save(v);}});
        return toResponse(vehicles.save(vehicle));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<Void> deactivate(Authentication authentication,@PathVariable Long id){
        var owner=currentUsers.get(authentication);
        Vehicle vehicle=vehicles.findByIdAndOwnerId(id,owner.getId()).orElseThrow(()->new ApiException(HttpStatus.NOT_FOUND,"Vehicle not found"));
        vehicle.setStatus("INACTIVE");vehicle.setPrimary(false);vehicles.save(vehicle);return ResponseEntity.noContent().build();
    }

    @GetMapping("/lookup/{registrationNumber}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','PARKING_ADMIN','PARKING_OPERATOR','SECURITY_GUARD')")
    public VehicleResponse lookup(@PathVariable String registrationNumber){
        return vehicles.findByRegistrationNumberIgnoreCase(normalize(registrationNumber))
            .map(this::toResponse).orElseThrow(()->new ApiException(HttpStatus.NOT_FOUND,"Vehicle not found"));
    }

    private Vehicle apply(Vehicle vehicle,VehicleRequest r,String registration){
        vehicle.setRegistrationNumber(registration);vehicle.setRegistrationCountry(r.registrationCountry());vehicle.setNickname(r.nickname());vehicle.setVehicleType(r.vehicleType().trim().toUpperCase());vehicle.setModel(r.model());vehicle.setColor(r.color());vehicle.setPrimary(r.primary());return vehicle;
    }
    private String normalize(String registration){return registration.trim().replaceAll("\\s+"," ").toUpperCase();}
    private VehicleResponse toResponse(Vehicle v){return new VehicleResponse(v.getId(),v.getRegistrationNumber(),v.getRegistrationCountry(),v.getNickname(),v.getVehicleType(),v.getModel(),v.getColor(),v.getStatus(),v.isPrimary());}
}
