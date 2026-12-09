package jm.task.core.jdbc.dao;

import jm.task.core.jdbc.model.User;
import jm.task.core.jdbc.util.Util;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;


import java.util.List;

public class UserDaoHibernateImpl implements UserDao {
    private final SessionFactory sessionFactory = Util.getSessionFactory();


    @Override
    public void createUsersTable() {
        try (Session session = sessionFactory.openSession()) {


            Transaction transaction = session.beginTransaction();

            session.createNativeQuery(
                    "CREATE TABLE IF NOT EXISTS Users (" +
                            "ID BIGINT PRIMARY KEY AUTO_INCREMENT, " +
                            "NAME VARCHAR(50) NOT NULL, " +
                            "LASTNAME VARCHAR(50) NOT NULL, " +
                            "AGE TINYINT NOT NULL)"
            ).executeUpdate();
            transaction.commit();
        }
    }

    @Override
    public void dropUsersTable() {
        try (Session session = sessionFactory.openSession()) {

            Transaction transaction = session.beginTransaction();

            session.createNativeQuery("DROP TABLE IF EXISTS Users").executeUpdate();

            transaction.commit();
        }

    }

    @Override
    public void saveUser(String name, String lastName, byte age) {
        try (Session session = sessionFactory.openSession()) {

            Transaction transaction = session.beginTransaction();

            try {
                User user = new User(name, lastName, age);
                session.persist(user);
                transaction.commit();
            } catch (RuntimeException e) {
                if (transaction.isActive()) {
                    transaction.rollback();
                }
                throw e;
            }
        }
    }

    @Override
    public void removeUserById(long id) {
        try (Session session = sessionFactory.openSession()) {
            Transaction transaction = session.beginTransaction();

            try {
                User user = session.get(User.class, id);

                if (user != null) {
                    session.remove(user);
                }

                transaction.commit();

            } catch (RuntimeException e) {
                if (transaction.isActive()) {
                    transaction.rollback();
                }
                throw e;
            }
        }
    }

    @Override
    public List<User> getAllUsers() {
        try (Session session = sessionFactory.openSession()) {

            List<User> userList;
            userList = session.createQuery("FROM User", User.class).getResultList();

            return userList;
        }
    }

    @Override
    public void cleanUsersTable() {
        try (Session session = sessionFactory.openSession()) {
            Transaction transaction = session.beginTransaction();

            try {

                session.createQuery("DELETE FROM User").executeUpdate();

                transaction.commit();

            } catch (RuntimeException e) {
                if (transaction.isActive()) {
                    transaction.rollback();
                }
                throw e;
            }
        }


    }
}
