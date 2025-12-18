package ru.fa.polyclinic.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.fa.polyclinic.entity.Doctor;
import ru.fa.polyclinic.repository.DoctorRepository;

import java.util.Comparator;
import java.util.List;

@Service
public class DoctorService {

    private final DoctorRepository doctorRepository;

    public DoctorService(DoctorRepository doctorRepository) {
        this.doctorRepository = doctorRepository;
    }

    public List<Doctor> list(String q, String sort) {
        List<Doctor> doctors = (q == null || q.isBlank())
                ? doctorRepository.findAll()
                : doctorRepository.search(q.trim());

        if (sort == null || sort.isBlank()) sort = "name";

        return doctors.stream()
                .sorted(getComparator(sort))
                .toList();
    }

    private Comparator<Doctor> getComparator(String sort) {
        return switch (sort) {
            case "specialization" -> Comparator.comparing(Doctor::getSpecialization, Comparator.nullsLast(String.CASE_INSENSITIVE_ORDER))
                    .thenComparing(Doctor::getLastName, Comparator.nullsLast(String.CASE_INSENSITIVE_ORDER));
            case "cabinet" -> Comparator.comparing(Doctor::getCabinet, Comparator.nullsLast(String.CASE_INSENSITIVE_ORDER))
                    .thenComparing(Doctor::getLastName, Comparator.nullsLast(String.CASE_INSENSITIVE_ORDER));
            case "id" -> Comparator.comparing(Doctor::getId, Comparator.nullsLast(Comparator.naturalOrder()));
            default -> Comparator
                    .comparing(Doctor::getLastName, Comparator.nullsLast(String.CASE_INSENSITIVE_ORDER))
                    .thenComparing(Doctor::getFirstName, Comparator.nullsLast(String.CASE_INSENSITIVE_ORDER))
                    .thenComparing(Doctor::getMiddleName, Comparator.nullsLast(String.CASE_INSENSITIVE_ORDER));
        };
    }

    public Doctor getById(Long id) {
        return doctorRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Врач не найден"));
    }

    @Transactional
    public Doctor create(Doctor doctor) {
        doctor.setId(null);
        return doctorRepository.save(doctor);
    }

    @Transactional
    public Doctor update(Long id, Doctor updated) {
        Doctor existing = getById(id);

        existing.setLastName(updated.getLastName());
        existing.setFirstName(updated.getFirstName());
        existing.setMiddleName(updated.getMiddleName());
        existing.setSpecialization(updated.getSpecialization());
        existing.setCabinet(updated.getCabinet());
        existing.setPhone(updated.getPhone());
        existing.setEmail(updated.getEmail());

        return doctorRepository.save(existing);
    }

    @Transactional
    public void delete(Long id) {
        if (!doctorRepository.existsById(id)) {
            throw new IllegalArgumentException("Врач не найден");
        }
        doctorRepository.deleteById(id);
    }
}