package murach.data;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import murach.business.User;

import java.util.List;
import java.util.function.Function;

public final class UserDB {
    private UserDB() {
    }

    public static void insert(User user) {
        inTransaction(em -> {
            em.persist(user);
            return null;
        });
    }

    public static boolean update(long id, User changes) {
        return inTransaction(em -> {
            User user = em.find(User.class, id);
            if (user == null) {
                return false;
            }
            user.setFirstName(changes.getFirstName());
            user.setLastName(changes.getLastName());
            user.setEmail(changes.getEmail());
            return true;
        });
    }

    public static boolean delete(long id) {
        return inTransaction(em -> {
            User user = em.find(User.class, id);
            if (user == null) {
                return false;
            }
            em.remove(user);
            return true;
        });
    }

    public static User selectUser(String email) {
        try (EntityManager em = DBUtil.createEntityManager()) {
            return em.createQuery("SELECT u FROM User u WHERE u.email = :email", User.class)
                    .setParameter("email", email)
                    .getSingleResultOrNull();
        }
    }

    public static List<User> selectUsers() {
        try (EntityManager em = DBUtil.createEntityManager()) {
            return em.createQuery("SELECT u FROM User u ORDER BY u.userId", User.class)
                    .getResultList();
        }
    }

    private static <T> T inTransaction(Function<EntityManager, T> work) {
        try (EntityManager em = DBUtil.createEntityManager()) {
            EntityTransaction transaction = em.getTransaction();
            try {
                transaction.begin();
                T result = work.apply(em);
                transaction.commit();
                return result;
            } catch (RuntimeException failure) {
                if (transaction.isActive()) {
                    try {
                        transaction.rollback();
                    } catch (RuntimeException rollbackFailure) {
                        failure.addSuppressed(rollbackFailure);
                    }
                }
                throw failure;
            }
        }
    }
}
