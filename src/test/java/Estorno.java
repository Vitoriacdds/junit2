import static org.junit.jupiter.api.Assertions.*;

import java.util.stream.Stream;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import com.example.DigitalWallet;

@DisplayName("Estornos (refund) na carteira")
class Estorno {

    private static final double TOL = 1e-9;

    private DigitalWallet carteiraHabilitada(double saldo) {
        DigitalWallet dw = new DigitalWallet("Estornos", saldo);
        dw.verify();
        dw.unlock();
        assertTrue(dw.isVerified(), "Carteira precisa estar verificada");
        assertFalse(dw.isLocked(), "Carteira não pode estar bloqueada");
        return dw;
    }

    static Stream<Arguments> cenariosDeEstorno() {
        return Stream.of(
            Arguments.of(100.0, 10.0, 110.0),
            Arguments.of(0.0,    5.0,   5.0),
            Arguments.of(50.0,   0.01, 50.01)
        );
    }

    @ParameterizedTest(name = "inicial={0}, estorno={1} -> saldo final={2}")
    @MethodSource("cenariosDeEstorno")
    void aplicaEstornoQuandoElegivel(double inicial, double valor, double saldoEsperado) {
        DigitalWallet dw = carteiraHabilitada(inicial);
        dw.refund(valor);
        assertEquals(saldoEsperado, dw.getBalance(), TOL);
    }

    @ParameterizedTest(name = "estorno inválido: {0}")
    @MethodSource("valoresInvalidos")
    void recusaEstornoInvalido(double valorInvalido) {
        DigitalWallet dw = carteiraHabilitada(10.0);
        assertThrows(IllegalArgumentException.class, () -> dw.refund(valorInvalido));
    }

    static Stream<Double> valoresInvalidos() {
        return Stream.of(0.0, -0.01, -5.0);
    }

    @Test
    void falhaSeNaoVerificada() {
        DigitalWallet dw = new DigitalWallet("NaoVerificada", 10.0);
        assertFalse(dw.isVerified());
        assertThrows(IllegalStateException.class, () -> dw.refund(5.0));
    }

    @Test
    void falhaSeBloqueada() {
        DigitalWallet dw = new DigitalWallet("Bloqueada", 10.0);
        dw.verify();
        dw.lock();
        assertTrue(dw.isVerified());
        assertTrue(dw.isLocked());
        assertThrows(IllegalStateException.class, () -> dw.refund(5.0));
    }
}
