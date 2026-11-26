package kigali.clinic.rw.service;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import kigali.clinic.rw.domain.Appointment;
import kigali.clinic.rw.domain.AppointmentStatus;
import kigali.clinic.rw.domain.Doctor;
import kigali.clinic.rw.domain.Office;
import kigali.clinic.rw.domain.Specialization;
import kigali.clinic.rw.repository.AppointmentRepository;
import kigali.clinic.rw.repository.DoctorRepository;
import kigali.clinic.rw.repository.OfficeRepository;
import kigali.clinic.rw.repository.SpecializationRepository;

@Service
public class DoctorService {

    @Autowired
    private DoctorRepository doctorRepo;

    @Autowired
    private SpecializationRepository specRepo;

    @Autowired
    private OfficeRepository offRepo;

    @Autowired
    private AppointmentRepository appointmentRepo;

    public String saveDoctor(Doctor doctor) {
        doctorRepo.save(doctor);
        return "Doctor saved successfully";
    }

    public List<Doctor> getAllDoctors() {
        return doctorRepo.findAll();
    }

    public Optional<Doctor> getDoctorById(UUID id) {
        return doctorRepo.findById(id);
    }

    public List<Doctor> getDoctorsBySpecialization(String name) {
        return doctorRepo.findDoctorsBySpecializationName(name);
    }

    public List<Doctor> getDoctorsWithoutOffice() {
        return doctorRepo.findDoctorsWithoutOffice();
    }

    public List<Doctor> searchDoctors(String name) {
        return doctorRepo.searchByName(name);
    }

    @Transactional
    public String addSpecialization(UUID doctorId, UUID specializationId) {
        Optional<Doctor> existingDoctor = doctorRepo.findById(doctorId);
        if (existingDoctor.isEmpty()) {
            return "The doctor with that id does not exist";
        }
        Optional<Specialization> existingSpec = specRepo.findById(specializationId);
        if (existingSpec.isEmpty()) {
            return "That specialization does not exist";
        }
        Doctor doctor = existingDoctor.get();
        Specialization specialization = existingSpec.get();
        if (doctor.getSpecializations().contains(specialization)) {
            return "The doctor already has that specialization";
        }
        doctor.getSpecializations().add(specialization);
        doctorRepo.save(doctor);
        return "Specialization added to the doctor";
    }

    @Transactional
    public String removeSpecialization(UUID doctorId, UUID specializationId) {
        Optional<Doctor> existingDoctor = doctorRepo.findById(doctorId);
        if (existingDoctor.isEmpty()) {
            return "The doctor with that id does not exist";
        }
        Optional<Specialization> existingSpec = specRepo.findById(specializationId);
        if (existingSpec.isEmpty()) {
            return "That specialization does not exist";
        }
        Doctor doctor = existingDoctor.get();
        Specialization specialization = existingSpec.get();
        if (!doctor.getSpecializations().contains(specialization)) {
            return "The doctor does not have that specialization";
        }
        doctor.getSpecializations().remove(specialization);
        doctorRepo.save(doctor);
        return "Specialization removed from the doctor";
    }

    public String changeOffice(UUID doctorId, int officeNumber) {
        Optional<Doctor> existingDoctor = doctorRepo.findById(doctorId);
        if (existingDoctor.isEmpty()) {
            return "The doctor with that id does not exist";
        }
        Optional<Office> existingOffice = offRepo.findByOfficeNumber(officeNumber);
        if (existingOffice.isEmpty()) {
            return "The office with that office number does not exist";
        }
        if (doctorRepo.existsByOfficeAndIdNot(existingOffice.get(), doctorId)) {
            return "That office is taken by other doctor";
        }
        Doctor doctor = existingDoctor.get();
        doctor.setOffice(existingOffice.get());
        doctorRepo.save(doctor);
        return "Office changed successfully";
    }

    public Optional<List<Appointment>> getAgenda(UUID doctorId, LocalDate date) {
        return doctorRepo.findById(doctorId)
                .map(doctor -> appointmentRepo.findByDoctorAndAppointmentDateAndStatusNot(
                        doctor, date, AppointmentStatus.CANCELLED));
    }

    public String updateDoctor(UUID id, Doctor updated) {
        Optional<Doctor> existing = doctorRepo.findById(id);
        if (existing.isEmpty()) {
            return "Doctor not found";
        }
        Doctor doctor = existing.get();
        doctor.setFirstName(updated.getFirstName());
        doctor.setLastName(updated.getLastName());
        doctor.setDateOfBirth(updated.getDateOfBirth());
        doctor.setOffice(updated.getOffice());
        doctorRepo.save(doctor);
        return "Doctor updated successfully";
    }

    public String deleteDoctor(UUID id) {
        if (doctorRepo.findById(id).isEmpty()) {
            return "Doctor not found";
        }
        doctorRepo.deleteById(id);
        return "Doctor deleted successfully";
    }
}
