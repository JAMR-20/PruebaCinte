package org.prueba;

import io.quarkus.test.junit.QuarkusTest;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

@QuarkusTest
class MyEntityRepositoryTest {

    @Test
    @Transactional
    void persistAndFind() {
        MyEntity e = new MyEntity();
        e.field = "field-1";
        e.persist();

        MyEntity found = MyEntity.find("field", "field-1").firstResult();
        assertNotNull(found);
        assertNotNull(found.id);
        assertEquals("field-1", found.field);
    }
}


