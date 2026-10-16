
package com.fooddelivery.repository;

import com.fooddelivery.domain.Manager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ManagerRepositoryTest {

    private ManagerRepository repository;
    private Manager manager;

    @BeforeEach
    void setUp() {
        repository = new ManagerRepository();
        manager = new Manager(
                1L, "Manager", "manager@example.com", "password"
        );
    }

    @Test
    void addManagerAndFindItByEmail() {
        repository.add(manager);

        assertSame(manager,
                repository.findByEmail("manager@example.com"));
    }

    @Test
    void addRejectsNullManager() {
        assertThrows(
                IllegalArgumentException.class,
                () -> repository.add(null)
        );
    }

    @Test
    void findByEmailIgnoresEmailCase() {
        repository.add(manager);

        assertSame(manager,
                repository.findByEmail("MANAGER@EXAMPLE.COM"));
    }

    @Test
    void findByEmailTrimsWhitespace() {
        repository.add(manager);

        assertSame(manager,
                repository.findByEmail("  manager@example.com  "));
    }

    @Test
    void findByEmailReturnsNullForUnknownEmail() {
        repository.add(manager);

        assertNull(repository.findByEmail("unknown@example.com"));
    }

    @Test
    void findByEmailReturnsNullForNullEmail() {
        repository.add(manager);

        assertNull(repository.findByEmail(null));
    }

    @Test
    void findByEmailReturnsNullWhenRepositoryIsEmpty() {
        assertNull(repository.findByEmail("manager@example.com"));
    }
}
