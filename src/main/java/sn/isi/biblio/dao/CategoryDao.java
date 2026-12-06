package sn.isi.biblio.dao;

import sn.isi.biblio.model.Category;

import java.util.Map;

public interface CategoryDao extends GenericDao<Category, Integer> {
    Map<Category, Integer> findAllWithBookCount();

    int countBooks(int categoryId);
}