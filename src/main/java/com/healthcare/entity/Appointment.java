package com.healthcare.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Entity
@Table(name = "appointments")
@Getter
@Setter
@NoArgsConstructor
public class Appointment extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "patient_id", nullable = false)
    @NotNull
    private Patient patient;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "doctor_id", nullable = false)
    @NotNull
    private Doctor doctor;

    @Column(name = "appointment_date", nullable = false)
    @FutureOrPresent
    private LocalDate appointmentDate;

    @Column(name = "start_time", nullable = false)
    @NotNull
    private LocalTime startTime;

    @Column(name = "end_time", nullable = false)
    @NotNull
    private LocalTime endTime;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private AppointmentStatus status = AppointmentStatus.PENDING;

    @Column(columnDefinition = "TEXT")
    private String reason;

    @Column(columnDefinition = "TEXT")
    private String notes;

    @Column(name = "cancellation_reason", columnDefinition = "TEXT")
    private String cancellationReason;

    @Column(name = "is_follow_up")
    private boolean followUp = false;

    @Column(name = "previous_appointment_id")
    private Long previousAppointmentId;

    public Appointment(Patient patient, Doctor doctor, LocalDate appointmentDate, 
                      LocalTime startTime, LocalTime endTime, String reason) {
        this.patient = patient;
        this.doctor = doctor;
        this.appointmentDate = appointmentDate;
        this.startTime = startTime;
        this.endTime = endTime;
        this.reason = reason;
    }

    public enum AppointmentStatus {
        PENDING("Pending"),
        CONFIRMED("Confirmed"),
        CANCELLED("Cancelled"),
        COMPLETED("Completed"),
        NO_SHOW("No Show"),
        RESCHEDULED("Rescheduled");

        private final String displayName;

        AppointmentStatus(String displayName) {
            this.displayName = displayName;
        }

        public String getDisplayName() {
            return displayName;
        }
    }

    public boolean isUpcoming() {
        LocalDateTime appointmentDateTime = LocalDateTime.of(appointmentDate, startTime);
        return (status == AppointmentStatus.CONFIRMED || status == AppointmentStatus.PENDING) 
               && appointmentDateTime.isAfter(LocalDateTime.now());
    }

    public boolean isPast() {
        LocalDateTime appointmentDateTime = LocalDateTime.of(appointmentDate, startTime);
        return appointmentDateTime.isBefore(LocalDateTime.now());
    }

    public boolean isCancellable() {
        LocalDateTime appointmentDateTime = LocalDateTime.of(appointmentDate, startTime);
        return (status == AppointmentStatus.CONFIRMED || status == AppointmentStatus.PENDING) 
               && appointmentDateTime.isAfter(LocalDateTime.now().plusHours(24));
    }

    @Override
    public String toString() {
        return "Appointment{" +
                "id=" + getId() +
                ", patientId=" + (patient != null ? patient.getId() : null) +
                ", doctorId=" + (doctor != null ? doctor.getId() : null) +
                ", appointmentDate=" + appointmentDate +
                ", startTime=" + startTime +
                ", endTime=" + endTime +
                ", status=" + status +
                '}';
    }
}
