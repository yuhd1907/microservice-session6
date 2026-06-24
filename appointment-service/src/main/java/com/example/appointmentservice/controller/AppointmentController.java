package com.example.appointmentservice.controller;

import com.example.appointmentservice.model.Appointment;
import com.example.appointmentservice.repository.AppointmentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

import java.util.List;

@RestController
@RequestMapping({"/api/v1/appointments", "/api/v1/appointment"})
@RequiredArgsConstructor
public class AppointmentController {

    private final AppointmentRepository appointmentRepository;
    private final RestTemplate restTemplate;

    @PostMapping
    public ResponseEntity<?> createAppointment(@RequestBody Appointment appointment) {
        if (appointment.getPatientId() == null || appointment.getDoctorId() == null) {
            return ResponseEntity.badRequest().body("patientId and doctorId are required fields");
        }

        // 1. Validate Patient existence via PATIENT-SERVICE
        try {
            ResponseEntity<Object> response = restTemplate.getForEntity(
                    "http://PATIENT-SERVICE/api/v1/patients/" + appointment.getPatientId(), Object.class);
            if (response.getStatusCode() != HttpStatus.OK) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Patient with ID " + appointment.getPatientId() + " not found");
            }
        } catch (HttpClientErrorException.NotFound e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Patient with ID " + appointment.getPatientId() + " not found");
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error communicating with Patient-Service: " + e.getMessage());
        }

        // 2. Validate Doctor existence via DOCTOR-SERVICE
        try {
            ResponseEntity<Object> response = restTemplate.getForEntity(
                    "http://DOCTOR-SERVICE/api/v1/doctors/" + appointment.getDoctorId(), Object.class);
            if (response.getStatusCode() != HttpStatus.OK) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Doctor with ID " + appointment.getDoctorId() + " not found");
            }
        } catch (HttpClientErrorException.NotFound e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Doctor with ID " + appointment.getDoctorId() + " not found");
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error communicating with Doctor-Service: " + e.getMessage());
        }

        // 3. Set default status and save
        if (appointment.getStatus() == null) {
            appointment.setStatus("PENDING");
        }
        Appointment savedAppointment = appointmentRepository.save(appointment);
        return new ResponseEntity<>(savedAppointment, HttpStatus.CREATED);
    }

    @GetMapping
    public ResponseEntity<List<Appointment>> getAllAppointments() {
        return ResponseEntity.ok(appointmentRepository.findAll());
    }
}
