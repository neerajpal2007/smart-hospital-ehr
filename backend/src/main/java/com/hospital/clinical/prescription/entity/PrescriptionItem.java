package com.hospital.clinical.prescription.entity;

import com.hospital.clinical.prescription.enums.MedicationRoute;
import jakarta.persistence.*;

import java.math.BigDecimal;
import java.util.UUID;

@Entity
@Table(name = "prescription_items", indexes = {
    @Index(name = "idx_prescription_item_parent", columnList = "prescription_id")
})
public class PrescriptionItem {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "prescription_id", nullable = false)
    private Prescription prescription;

    @Column(name = "medication_name", nullable = false, length = 180)
    private String medicationName;

    @Column(length = 100)
    private String strength;

    @Column(name = "dose_instruction", nullable = false, length = 255)
    private String doseInstruction;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private MedicationRoute route;

    @Column(nullable = false, length = 120)
    private String frequency;

    @Column(name = "duration_days", nullable = false)
    private Integer durationDays;

    @Column(precision = 10, scale = 2)
    private BigDecimal quantity;

    @Column(length = 1000)
    private String instructions;

    public UUID getId() { return id; }
    public Prescription getPrescription() { return prescription; }
    public void setPrescription(Prescription value) { prescription = value; }
    public String getMedicationName() { return medicationName; }
    public void setMedicationName(String value) { medicationName = value; }
    public String getStrength() { return strength; }
    public void setStrength(String value) { strength = value; }
    public String getDoseInstruction() { return doseInstruction; }
    public void setDoseInstruction(String value) { doseInstruction = value; }
    public MedicationRoute getRoute() { return route; }
    public void setRoute(MedicationRoute value) { route = value; }
    public String getFrequency() { return frequency; }
    public void setFrequency(String value) { frequency = value; }
    public Integer getDurationDays() { return durationDays; }
    public void setDurationDays(Integer value) { durationDays = value; }
    public BigDecimal getQuantity() { return quantity; }
    public void setQuantity(BigDecimal value) { quantity = value; }
    public String getInstructions() { return instructions; }
    public void setInstructions(String value) { instructions = value; }
}
