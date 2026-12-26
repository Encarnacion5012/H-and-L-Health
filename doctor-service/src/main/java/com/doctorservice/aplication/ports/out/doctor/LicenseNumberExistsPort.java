package com.doctorservice.aplication.ports.out.doctor;

public interface LicenseNumberExistsPort {
    boolean existsByLicenseNumber(String licenseNumber);
}
