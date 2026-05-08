package com.trainticket.dao;

import com.trainticket.util.HibernateUtil;
import org.hibernate.Session;
import org.hibernate.Transaction;

import java.util.List;
import java.util.Optional;

public abstract class BaseDAO<T, ID> {

    private final Class<T> entityClass;

    protected BaseDAO(Class<T> entityClass) {
        this.entityClass = entityClass;
    }

    protected Session openSession() {
        return HibernateUtil.getSessionFactory().openSession();
    }

    public Optional<T> findById(ID id) {
        try (Session session = openSession()) {
            return Optional.ofNullable(session.get(entityClass, id));
        }
    }

    public List<T> findAll() {
        try (Session session = openSession()) {
            return session.createQuery("FROM " + entityClass.getSimpleName(), entityClass).list();
        }
    }

    public T save(T entity) {
        Session session = openSession();
        Transaction tx = null;
        try {
            tx = session.beginTransaction();
            T merged = session.merge(entity);
            tx.commit();
            return merged;
        } catch (Exception e) {
            if (tx != null) tx.rollback();
            throw new RuntimeException(e);
        } finally {
            session.close();
        }
    }

    public List<T> saveAll(List<T> entities) {
        Session session = openSession();
        Transaction tx = null;
        try {
            tx = session.beginTransaction();
            List<T> results = new java.util.ArrayList<>();
            for (T entity : entities) {
                results.add(session.merge(entity));
            }
            tx.commit();
            return results;
        } catch (Exception e) {
            if (tx != null) tx.rollback();
            throw new RuntimeException(e);
        } finally {
            session.close();
        }
    }

    public void deleteById(ID id) {
        Session session = openSession();
        Transaction tx = null;
        try {
            tx = session.beginTransaction();
            T entity = session.get(entityClass, id);
            if (entity != null) session.remove(entity);
            tx.commit();
        } catch (Exception e) {
            if (tx != null) tx.rollback();
            throw new RuntimeException(e);
        } finally {
            session.close();
        }
    }

    public boolean existsById(ID id) {
        try (Session session = openSession()) {
            return session.get(entityClass, id) != null;
        }
    }
}
