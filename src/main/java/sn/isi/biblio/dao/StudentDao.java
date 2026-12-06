package sn.isi.biblio.dao;

import sn.isi.biblio.model.Student;

import java.util.List;

public interface StudentDao extends GenericDao<Student, Integer> {
    List<Student> search(String keyword);
}