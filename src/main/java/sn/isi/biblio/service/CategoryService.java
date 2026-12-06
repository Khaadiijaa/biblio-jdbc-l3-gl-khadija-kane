package sn.isi.biblio.service;

import sn.isi.biblio.dao.CategoryDao;
import sn.isi.biblio.dao.CategoryDaoImpl;
import sn.isi.biblio.exception.BusinessRuleException;
import sn.isi.biblio.model.Category;

import java.util.Map;

public class CategoryService {

    private final CategoryDao dao = new CategoryDaoImpl();

    public Category add(String label) {
        return dao.save(new Category(requireText(label)));
    }

    public void rename(int id, String label) {
        String clean = requireText(label);
        Category category = dao.findById(id)
                .orElseThrow(() -> new BusinessRuleException("Categorie introuvable."));
        category.setLabel(clean);
        dao.update(category);
    }

    public void delete(int id) {
        dao.findById(id).orElseThrow(() -> new BusinessRuleException("Categorie introuvable."));
        int count = dao.countBooks(id);
        if (count > 0) {
            throw new BusinessRuleException(
                    "Suppression refusee : cette categorie contient encore " + count + " livre(s).");
        }
        dao.deleteById(id);
    }

    public Map<Category, Integer> listWithBookCount() {
        return dao.findAllWithBookCount();
    }

    private String requireText(String text) {
        if (text == null || text.trim().isEmpty()) {
            throw new BusinessRuleException("Le libelle est obligatoire.");
        }
        return text.trim();
    }
}