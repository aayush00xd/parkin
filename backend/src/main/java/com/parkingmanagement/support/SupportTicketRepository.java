package com.parkingmanagement.support;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SupportTicketRepository extends JpaRepository<SupportTicket,Long> {
    List<SupportTicket> findByCustomerIdOrderByIdDesc(Long customerId);
    List<SupportTicket> findAllByOrderByIdDesc();
}
