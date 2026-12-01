package com.hospital.billing.service;

import com.hospital.billing.dto.*;
import com.hospital.billing.entity.*;
import com.hospital.billing.enums.*;
import com.hospital.billing.repository.*;

import com.hospital.patient.entity.Patient;
import com.hospital.patient.repository.PatientRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.UUID;

@Service
public class BillingService {

    private final InvoiceRepository invoiceRepository;
    private final PaymentRepository paymentRepository;
    private final PatientRepository patientRepository;

    public BillingService(
        InvoiceRepository invoiceRepository,
        PaymentRepository paymentRepository,
        PatientRepository patientRepository
    ) {
        this.invoiceRepository = invoiceRepository;
        this.paymentRepository = paymentRepository;
        this.patientRepository = patientRepository;
    }

    // ---------------- CREATE INVOICE ----------------

    @Transactional
    public InvoiceResponse createInvoice(InvoiceCreateRequest request) {

        Patient patient = patientRepository.findById(request.patientId())
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND, "Patient not found"
            ));

        LocalDate today = LocalDate.now();

        if (request.dueDate() != null &&
            request.dueDate().isBefore(today)) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Due date cannot be before the invoice issue date"
            );
        }

        Invoice invoice = new Invoice();

        invoice.setInvoiceNumber(generateInvoiceNumber());
        invoice.setPatient(patient);
        invoice.setIssueDate(today);
        invoice.setDueDate(request.dueDate());

        BigDecimal subtotal = BigDecimal.ZERO;

        for (InvoiceItemRequest itemRequest : request.items()) {

            BigDecimal lineTotal = itemRequest.unitPrice()
                .multiply(BigDecimal.valueOf(itemRequest.quantity()))
                .setScale(2, RoundingMode.HALF_UP);

            InvoiceItem item = new InvoiceItem();
            item.setChargeType(itemRequest.chargeType());
            item.setDescription(itemRequest.description().trim());
            item.setQuantity(itemRequest.quantity());
            item.setUnitPrice(itemRequest.unitPrice());
            item.setLineTotal(lineTotal);

            invoice.addItem(item);

            subtotal = subtotal.add(lineTotal);
        }

        subtotal = subtotal.setScale(2, RoundingMode.HALF_UP);

        BigDecimal discount = request.discountAmount()
            .setScale(2, RoundingMode.HALF_UP);

        if (discount.compareTo(subtotal) > 0) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Discount cannot exceed subtotal"
            );
        }

        BigDecimal taxableAmount = subtotal.subtract(discount);

        BigDecimal taxAmount = taxableAmount
            .multiply(request.taxRate())
            .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);

        BigDecimal total = taxableAmount.add(taxAmount)
            .setScale(2, RoundingMode.HALF_UP);

        invoice.setSubtotal(subtotal);
        invoice.setDiscountAmount(discount);
        invoice.setTaxRate(request.taxRate());
        invoice.setTaxAmount(taxAmount);
        invoice.setTotalAmount(total);
        invoice.setPaidAmount(BigDecimal.ZERO);
        invoice.setStatus(InvoiceStatus.ISSUED);

        Invoice saved = invoiceRepository.save(invoice);

        return toInvoiceResponse(saved);
    }

    // ---------------- GET ALL INVOICES ----------------

    @Transactional(readOnly = true)
    public List<InvoiceResponse> getAllInvoices() {

        return invoiceRepository.findAllByOrderByCreatedAtDesc()
            .stream()
            .map(this::toInvoiceResponse)
            .toList();
    }

    // ---------------- GET PATIENT INVOICES ----------------

    @Transactional(readOnly = true)
    public List<InvoiceResponse> getMyInvoices(String username) {

        return invoiceRepository
            .findAllByPatient_User_UsernameOrderByCreatedAtDesc(username)
            .stream()
            .map(this::toInvoiceResponse)
            .toList();
    }

    // ---------------- GET SINGLE INVOICE ----------------

    @Transactional(readOnly = true)
    public InvoiceResponse getInvoice(UUID invoiceId) {

        Invoice invoice = invoiceRepository.findById(invoiceId)
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND, "Invoice not found"
            ));

        return toInvoiceResponse(invoice);
    }

    // ---------------- RECORD PAYMENT ----------------

    @Transactional
    public PaymentResponse recordPayment(
        UUID invoiceId,
        PaymentCreateRequest request
    ) {

        Invoice invoice = invoiceRepository.findByIdForUpdate(invoiceId)
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND, "Invoice not found"
            ));

        if (invoice.getStatus() == InvoiceStatus.CANCELLED) {
            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "Cannot pay a cancelled invoice"
            );
        }

        BigDecimal balance = invoice.getTotalAmount()
            .subtract(invoice.getPaidAmount());

        BigDecimal amount = request.amount()
            .setScale(2, RoundingMode.HALF_UP);

        if (amount.compareTo(balance) > 0) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Payment amount exceeds outstanding balance"
            );
        }

        Payment payment = new Payment();
        payment.setInvoice(invoice);
        payment.setAmount(amount);
        payment.setMethod(request.method());
        payment.setReferenceNumber(request.referenceNumber());
        payment.setStatus(PaymentStatus.COMPLETED);

        invoice.setPaidAmount(
            invoice.getPaidAmount().add(amount)
                .setScale(2, RoundingMode.HALF_UP)
        );

        if (invoice.getPaidAmount().compareTo(invoice.getTotalAmount()) == 0) {
            invoice.setStatus(InvoiceStatus.PAID);
        } else {
            invoice.setStatus(InvoiceStatus.PARTIALLY_PAID);
        }

        paymentRepository.save(payment);
        invoiceRepository.save(invoice);

        return toPaymentResponse(payment);
    }

    // ---------------- PAYMENT HISTORY ----------------

    @Transactional(readOnly = true)
    public List<PaymentResponse> getPayments(UUID invoiceId) {

        if (!invoiceRepository.existsById(invoiceId)) {
            throw new ResponseStatusException(
                HttpStatus.NOT_FOUND, "Invoice not found"
            );
        }

        return paymentRepository
            .findAllByInvoice_IdOrderByPaidAtDesc(invoiceId)
            .stream()
            .map(this::toPaymentResponse)
            .toList();
    }

    // ---------------- HELPERS ----------------

    private String generateInvoiceNumber() {

        String date = LocalDate.now()
            .format(DateTimeFormatter.ofPattern("yyyyMMdd"));

        // Random suffix makes collisions extremely unlikely.
        return "INV-" + date + "-" +
            UUID.randomUUID().toString()
                .substring(0, 8).toUpperCase();
    }

    private InvoiceResponse toInvoiceResponse(Invoice invoice) {

        Patient patient = invoice.getPatient();

        BigDecimal balance = invoice.getTotalAmount()
            .subtract(invoice.getPaidAmount())
            .setScale(2, RoundingMode.HALF_UP);

        List<InvoiceItemResponse> items = invoice.getItems()
            .stream()
            .map(item -> new InvoiceItemResponse(
                item.getId(),
                item.getChargeType(),
                item.getDescription(),
                item.getQuantity(),
                item.getUnitPrice(),
                item.getLineTotal()
            ))
            .toList();

        return new InvoiceResponse(
            invoice.getId(),
            invoice.getInvoiceNumber(),
            patient.getId(),
            patient.getFirstName() + " " + patient.getLastName(),
            patient.getMedicalRecordNumber(),
            items,
            invoice.getSubtotal(),
            invoice.getDiscountAmount(),
            invoice.getTaxRate(),
            invoice.getTaxAmount(),
            invoice.getTotalAmount(),
            invoice.getPaidAmount(),
            balance,
            invoice.getIssueDate(),
            invoice.getDueDate(),
            invoice.getStatus(),
            invoice.getCreatedAt()
        );
    }

    private PaymentResponse toPaymentResponse(Payment payment) {

        return new PaymentResponse(
            payment.getId(),
            payment.getInvoice().getId(),
            payment.getInvoice().getInvoiceNumber(),
            payment.getAmount(),
            payment.getMethod(),
            payment.getStatus(),
            payment.getReferenceNumber(),
            payment.getPaidAt()
        );
    }
}