package com.example.final_web.dao;

import java.util.List;
import java.util.Optional;

public interface BaseDao<T, ID> {

    T save(T entity);

    Optional<T> findById(ID id);

    List<T> findAll();

    boolean existsById(ID id);

    void deleteById(ID id);

    void delete(T entity);

    long count();
}
