package rizkigunawan.springdata.jpa;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;

@SpringBootTest
public class EntityManagerTest {

    // Spring boot akan otomatis mengisi bean ini, karena memang ada mekanisme khusus
    // agar EntityManagerFactory tidak dibuat secara manual.
    // Bahkan EntityManagerFactory dan EntityManager hampir tidak pernah digunakan
    // ketika kita develop project spring boot.
    @Autowired
    private EntityManagerFactory entityManagerFactory;

    @Test
    void testEntityManagerFactory() {
        assertNotNull(entityManagerFactory);

        EntityManager entityManager = entityManagerFactory.createEntityManager();

        assertNotNull(entityManager);
    }

}
