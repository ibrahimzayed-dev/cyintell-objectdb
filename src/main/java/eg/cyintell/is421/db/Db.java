package eg.cyintell.is421.db;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;
import javax.persistence.EntityManager;
import javax.persistence.EntityManagerFactory;
import javax.persistence.EntityTransaction;
import javax.persistence.Persistence;

/**
 * Small helper around the ObjectDB EntityManagerFactory.
 *
 * Every unit of work gets its own short lived EntityManager. Writes run inside
 * an explicit transaction (begin / commit / rollback) as the brief requires.
 */
public final class Db {

    public static final String PU = "cyintell-pu";

    private static EntityManagerFactory emf;

    private Db() {
    }

    public static synchronized EntityManagerFactory emf() {
        if (emf == null) {
            Map<String, String> props = new HashMap<String, String>();
            props.put("javax.persistence.jdbc.url",
                    System.getProperty("cyintell.db.url", "db/cyintell.odb"));
            props.put("javax.persistence.jdbc.user", "admin");
            props.put("javax.persistence.jdbc.password", "admin");
            emf = Persistence.createEntityManagerFactory(PU, props);
        }
        return emf;
    }

    public static EntityManager open() {
        return emf().createEntityManager();
    }

    /** Run a write inside a transaction. */
    public static <T> T write(Function<EntityManager, T> work) {
        EntityManager em = open();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            T result = work.apply(em);
            tx.commit();
            return result;
        } catch (RuntimeException e) {
            if (tx.isActive()) {
                tx.rollback();
            }
            throw e;
        } finally {
            em.close();
        }
    }

    /** Run a read-only unit of work. */
    public static <T> T read(Function<EntityManager, T> work) {
        EntityManager em = open();
        try {
            return work.apply(em);
        } finally {
            em.close();
        }
    }

    public static synchronized void shutdown() {
        if (emf != null) {
            emf.close();
            emf = null;
        }
    }
}
