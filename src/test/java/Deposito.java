import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import com.example.DigitalWallet;

@DisplayName("Depósitos na carteira digital")
class Deposito {

    private static final double EPS = 1e-8;

    @ParameterizedTest(name = "[{index}] deve aceitar depósito válido = {0}")
    @ValueSource(doubles = { 10.0, 0.01, 999.99 })
    void aceitaValoresValidos(double valor) {
        DigitalWallet carteira = new DigitalWallet("Titular-X", 0.0);
        double saldoAntes = carteira.getBalance();

        carteira.deposit(valor);

        assertEquals(saldoAntes + valor, carteira.getBalance(), EPS,
            "Saldo final precisa refletir o acréscimo do depósito");
    }

    @ParameterizedTest(name = "[{index}] deve rejeitar depósito inválido = {0}")
    @ValueSource(doubles = { 0.0, -0.01, -10.0 })
    void rejeitaValoresInvalidos(double invalido) {
        DigitalWallet carteira = new DigitalWallet("Titular-Y", 50.0);
        assertThrows(IllegalArgumentException.class, () -> carteira.deposit(invalido),
            "Depósito não positivo deve disparar IllegalArgumentException");
    }
}
