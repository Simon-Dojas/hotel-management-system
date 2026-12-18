package clases;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ClaveTest {
    @Test
    void laMismaClaveTieneSalesDiferentes() {
        String hash = Clave.generar("ejemplo");
        assertNotEquals(hash, Clave.generar("ejemplo"));
        assertTrue(Clave.verificar("ejemplo", hash));
        assertFalse(Clave.verificar(hash, hash));
        assertFalse(Clave.verificar("otra", hash));
    }

    @Test
    void rechazaCredencialesAusentesOMalformadas() {
        assertFalse(Clave.verificar("ejemplo", null));
        assertFalse(Clave.verificar("ejemplo", "ejemplo"));
        assertFalse(Clave.verificar("ejemplo", "pbkdf2-sha256$600000$!$!"));
        assertThrows(IllegalArgumentException.class, () -> Clave.generar("  "));
    }
}
