import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class WalletTest {

    // ── Constructor ──────────────────────────────────────────────────────────

    @Test
    void testDefaultConstructorStartsAtZero() {
        assertEquals(0.0, new Wallet().getBalance(), 0.001);
    }

    @Test
    void testParameterizedConstructorSetsBalance() {
        assertEquals(150.0, new Wallet(150.0).getBalance(), 0.001);
    }

    @Test
    void testParameterizedConstructorWithZeroBalance() {
        assertEquals(0.0, new Wallet(0.0).getBalance(), 0.001);
    }

    // ── addFunds ─────────────────────────────────────────────────────────────

    @Test
    void testAddFundsIncreasesBalance() {
        Wallet w = new Wallet(50.0);
        w.addFunds(30.0);
        assertEquals(80.0, w.getBalance(), 0.001);
    }

    @Test
    void testAddFundsMultipleTimesAccumulates() {
        Wallet w = new Wallet(0.0);
        w.addFunds(100.0);
        w.addFunds(50.0);
        assertEquals(150.0, w.getBalance(), 0.001);
    }

    @Test
    void testAddFundsZeroThrowsInvalidAmountException() {
        assertThrows(InvalidAmountException.class, () -> new Wallet(50.0).addFunds(0.0));
    }

    @Test
    void testAddFundsNegativeThrowsInvalidAmountException() {
        assertThrows(InvalidAmountException.class, () -> new Wallet(50.0).addFunds(-10.0));
    }

    @Test
    void testAddFundsInvalidAmountLeavesBalanceUnchanged() {
        Wallet w = new Wallet(50.0);
        try { w.addFunds(0.0); } catch (InvalidAmountException ignored) {}
        assertEquals(50.0, w.getBalance(), 0.001);
    }

    // ── deductFunds ──────────────────────────────────────────────────────────

    @Test
    void testDeductFundsReducesBalance() {
        Wallet w = new Wallet(100.0);
        w.deductFunds(40.0);
        assertEquals(60.0, w.getBalance(), 0.001);
    }

    @Test
    void testDeductFundsExactBalanceResultsInZero() {
        Wallet w = new Wallet(100.0);
        w.deductFunds(100.0);
        assertEquals(0.0, w.getBalance(), 0.001);
    }

    @Test
    void testDeductFundsInsufficientBalanceThrowsInsufficientFundsException() {
        assertThrows(InsufficientFundsException.class, () -> new Wallet(50.0).deductFunds(100.0));
    }

    @Test
    void testDeductFundsInsufficientLeavesBalanceUnchanged() {
        Wallet w = new Wallet(50.0);
        try { w.deductFunds(100.0); } catch (InsufficientFundsException ignored) {}
        assertEquals(50.0, w.getBalance(), 0.001);
    }

    @Test
    void testDeductFundsZeroThrowsInvalidAmountException() {
        assertThrows(InvalidAmountException.class, () -> new Wallet(50.0).deductFunds(0.0));
    }

    @Test
    void testDeductFundsNegativeThrowsInvalidAmountException() {
        assertThrows(InvalidAmountException.class, () -> new Wallet(50.0).deductFunds(-5.0));
    }

    @Test
    void testDeductFundsInvalidAmountLeavesBalanceUnchanged() {
        Wallet w = new Wallet(50.0);
        try { w.deductFunds(-5.0); } catch (InvalidAmountException ignored) {}
        assertEquals(50.0, w.getBalance(), 0.001);
    }

    // ── transferFunds ────────────────────────────────────────────────────────

    @Test
    void testTransferFundsDeductsFromSourceAndAddsToTarget() {
        Wallet from = new Wallet(100.0);
        Wallet to   = new Wallet(50.0);
        from.transferFunds(to, 40.0);
        assertEquals(60.0,  from.getBalance(), 0.001);
        assertEquals(90.0,  to.getBalance(),   0.001);
    }

    @Test
    void testTransferFundsExactBalance() {
        Wallet from = new Wallet(100.0);
        Wallet to   = new Wallet(0.0);
        from.transferFunds(to, 100.0);
        assertEquals(0.0,   from.getBalance(), 0.001);
        assertEquals(100.0, to.getBalance(),   0.001);
    }

    @Test
    void testTransferFundsInsufficientBalanceThrowsInsufficientFundsException() {
        assertThrows(InsufficientFundsException.class,
                () -> new Wallet(30.0).transferFunds(new Wallet(0.0), 50.0));
    }

    @Test
    void testTransferFundsInsufficientLeavesNeitherWalletChanged() {
        Wallet from = new Wallet(30.0);
        Wallet to   = new Wallet(10.0);
        try { from.transferFunds(to, 50.0); } catch (InsufficientFundsException ignored) {}
        assertEquals(30.0, from.getBalance(), 0.001);
        assertEquals(10.0, to.getBalance(),   0.001);
    }

    @Test
    void testTransferFundsZeroAmountThrowsInvalidAmountException() {
        assertThrows(InvalidAmountException.class,
                () -> new Wallet(100.0).transferFunds(new Wallet(0.0), 0.0));
    }

    @Test
    void testTransferFundsNegativeAmountThrowsInvalidAmountException() {
        assertThrows(InvalidAmountException.class,
                () -> new Wallet(100.0).transferFunds(new Wallet(0.0), -10.0));
    }
}
