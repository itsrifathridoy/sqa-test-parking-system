import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class VehicleTest {

    // ── Constructors ─────────────────────────────────────────────────────────

    @Test
    void testConstructorWithWalletObjectSetsAllFields() {
        Wallet wallet = new Wallet(100.0);
        Vehicle v = new Vehicle(1, VehicleType.CAR, wallet);
        assertEquals(1, v.getVehicleId());
        assertEquals(VehicleType.CAR, v.getVehicleType());
        assertSame(wallet, v.getWallet());
        assertEquals(100.0, v.getBalance(), 0.001);
    }

    @Test
    void testConstructorWithInitialBalanceSetsAllFields() {
        Vehicle v = new Vehicle(2, VehicleType.MOTORCYCLE, 200.0);
        assertEquals(2, v.getVehicleId());
        assertEquals(VehicleType.MOTORCYCLE, v.getVehicleType());
        assertEquals(200.0, v.getBalance(), 0.001);
    }

    @Test
    void testConstructorWithZeroBalance() {
        assertEquals(0.0, new Vehicle(1, VehicleType.CAR, 0.0).getBalance(), 0.001);
    }

    // ── Getters ───────────────────────────────────────────────────────────────

    @Test
    void testGetVehicleId() {
        assertEquals(42, new Vehicle(42, VehicleType.BICYCLE, 0.0).getVehicleId());
    }

    @Test
    void testGetVehicleTypeCar() {
        assertEquals(VehicleType.CAR, new Vehicle(1, VehicleType.CAR, 0.0).getVehicleType());
    }

    @Test
    void testGetVehicleTypeTruck() {
        assertEquals(VehicleType.TRUCK, new Vehicle(1, VehicleType.TRUCK, 0.0).getVehicleType());
    }

    @Test
    void testGetWalletIsNotNull() {
        assertNotNull(new Vehicle(1, VehicleType.CAR, 100.0).getWallet());
    }

    @Test
    void testGetBalanceMatchesUnderlyingWallet() {
        assertEquals(500.0, new Vehicle(3, VehicleType.BUS, 500.0).getBalance(), 0.001);
    }

    // ── Live wallet changes reflected in getBalance ───────────────────────────

    @Test
    void testGetBalanceReflectsAddFunds() {
        Vehicle v = new Vehicle(1, VehicleType.CAR, 100.0);
        v.getWallet().addFunds(50.0);
        assertEquals(150.0, v.getBalance(), 0.001);
    }

    @Test
    void testGetBalanceReflectsDeductFunds() {
        Vehicle v = new Vehicle(1, VehicleType.CAR, 100.0);
        v.getWallet().deductFunds(30.0);
        assertEquals(70.0, v.getBalance(), 0.001);
    }

    // ── All vehicle types can be assigned ────────────────────────────────────

    @Test
    void testAllVehicleTypesCanBeAssigned() {
        for (VehicleType type : VehicleType.values()) {
            assertEquals(type, new Vehicle(1, type, 100.0).getVehicleType());
        }
    }

    // ── toString ─────────────────────────────────────────────────────────────

    @Test
    void testToStringContainsVehicleId() {
        assertTrue(new Vehicle(7, VehicleType.CAR, 100.0).toString().contains("7"));
    }
}
