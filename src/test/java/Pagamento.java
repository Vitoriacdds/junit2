import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import com.example.DigitalWallet;

@DisplayName("Pagamentos da carteira digital")
class Pagamento {

    private static final double DELTA = 1e-9;

    private DigitalWallet pronta(double seed) {
        DigitalWallet w = new DigitalWallet("Pagador", seed);
        w.verify();
        w.unlock();
        assertAll("pré-condição carteira",
            () -> assertTrue(w.isVerified(), "deveria estar verificada"),
            () -> assertFalse(w.isLocked(), "não deveria estar bloqueada")
        );
        return w;
    }

    @ParameterizedTest(name = "saldo {0}, paga {1}, sucesso? {2}")
    @CsvSource({
        "100.0, 30.0, true",
        "50.0,  80.0, false",
        "10.0,  10.0, true"
    })
    void processaPagamentoQuandoPossivel(double saldoInicial, double valor, boolean esperadoSucesso) {
        DigitalWallet w = pronta(saldoInicial);
        double antes = w.getBalance();

        boolean resultado = w.pay(valor);
        assertEquals(esperadoSucesso, resultado, "status do pagamento divergente");

        double saldoEsperado = esperadoSucesso ? (antes - valor) : antes;
        assertEquals(saldoEsperado, w.getBalance(), DELTA, "saldo após tentativa de pagamento");
    }

    @ParameterizedTest(name = "valor inválido para pagar: {0}")
    @CsvSource({ "0.0", "-0.01", "-5.0" })
    void recusaValoresInvalidos(double invalido) {
        DigitalWallet w = pronta(100.0);
        assertThrows(IllegalArgumentException.class, () -> w.pay(invalido));
    }

    @Test
    void exigeCarteiraVerificada() {
        DigitalWallet w = new DigitalWallet("SemVerificacao", 100.0);
        assertFalse(w.isVerified());
        assertThrows(IllegalStateException.class, () -> w.pay(10.0));
    }

    @Test
    void bloqueioImpedePagamento() {
        DigitalWallet w = new DigitalWallet("Bloqueavel", 100.0);
        w.verify();
        w.lock();
        assertTrue(w.isVerified());
        assertTrue(w.isLocked());
        assertThrows(IllegalStateException.class, () -> w.pay(10.0));
    }
}
