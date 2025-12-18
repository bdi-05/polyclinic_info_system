package ru.fa.polyclinic.service;

import ru.fa.polyclinic.entity.Patient;
import ru.fa.polyclinic.repository.PatientRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.List;

@Service
public class PatientService {

    private final PatientRepository patientRepository;

    public PatientService(PatientRepository patientRepository) {
        this.patientRepository = patientRepository;
    }

    public List<Patient> list(String q, String sort) {
        List<Patient> patients = (q == null || q.isBlank())
                ? patientRepository.findAll()
                : patientRepository.search(q.trim());

        // Сортировка на уровне приложения — проще и стабильно для курсовой
        if (sort == null || sort.isBlank()) sort = "name";

        return patients.stream()
                .sorted(getComparator(sort))
                .toList();
    }

    private Comparator<Patient> getComparator(String sort) {
        return switch (sort) {
            case "birthDate" -> Comparator.comparing(Patient::getBirthDate, Comparator.nullsLast(Comparator.naturalOrder()));
            case "id" -> Comparator.comparing(Patient::getId, Comparator.nullsLast(Comparator.naturalOrder()));
            default -> Comparator
                    .comparing(Patient::getLastName, Comparator.nullsLast(String.CASE_INSENSITIVE_ORDER))
                    .thenComparing(Patient::getFirstName, Comparator.nullsLast(String.CASE_INSENSITIVE_ORDER))
                    .thenComparing(Patient::getMiddleName, Comparator.nullsLast(String.CASE_INSENSITIVE_ORDER));
        };
    }

    public Patient getById(Long id) {
        return patientRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Пациент не найден"));
    }

    @Transactional
    public Patient create(Patient patient) {
        patient.setId(null);
        return patientRepository.save(patient);
    }

    @Transactional
    public Patient update(Long id, Patient updated) {
        Patient existing = getById(id);

        existing.setLastName(updated.getLastName());
        existing.setFirstName(updated.getFirstName());
        existing.setMiddleName(updated.getMiddleName());
        existing.setBirthDate(updated.getBirthDate());
        existing.setPhone(updated.getPhone());
        existing.setEmail(updated.getEmail());
        existing.setPolicyNumber(updated.getPolicyNumber());

        return patientRepository.save(existing);
    }

    @Transactional
    public void delete(Long id) {
        if (!patientRepository.existsById(id)) {
            throw new IllegalArgumentException("Пациент не найден");
        }
        patientRepository.deleteById(id);
    }
}