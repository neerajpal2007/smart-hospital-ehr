package com.hospital.billing.repository;

import com.hospital.billing.entity.Payment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface PaymentRepository extends JpaRepository<Payment, UUID> {

    List<Payment> findAllByInvoice_IdOrderByPaidAtDesc(UUID invoiceId);
}