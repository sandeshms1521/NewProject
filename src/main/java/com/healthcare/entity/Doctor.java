package com.healthcare.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "doctors")
@Getter
@Setter
@NoArgsConstructor
@PrimaryKeyJoinColumn(name = "id")
public class Doctor extends User {

    @NotBlank
    @Column(nullable = false, length = 100)
    private String specialization;

    @NotBlank
    @Column(name = "license_number", nullable = false, length = 50, unique = true)
    private String licenseNumber;

    @Column(name = "experience_years")
    @PositiveOrZero
    private Integer experienceYears;

    @Column(name = "consultation_fee", nullable = false, precision = 10, scale = 2)
    @NotNull
    private BigDecimal consultationFee;

    @ElementCollection(targetClass = DayOfWeek.class)
    @Enumerated(EnumType.STRING)
    @CollectionTable(name = "doctor_availability", joinColumns = @JoinColumn(name = "doctor_id"))
    @Column(name = "available_day")
    private Set<DayOfWeek> availableDays = new HashSet<>();

    @OneToMany(mappedBy = "doctor", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<Appointment> appointments = new HashSet<>();

    @OneToMany(mappedBy = "doctor", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<MedicalRecord> medicalRecords = new HashSet<>();

    @Column(columnDefinition = "TEXT")
    private String biography;

    @Column(name = "education", columnDefinition = "TEXT")
    private String education;

    @Column(name = "is_available")
    private boolean available = true;

    public Doctor(String username, String email, String password, String firstName, String lastName,
                 String specialization, String licenseNumber, BigDecimal consultationFee) {
        super(username, email, password, firstName, lastName);
        this.specialization = specialization;
        this.licenseNumber = licenseNumber;
        this.consultationFee = consultationFee;
    }

    public void addAppointment(Appointment appointment) {
        appointments.add(appointment);
        appointment.setDoctor(this);
    }

    public void removeAppointment(Appointment appointment) {
        appointments.remove(appointment);
        appointment.setDoctor(null);
    }

    public void addMedicalRecord(MedicalRecord medicalRecord) {
        medicalRecords.add(medicalRecord);
        medicalRecord.setDoctor(this);
    }

    public void removeMedicalRecord(MedicalRecord medicalRecord) {
        medicalRecords.remove(medicalRecord);
        medicalRecord.setDoctor(null);
    }

    public void addAvailableDay(DayOfWeek day) {
        availableDays.add(day);
    }

    public void removeAvailableDay(DayOfWeek day) {
        availableDays.remove(day);
    }

    public boolean isAvailableOn(DayOfWeek day) {
        return availableDays.contains(day);
    }

    @Override
    public String toString() {
        return "Doctor{" +
                "id=" + getId() +
                ", username='" + getUsername() + '\'' +
                ", firstName='" + getFirstName() + '\'' +
                ", lastName='" + getLastName() + '\'' +
                ", specialization='" + specialization + '\'' +
                ", licenseNumber='" + licenseNumber + '\'' +
                ", experienceYears=" + experienceYears +
                ", consultationFee=" + consultationFee +
                '}';
    }
}
