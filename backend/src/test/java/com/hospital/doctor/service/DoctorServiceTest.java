package com.hospital.doctor.service;
import com.hospital.doctor.repository.DoctorRepository;
import com.hospital.department.repository.DepartmentRepository;
import com.hospital.user.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.server.ResponseStatusException;
import java.util.Optional;
import java.util.UUID;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
@ExtendWith(MockitoExtension.class)
class DoctorServiceTest {
 @Mock DoctorRepository doctorRepository; @Mock DepartmentRepository departmentRepository;
 @Mock UserRepository userRepository; @Mock PasswordEncoder passwordEncoder;
 @InjectMocks DoctorService service;
 @Test void unknownDoctorReturnsNotFound() {
  UUID id=UUID.randomUUID(); when(doctorRepository.findById(id)).thenReturn(Optional.empty());
  ResponseStatusException ex=assertThrows(ResponseStatusException.class,()->service.getById(id));
  assertEquals(HttpStatus.NOT_FOUND,ex.getStatusCode());
 }
 @Test void blankSpecializationIsRejected() {
  ResponseStatusException ex=assertThrows(ResponseStatusException.class,()->service.searchBySpecialization("  "));
  assertEquals(HttpStatus.BAD_REQUEST,ex.getStatusCode()); verifyNoInteractions(doctorRepository);
 }
}