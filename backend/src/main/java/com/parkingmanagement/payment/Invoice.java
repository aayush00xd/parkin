package com.parkingmanagement.payment;

import com.parkingmanagement.user.entity.User;
import jakarta.persistence.*;
import java.math.BigDecimal;
import lombok.Getter;
import lombok.Setter;

@Getter @Setter
@Entity @Table(name="invoices")
public class Invoice {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @Column(name="invoice_number",nullable=false,unique=true) private String invoiceNumber;
    @OneToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="payment_id",unique=true) private Payment payment;
    @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="customer_id") private User customer;
    @Column(nullable=false,precision=12,scale=2) private BigDecimal subtotal;
    @Column(name="tax_amount",nullable=false,precision=12,scale=2) private BigDecimal taxAmount;
    @Column(name="total_amount",nullable=false,precision=12,scale=2) private BigDecimal totalAmount;
    @Column(name="pdf_path") private String pdfPath;
}
