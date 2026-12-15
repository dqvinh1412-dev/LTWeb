package murach.data;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;
import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;

import java.util.Map;

@WebListener
public final class DBUtil implements ServletContextListener {
    private static EntityManagerFactory factory;

    static synchronized EntityManager createEntityManager() {
        if (factory == null) {
            factory = Persistence.createEntityManagerFactory("emailListPU", Map.of(
                    "jakarta.persistence.jdbc.url", setting("DB_URL", "jdbc:postgresql://localhost:5432/ch13email"),
                    "jakarta.persistence.jdbc.user", setting("DB_USER", "postgres"),
                    "jakarta.persistence.jdbc.password", setting("DB_PASSWORD", "")
            ));
        }
        return factory.createEntityManager();
    }

    private static String setting(String name, String fallback) {
        String value = System.getenv(name);
        return value == null ? fallback : value;
    }

    @Override
    public void contextDestroyed(ServletContextEvent event) {
        synchronized (DBUtil.class) {
            if (factory != null) {
                factory.close();
                factory = null;
            }
        }
    }
}
