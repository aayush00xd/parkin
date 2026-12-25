package com.parkingmanagement.analytics;

import com.parkingmanagement.analytics.AnalyticsDtos.AnalyticsResponse;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/reports")
public class AnalyticsController {
    private final AnalyticsService service;
    public AnalyticsController(AnalyticsService service){this.service=service;}

    @GetMapping("/dashboard")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','PARKING_ADMIN')")
    public AnalyticsResponse dashboard(){return service.dashboard();}

    @GetMapping(value="/export/csv",produces="text/csv")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','PARKING_ADMIN')")
    public org.springframework.http.ResponseEntity<byte[]> csv(){
        var response=service.dashboard();String csv="metric,value\nlocations,"+response.summary().locations()+"\nslots,"+response.summary().slots()+"\noccupied_slots,"+response.summary().occupiedSlots()+"\nactive_sessions,"+response.summary().activeSessions()+"\ntodays_revenue,"+response.summary().todaysRevenue()+"\n";
        return org.springframework.http.ResponseEntity.ok().header(org.springframework.http.HttpHeaders.CONTENT_DISPOSITION,"attachment; filename=parking-report.csv").contentType(MediaType.parseMediaType("text/csv")).body(csv.getBytes(java.nio.charset.StandardCharsets.UTF_8));
    }
}
