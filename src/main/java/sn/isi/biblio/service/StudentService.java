package sn.isi.biblio.service;

import sn.isi.biblio.dao.StudentDao;
import sn.isi.biblio.dao.StudentDaoImpl;
import sn.isi.biblio.exception.BusinessRuleException;
import sn.isi.biblio.model.Student;

import java.util.List;
import java.util.Set;

public class StudentService {

    private static final Set<String> LEVELS = Set.of("L1", "L2", "L3", "M1", "M2");

    private final StudentDao dao = new StudentDaoImpl();

    public Student add(String number, String lastName, String firstName,
                       String email, String program, String level) {
        validate(number, lastName, firstName, email, level);
        return dao.save(new Student(number.trim(), lastName.trim(), firstName.trim(),
                email.trim(), blankToNull(program), level.trim().toUpperCase()));
    }

    public void update(int id, String number, String lastName, String firstName,
                       String email, String program, String level) {
        validate(number, lastName, firstName, email, level);
        Student s = dao.findById(id).orElseThrow(() -> new BusinessRuleException("Etudiant introuvable."));
        s.setStudentNumber(number.trim());
        s.setLastName(lastName.trim());
        s.setFirstName(firstName.trim());
        s.setEmail(email.trim());
        s.setProgram(blankToNull(program));
        s.setLevel(level.trim().toUpperCase());
        dao.update(s);
    }

    public void delete(int id) {
        dao.findById(id).orElseThrow(() -> new BusinessRuleException("Etudiant introuvable."));
        dao.deleteById(id);
    }

    public Student get(int id) {
        return dao.findById(id).orElseThrow(() -> new BusinessRuleException("Etudiant introuvable."));
    }

    public List<Student> listAll() {
        return dao.findAll();
    }

    public List<Student> search(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            throw new BusinessRuleException("Saisissez un matricule ou un nom.");
        }
        return dao.search(keyword.trim());
    }

    private void validate(String number, String lastName, String firstName, String email, String level) {
        if (number == null || number.trim().isEmpty()) {
            throw new BusinessRuleException("Le matricule est obligatoire.");
        }
        if (lastName == null || lastName.trim().isEmpty() || firstName == null || firstName.trim().isEmpty()) {
            throw new BusinessRuleException("Le nom et le prenom sont obligatoires.");
        }
        if (email == null || !email.contains("@")) {
            throw new BusinessRuleException("L'email est invalide.");
        }
        if (level == null || !LEVELS.contains(level.trim().toUpperCase())) {
            throw new BusinessRuleException("Le niveau doit etre L1, L2, L3, M1 ou M2.");
        }
    }

    private String blankToNull(String text) {
        return (text == null || text.trim().isEmpty()) ? null : text.trim();
    }
}