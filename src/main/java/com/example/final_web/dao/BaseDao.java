package com.example.final_web.dao;

import java.util.List;
import java.util.Optional;

public interface BaseDao<T, ID> {

    <S extends T> S save(S entity);

    Optional<T> findById(ID id);

    List<T> findAll();

    boolean existsById(ID id);

    void deleteById(ID id);

    void delete(T entity);

    long count();
}
