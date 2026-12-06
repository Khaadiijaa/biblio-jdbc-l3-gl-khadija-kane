package sn.isi.biblio.service;

import sn.isi.biblio.dao.AuthorDao;
import sn.isi.biblio.dao.AuthorDaoImpl;
import sn.isi.biblio.exception.BusinessRuleException;
import sn.isi.biblio.model.Author;

import java.util.List;

public class AuthorService {

    private final AuthorDao dao = new AuthorDaoImpl();

    public Author add(String lastName, String firstName, String nationality) {
        return dao.save(new Author(requireText(lastName), blankToNull(firstName), blankToNull(nationality)));
    }

    public void update(int id, String lastName, String firstName, String nationality) {
        Author author = dao.findById(id)
                .orElseThrow(() -> new BusinessRuleException("Auteur introuvable."));
        author.setLastName(requireText(lastName));
        author.setFirstName(blankToNull(firstName));
        author.setNationality(blankToNull(nationality));
        dao.update(author);
    }

    public void delete(int id) {
        dao.findById(id).orElseThrow(() -> new BusinessRuleException("Auteur introuvable."));
        int count = dao.countBooks(id);
        if (count > 0) {
            throw new BusinessRuleException(
                    "Suppression refusee : cet auteur a encore " + count + " livre(s).");
        }
        dao.deleteById(id);
    }

    public List<Author> listAll() {
        return dao.findAll();
    }

    public List<Author> search(String keyword) {
        return dao.findByName(requireText(keyword));
    }

    private String requireText(String text) {
        if (text == null || text.trim().isEmpty()) {
            throw new BusinessRuleException("Ce champ est obligatoire.");
        }
        return text.trim();
    }

    private String blankToNull(String text) {
        return (text == null || text.trim().isEmpty()) ? null : text.trim();
    }
}