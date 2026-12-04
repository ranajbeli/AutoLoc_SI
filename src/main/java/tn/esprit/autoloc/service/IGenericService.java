package tn.esprit.autoloc.service;

import java.util.List;

public interface IGenericService<T, K> {
    T create(T entity);
    T findById(K id);
    List<T> findAll();
    T update(K id, T entity);
    void deleteById(K id);
}
