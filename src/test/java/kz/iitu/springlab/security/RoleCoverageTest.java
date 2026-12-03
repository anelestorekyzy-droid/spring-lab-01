package kz.iitu.springlab.security;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class RoleCoverageTest {

    @Test
    void shouldCreateRole() {
        Role role = new Role();

        assertNotNull(role);
        assertNull(role.getId());
        assertNull(role.getName());
    }

    @Test
    void shouldSetAndGetRoleName() {
        Role role = new Role();

        role.setName("ROLE_ADMIN");

        assertEquals("ROLE_ADMIN", role.getName());
    }

    @Test
    void shouldChangeRoleName() {
        Role role = new Role();

        role.setName("ROLE_ADMIN");
        role.setName("ROLE_USER");

        assertEquals("ROLE_USER", role.getName());
    }
}
