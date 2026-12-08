package com.hospital.billing.service;
import com.hospital.billing.repository.InvoiceRepository;
import com.hospital.billing.repository.PaymentRepository;
import com.hospital.patient.repository.PatientRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import java.util.Optional;
import java.util.UUID;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
@ExtendWith(MockitoExtension.class)
class BillingServiceTest {
 @Mock InvoiceRepository invoiceRepository; @Mock PaymentRepository paymentRepository;
 @Mock PatientRepository patientRepository; @InjectMocks BillingService service;
 @Test void unknownInvoiceReturnsNotFound() {
  UUID id=UUID.randomUUID(); when(invoiceRepository.findById(id)).thenReturn(Optional.empty());
  ResponseStatusException ex=assertThrows(ResponseStatusException.class,()->service.getInvoice(id));
  assertEquals(HttpStatus.NOT_FOUND,ex.getStatusCode());
 }
 @Test void paymentHistoryRequiresExistingInvoice() {
  UUID id=UUID.randomUUID(); when(invoiceRepository.existsById(id)).thenReturn(false);
  ResponseStatusException ex=assertThrows(ResponseStatusException.class,()->service.getPayments(id));
  assertEquals(HttpStatus.NOT_FOUND,ex.getStatusCode()); verifyNoInteractions(paymentRepository);
 }
}