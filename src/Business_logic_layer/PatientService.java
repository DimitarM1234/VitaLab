package Business_logic_layer;

import Data_access_layer.repo.PatientRepository;
import Exceptions.AuthException;
import Exceptions.EntityNotFoundException;
import Exceptions.ValidationException;
import Models.Patient;
import Security.AccessGuard;
import java.util.ArrayList;
public class PatientService {
    private PatientRepository patients;
    private AccessGuard guard;
    public PatientService(PatientRepository patients, AccessGuard guard) {
        this.patients = patients;
        this.guard = guard;
    }
    public void add(Patient patient) throws AuthException, ValidationException {
        guard.requireStaff();
        checkPatient(patient, false);
        patients.add(patient);
    }
    public void update(Patient patient) throws AuthException, ValidationException, EntityNotFoundException {
        guard.requireStaff();
        checkPatient(patient, true);
        if (!patients.update(patient)) {
            throw new EntityNotFoundException("Пациентът не е намерен.");
        }
    }
    public void delete(int id) throws AuthException, EntityNotFoundException {
        guard.requireStaff();
        if (!patients.delete(id)) {
            throw new EntityNotFoundException("Пациентът не е намерен.");
        }
    }
    public Patient findById(int id) throws AuthException, EntityNotFoundException {
        guard.requireStaff();
        Patient patient = patients.findById(id);
        if (patient == null) {
            throw new EntityNotFoundException("Пациентът не е намерен.");
        }
        return patient;
    }
    public ArrayList<Patient> findByName(String name) throws AuthException, ValidationException {
        guard.requireStaff();
        if (name == null || name.isBlank()) {
            throw new ValidationException("Въведете име за търсене.");
        }
        return patients.findByName(name.trim());
    }
    public Patient findByEgn(String egn) throws AuthException, ValidationException {
        guard.requireStaff();
        validateEgn(egn);
        return patients.findByEgn(egn);
    }
    private void validateEgn(String egn) throws ValidationException {
        if (egn == null || !egn.matches("[0-9]{10}")) {
            throw new ValidationException("ЕГН трябва да съдържа точно 10 цифри.");
        }
    }
    private void checkPatient(Patient patient, boolean editing) throws ValidationException {
        if (patient == null || patient.getFullName() == null || patient.getBirthDate() == null
                || patient.getPhone() == null || patient.getEmail() == null) {
            throw new ValidationException("Липсват данни за пациента.");
        }
        validateEgn(patient.getEgn());
        Patient existing = patients.findByEgn(patient.getEgn());
        if (existing != null && (!editing || existing.getId() != patient.getId())) {
            throw new ValidationException("Вече има пациент с това ЕГН.");
        }
    }
}
