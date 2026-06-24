package com.example.doctorservice;

import com.example.doctorservice.model.Doctor;
import com.example.doctorservice.repository.DoctorRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class DoctorServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(DoctorServiceApplication.class, args);
    }

    @Bean
    public CommandLineRunner seedData(DoctorRepository doctorRepository) {
        return args -> {
            if (doctorRepository.count() == 0) {
                doctorRepository.save(Doctor.builder()
                        .name("Dr. Nguyen Van A")
                        .specialization("Nội khoa")
                        .experienceYears(10)
                        .email("a.nguyen@hospital.com")
                        .status(true)
                        .build());
                doctorRepository.save(Doctor.builder()
                        .name("Dr. Tran Thi B")
                        .specialization("Ngoại khoa")
                        .experienceYears(8)
                        .email("b.tran@hospital.com")
                        .status(true)
                        .build());
                doctorRepository.save(Doctor.builder()
                        .name("Dr. Le Van C")
                        .specialization("Nhi khoa")
                        .experienceYears(5)
                        .email("c.le@hospital.com")
                        .status(false)
                        .build());
                System.out.println("Seeded initial doctor records.");
            }
        };
    }
}
