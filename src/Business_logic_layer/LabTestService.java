package Business_logic_layer;

import Data_access_layer.repo.LabTestRepository;
import Exceptions.AuthException;
import Exceptions.EntityNotFoundException;
import Exceptions.ValidationException;
import Models.LabTest;
import Security.AccessGuard;
import java.util.ArrayList;
import java.util.Comparator;
public class LabTestService {
    private LabTestRepository tests;
    private AccessGuard guard;
    public LabTestService(LabTestRepository tests, AccessGuard guard) {
        this.tests = tests;
        this.guard = guard;
    }
    public void add(LabTest test) throws AuthException, ValidationException {
        guard.requireStaff();
        validateTest(test, false);
        tests.add(test);
    }
    public void update(LabTest test) throws AuthException, ValidationException, EntityNotFoundException {
        guard.requireStaff();
        validateTest(test, true);
        if (!tests.update(test)) {
            throw new EntityNotFoundException("Изследването не е намерено.");
        }
    }
    public void delete(int id) throws AuthException, EntityNotFoundException {
        guard.requireStaff();
        if (!tests.delete(id)) {
            throw new EntityNotFoundException("Изследването не е намерено.");
        }
    }
    public LabTest findById(int id) throws AuthException, EntityNotFoundException {
        guard.requireStaff();
        LabTest test = tests.findById(id);
        if (test == null) {
            throw new EntityNotFoundException("Изследването не е намерено.");
        }
        return test;
    }
    public ArrayList<LabTest> findAll() throws AuthException {
        guard.requireStaff();
        return tests.findAll();
    }
    public ArrayList<LabTest> filterByCategory(String category) throws AuthException, ValidationException {
        guard.requireStaff();
        if (category == null || category.isBlank()) {
            throw new ValidationException("Въведете вид изследване.");
        }
        ArrayList<LabTest> matches = new ArrayList<>();
        for (LabTest test : tests.findAll()) {
            if (test.getCategoryName().equalsIgnoreCase(category.trim())) {
                matches.add(test);
            }
        }
        return matches;
    }
    public ArrayList<LabTest> sortByPrice() throws AuthException {
        ArrayList<LabTest> sorted = findAll();
        sorted.sort(Comparator.comparingDouble(LabTest::getPrice));
        return sorted;
    }
    private void validateTest(LabTest test, boolean editing) throws ValidationException {
        if (test == null || test.getCode() == null || test.getName() == null || test.getUnit() == null) {
            throw new ValidationException("Липсват данни за изследването.");
        }
        if (test.getCode().length() > 20 || test.getName().length() > 120 || test.getUnit().length() > 30) {
            throw new ValidationException("Кодът, името или мерната единица са твърде дълги.");
        }
        if (!Double.isFinite(test.getPrice()) || test.getPrice() > 99999999.99) {
            throw new ValidationException("Невалидна цена.");
        }
        for (LabTest existing : tests.findAll()) {
            if (editing && existing.getId() == test.getId()) {
                continue;
            }
            if (existing.getCode().equalsIgnoreCase(test.getCode())) {
                throw new ValidationException("Вече има изследване с този код.");
            }
        }
    }
}
