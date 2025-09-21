import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import com.example.DigitalWallet;

@DisplayName("Criação e estado inicial da carteira")
class SaldoInicial {

    @Test
    void criaComSaldoEEstadoBasico() {
        DigitalWallet carteira = new DigitalWallet("Joana", 100.0);

        assertAll("estado inicial",
            () -> assertEquals(100.0, carteira.getBalance(), 1e-9, "saldo inicial"),
            () -> assertEquals("Joana", carteira.getOwner(), "titular"),
            () -> assertFalse(carteira.isVerified(), "não inicia verificada"),
            () -> assertFalse(carteira.isLocked(), "não inicia bloqueada")
        );
    }

    @Test
    void rejeitaSaldoNegativoNaCriacao() {
        assertThrows(IllegalArgumentException.class,
            () -> new DigitalWallet("Alfa", -0.01));
    }

    @Test
    void rejeitaOwnerInvalido() {
        assertThrows(IllegalArgumentException.class, () -> new DigitalWallet(null, 0.0));
        assertThrows(IllegalArgumentException.class, () -> new DigitalWallet("   ", 0.0));
    }
}
