import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

public class ParkingSystemTest {

    private ParkingSystem system;
    private LocalDateTime start;
    private LocalDateTime end;

    @BeforeEach
    void setUp() {
        system = ParkingSystem.getInstance();
        system.setVehicles(new ArrayList<>());
        system.setParkingSlots(new ArrayList<>());
        system.setBookings(new ArrayList<>());
        system.setSYSTEM_WALLET(new Wallet());
        start = LocalDateTime.of(2026, 1, 1, 10, 0);
        end   = start.plusHours(2);
    }

    // ── Singleton ─────────────────────────────────────────────────────────────

    @Test
    void testGetInstanceReturnsSameObject() {
        assertSame(ParkingSystem.getInstance(), ParkingSystem.getInstance());
    }

    // ── addVehicle / addParkingSlot ───────────────────────────────────────────

    @Test
    void testAddVehicleRegistersVehicle() {
        Vehicle v = new Vehicle(1, VehicleType.CAR, 1000.0);
        system.addVehicle(v);
        assertTrue(system.getVehicles().contains(v));
    }

    @Test
    void testAddParkingSlotRegistersSlot() {
        ParkingSlot s = new ParkingSlot("S1", ParkingSlotType.REGULAR);
        system.addParkingSlot(s);
        assertTrue(system.getParkingSlots().contains(s));
    }

    @Test
    void testAddMultipleVehiclesAllAppearInList() {
        Vehicle v1 = new Vehicle(1, VehicleType.CAR,      1000.0);
        Vehicle v2 = new Vehicle(2, VehicleType.MOTORCYCLE, 500.0);
        system.addVehicle(v1);
        system.addVehicle(v2);
        assertTrue(system.getVehicles().contains(v1));
        assertTrue(system.getVehicles().contains(v2));
    }

    // ── book: time validation ─────────────────────────────────────────────────

    @Test
    void testBookEndBeforeStartThrowsIllegalBookingTimeException() {
        Vehicle v    = new Vehicle(1, VehicleType.CAR, 1000.0);
        ParkingSlot s = new ParkingSlot("S1", ParkingSlotType.REGULAR);
        assertThrows(IllegalBookingTimeException.class,
                () -> system.book(v, s, end, start));
    }

    @Test
    void testBookEqualStartAndEndThrowsIllegalBookingTimeException() {
        Vehicle v    = new Vehicle(1, VehicleType.CAR, 1000.0);
        ParkingSlot s = new ParkingSlot("S1", ParkingSlotType.REGULAR);
        assertThrows(IllegalBookingTimeException.class,
                () -> system.book(v, s, start, start));
    }

    // ── book: slot compatibility ──────────────────────────────────────────────

    @Test
    void testBookIncompatibleSlotThrowsIllegalArgumentException() {
        // CAR cannot park in a COMPACT slot
        Vehicle v    = new Vehicle(1, VehicleType.CAR, 1000.0);
        ParkingSlot s = new ParkingSlot("S1", ParkingSlotType.COMPACT);
        assertThrows(IllegalArgumentException.class,
                () -> system.book(v, s, start, end));
    }

    @Test
    void testBookInactiveSlotThrowsIllegalArgumentException() {
        Vehicle v    = new Vehicle(1, VehicleType.CAR, 1000.0);
        ParkingSlot s = new ParkingSlot("S1", ParkingSlotType.REGULAR);
        s.deactivate();
        assertThrows(IllegalArgumentException.class,
                () -> system.book(v, s, start, end));
    }

    @Test
    void testBookAlreadyOccupiedSlotThrowsIllegalArgumentException() {
        Vehicle v1   = new Vehicle(1, VehicleType.CAR, 1000.0);
        Vehicle v2   = new Vehicle(2, VehicleType.CAR, 1000.0);
        ParkingSlot s = new ParkingSlot("S1", ParkingSlotType.REGULAR);
        system.book(v1, s, start, end);
        assertThrows(IllegalArgumentException.class,
                () -> system.book(v2, s, start, end));
    }

    // ── book: insufficient funds ──────────────────────────────────────────────

    @Test
    void testBookInsufficientFundsThrowsInsufficientFundsException() {
        // 2 h × CAR × REGULAR = 20.0, only 1.0 available
        Vehicle v    = new Vehicle(1, VehicleType.CAR, 1.0);
        ParkingSlot s = new ParkingSlot("S1", ParkingSlotType.REGULAR);
        assertThrows(InsufficientFundsException.class,
                () -> system.book(v, s, start, end));
    }

    @Test
    void testBookInsufficientFundsDoesNotOrphanBookingInSystemList() {
        // BUG-02: booking is inserted into system.bookings BEFORE the transfer.
        // When the transfer fails the list must remain empty — no ghost booking.
        Vehicle v    = new Vehicle(1, VehicleType.CAR, 1.0);
        ParkingSlot s = new ParkingSlot("S1", ParkingSlotType.REGULAR);
        try { system.book(v, s, start, end); } catch (InsufficientFundsException ignored) {}
        assertEquals(0, system.getBookings().size());
    }

    @Test
    void testBookInsufficientFundsDoesNotDeductVehicleWallet() {
        // After a failed booking the vehicle's wallet must be unchanged.
        Vehicle v    = new Vehicle(1, VehicleType.CAR, 1.0);
        ParkingSlot s = new ParkingSlot("S1", ParkingSlotType.REGULAR);
        try { system.book(v, s, start, end); } catch (InsufficientFundsException ignored) {}
        assertEquals(1.0, v.getBalance(), 0.001);
    }

    // ── BUG-03: sub-hour duration charged proportionally ─────────────────────

    @Test
    void testBookSubHourDurationChargesProportionally() {
        // BUG-03: Duration.toHours() truncates sub-hour values to 0 → amount = 0
        // → transferFunds(0) throws InvalidAmountException.
        // Correct: use fractional hours so 30 min is billed as 0.5 h.
        // 0.5 × 10.0 × 1.0 (CAR) × 1.0 (REGULAR) = 5.0
        Vehicle v    = new Vehicle(1, VehicleType.CAR, 1000.0);
        ParkingSlot s = new ParkingSlot("S1", ParkingSlotType.REGULAR);
        Booking b = system.book(v, s, start, start.plusMinutes(30));
        assertEquals(5.0, b.getAmount(), 0.001);
    }

    @Test
    void testBookSubHourDurationDeductsCorrectAmountFromVehicle() {
        // BUG-03: with the bug no money is deducted (exception is thrown instead).
        Vehicle v    = new Vehicle(1, VehicleType.CAR, 1000.0);
        ParkingSlot s = new ParkingSlot("S1", ParkingSlotType.REGULAR);
        system.book(v, s, start, start.plusMinutes(30)); // 5.0 charge
        assertEquals(995.0, v.getBalance(), 0.001);
    }

    @Test
    void testBookSubHourDurationCreditSystemWallet() {
        // BUG-03: with the bug the system wallet receives nothing.
        Vehicle v    = new Vehicle(1, VehicleType.CAR, 1000.0);
        ParkingSlot s = new ParkingSlot("S1", ParkingSlotType.REGULAR);
        system.book(v, s, start, start.plusMinutes(30));
        assertEquals(5.0, system.getBalance(), 0.001);
    }

    // ── book: happy path ──────────────────────────────────────────────────────

    @Test
    void testBookReturnsBookingWithActiveStatus() {
        Vehicle v    = new Vehicle(1, VehicleType.CAR, 1000.0);
        ParkingSlot s = new ParkingSlot("S1", ParkingSlotType.REGULAR);
        assertEquals(BookingStatus.ACTIVE, system.book(v, s, start, end).getBookingStatus());
    }

    @Test
    void testBookSetsCorrectVehicleOnBooking() {
        Vehicle v    = new Vehicle(1, VehicleType.CAR, 1000.0);
        ParkingSlot s = new ParkingSlot("S1", ParkingSlotType.REGULAR);
        assertSame(v, system.book(v, s, start, end).getVehicle());
    }

    @Test
    void testBookSetsCorrectSlotOnBooking() {
        Vehicle v    = new Vehicle(1, VehicleType.CAR, 1000.0);
        ParkingSlot s = new ParkingSlot("S1", ParkingSlotType.REGULAR);
        assertSame(s, system.book(v, s, start, end).getParkingSlot());
    }

    @Test
    void testBookAddsBookingToSystemList() {
        Vehicle v    = new Vehicle(1, VehicleType.CAR, 1000.0);
        ParkingSlot s = new ParkingSlot("S1", ParkingSlotType.REGULAR);
        Booking b = system.book(v, s, start, end);
        assertTrue(system.getBookings().contains(b));
    }

    @Test
    void testBookAddsBookingToSlotList() {
        Vehicle v    = new Vehicle(1, VehicleType.CAR, 1000.0);
        ParkingSlot s = new ParkingSlot("S1", ParkingSlotType.REGULAR);
        Booking b = system.book(v, s, start, end);
        assertTrue(s.getBookings().contains(b));
    }

    @Test
    void testBookTransfersFundsFromVehicleToSystemWallet() {
        Vehicle v    = new Vehicle(1, VehicleType.CAR, 1000.0);
        ParkingSlot s = new ParkingSlot("S1", ParkingSlotType.REGULAR);
        system.book(v, s, start, end); // 20.0
        assertEquals(980.0, v.getBalance(),      0.001);
        assertEquals(20.0,  system.getBalance(), 0.001);
    }

    // ── Pricing matrix ────────────────────────────────────────────────────────
    // Formula: hours × 10.0 × vehicleRate × slotMultiplier

    @Test
    void testPricingCarRegular2Hours() {
        // 2 × 10 × 1.0 (CAR) × 1.0 (REGULAR) = 20.0
        assertEquals(20.0, book(VehicleType.CAR, ParkingSlotType.REGULAR, 2).getAmount(), 0.001);
    }

    @Test
    void testPricingBicycleCompact2Hours() {
        // 2 × 10 × 0.2 (BICYCLE) × 0.8 (COMPACT) = 3.2
        assertEquals(3.2, book(VehicleType.BICYCLE, ParkingSlotType.COMPACT, 2).getAmount(), 0.001);
    }

    @Test
    void testPricingMotorcycleCompact2Hours() {
        // 2 × 10 × 0.5 (MOTORCYCLE) × 0.8 (COMPACT) = 8.0
        assertEquals(8.0, book(VehicleType.MOTORCYCLE, ParkingSlotType.COMPACT, 2).getAmount(), 0.001);
    }

    @Test
    void testPricingMicrocarRegular2Hours() {
        // 2 × 10 × 1.5 (MICROCAR) × 1.0 (REGULAR) = 30.0
        assertEquals(30.0, book(VehicleType.MICROCAR, ParkingSlotType.REGULAR, 2).getAmount(), 0.001);
    }

    @Test
    void testPricingBusLarge3Hours() {
        // 3 × 10 × 2.0 (BUS) × 1.5 (LARGE) = 90.0
        assertEquals(90.0, book(VehicleType.BUS, ParkingSlotType.LARGE, 3).getAmount(), 0.001);
    }

    @Test
    void testPricingCarLarge2Hours() {
        // 2 × 10 × 1.0 (CAR) × 1.5 (LARGE) = 30.0
        assertEquals(30.0, book(VehicleType.CAR, ParkingSlotType.LARGE, 2).getAmount(), 0.001);
    }

    @Test
    void testPricingBicycleHandicapped2Hours() {
        // 2 × 10 × 0.2 (BICYCLE) × 1.2 (HANDICAPPED) = 4.8
        assertEquals(4.8, book(VehicleType.BICYCLE, ParkingSlotType.HANDICAPPED, 2).getAmount(), 0.001);
    }

    @Test
    void testPricingMotorcycleLarge2Hours() {
        // 2 × 10 × 0.5 (MOTORCYCLE) × 1.5 (LARGE) = 15.0
        assertEquals(15.0, book(VehicleType.MOTORCYCLE, ParkingSlotType.LARGE, 2).getAmount(), 0.001);
    }

    @Test
    void testPricingFor90MinutesTruncatesToOneHour() {
        // 90 min → toHours() = 1 → 1 × 10 × 1.0 × 1.0 = 10.0
        // Documents the truncation behaviour for durations ≥ 1 h.
        Vehicle v    = new Vehicle(1, VehicleType.CAR, 1000.0);
        ParkingSlot s = new ParkingSlot("S1", ParkingSlotType.REGULAR);
        assertEquals(10.0, system.book(v, s, start, start.plusMinutes(90)).getAmount(), 0.001);
    }

    // ── completeBooking ───────────────────────────────────────────────────────

    @Test
    void testCompleteBookingSetsStatusToCompleted() {
        Vehicle v    = new Vehicle(1, VehicleType.CAR, 1000.0);
        ParkingSlot s = new ParkingSlot("S1", ParkingSlotType.REGULAR);
        Booking b = system.book(v, s, start, end);
        system.completeBooking(b);
        assertEquals(BookingStatus.COMPLETED, b.getBookingStatus());
    }

    @Test
    void testCompleteBookingTransfers80PercentToSlotWallet() {
        // 80 % of 20.0 = 16.0
        Vehicle v    = new Vehicle(1, VehicleType.CAR, 1000.0);
        ParkingSlot s = new ParkingSlot("S1", ParkingSlotType.REGULAR);
        Booking b = system.book(v, s, start, end);
        system.completeBooking(b);
        assertEquals(16.0, s.getBalance(), 0.001);
    }

    @Test
    void testCompleteBookingSystemRetains20Percent() {
        // 20 % of 20.0 = 4.0
        Vehicle v    = new Vehicle(1, VehicleType.CAR, 1000.0);
        ParkingSlot s = new ParkingSlot("S1", ParkingSlotType.REGULAR);
        Booking b = system.book(v, s, start, end);
        system.completeBooking(b);
        assertEquals(4.0, system.getBalance(), 0.001);
    }

    // ── cancelBooking ─────────────────────────────────────────────────────────

    @Test
    void testCancelBookingSetsStatusToCancelled() {
        Vehicle v    = new Vehicle(1, VehicleType.CAR, 1000.0);
        ParkingSlot s = new ParkingSlot("S1", ParkingSlotType.REGULAR);
        Booking b = system.book(v, s, start, end);
        system.cancelBooking(b);
        assertEquals(BookingStatus.CANCELLED, b.getBookingStatus());
    }

    @Test
    void testCancelBookingRefunds90PercentToVehicle() {
        // Vehicle paid 20.0, receives 18.0 back → 980 + 18 = 998
        Vehicle v    = new Vehicle(1, VehicleType.CAR, 1000.0);
        ParkingSlot s = new ParkingSlot("S1", ParkingSlotType.REGULAR);
        Booking b = system.book(v, s, start, end);
        system.cancelBooking(b);
        assertEquals(998.0, v.getBalance(), 0.001);
    }

    @Test
    void testCancelBookingSystemKeeps10Percent() {
        // 10 % of 20.0 = 2.0
        Vehicle v    = new Vehicle(1, VehicleType.CAR, 1000.0);
        ParkingSlot s = new ParkingSlot("S1", ParkingSlotType.REGULAR);
        Booking b = system.book(v, s, start, end);
        system.cancelBooking(b);
        assertEquals(2.0, system.getBalance(), 0.001);
    }

    // ── BUG-05: status guard on completeBooking / cancelBooking ──────────────
    // All four tests seed the system wallet with extra funds so the second call
    // can execute fully when no guard exists — exposing the bug as "no exception
    // thrown" rather than "wrong exception thrown".

    @Test
    void testCompleteBookingTwiceThrowsIllegalStateException() {
        // BUG-05: second call transfers another 80 % from the system wallet instead of rejecting.
        system.getSYSTEM_WALLET().addFunds(200.0);
        Vehicle v    = new Vehicle(1, VehicleType.CAR, 1000.0);
        ParkingSlot s = new ParkingSlot("S1", ParkingSlotType.REGULAR);
        Booking b = system.book(v, s, start, end);
        system.completeBooking(b);
        assertThrows(IllegalStateException.class, () -> system.completeBooking(b));
    }

    @Test
    void testCancelBookingTwiceThrowsIllegalStateException() {
        // BUG-05: second call refunds another 90 % to the vehicle, overpaying the customer.
        system.getSYSTEM_WALLET().addFunds(200.0);
        Vehicle v    = new Vehicle(1, VehicleType.CAR, 1000.0);
        ParkingSlot s = new ParkingSlot("S1", ParkingSlotType.REGULAR);
        Booking b = system.book(v, s, start, end);
        system.cancelBooking(b);
        assertThrows(IllegalStateException.class, () -> system.cancelBooking(b));
    }

    @Test
    void testCancelAlreadyCompletedBookingThrowsIllegalStateException() {
        // BUG-05: no guard allows cancelling an already-completed booking,
        // silently refunding the customer from money paid to the slot owner.
        system.getSYSTEM_WALLET().addFunds(200.0);
        Vehicle v    = new Vehicle(1, VehicleType.CAR, 1000.0);
        ParkingSlot s = new ParkingSlot("S1", ParkingSlotType.REGULAR);
        Booking b = system.book(v, s, start, end);
        system.completeBooking(b);
        assertThrows(IllegalStateException.class, () -> system.cancelBooking(b));
    }

    @Test
    void testCompleteAlreadyCancelledBookingThrowsIllegalStateException() {
        // BUG-05: no guard allows completing a cancelled booking,
        // silently paying the slot owner for a booking whose funds were already refunded.
        system.getSYSTEM_WALLET().addFunds(200.0);
        Vehicle v    = new Vehicle(1, VehicleType.CAR, 1000.0);
        ParkingSlot s = new ParkingSlot("S1", ParkingSlotType.REGULAR);
        Booking b = system.book(v, s, start, end);
        system.cancelBooking(b);
        assertThrows(IllegalStateException.class, () -> system.completeBooking(b));
    }

    // ── getAvailableParkingSlots ──────────────────────────────────────────────

    @Test
    void testGetAvailableSlotsReturnsCompatibleSlot() {
        Vehicle v    = new Vehicle(1, VehicleType.CAR, 1000.0);
        ParkingSlot s = new ParkingSlot("S1", ParkingSlotType.REGULAR);
        system.addVehicle(v);
        system.addParkingSlot(s);
        assertTrue(system.getAvailableParkingSlots(v, start, end).contains(s));
    }

    @Test
    void testGetAvailableSlotsExcludesIncompatibleSlot() {
        Vehicle v       = new Vehicle(1, VehicleType.CAR, 1000.0); // CAR cannot use COMPACT
        ParkingSlot compact = new ParkingSlot("S1", ParkingSlotType.COMPACT);
        system.addVehicle(v);
        system.addParkingSlot(compact);
        assertFalse(system.getAvailableParkingSlots(v, start, end).contains(compact));
    }

    @Test
    void testGetAvailableSlotsExcludesOccupiedSlot() {
        Vehicle v1   = new Vehicle(1, VehicleType.CAR, 1000.0);
        Vehicle v2   = new Vehicle(2, VehicleType.CAR, 1000.0);
        ParkingSlot s = new ParkingSlot("S1", ParkingSlotType.REGULAR);
        system.addVehicle(v1);
        system.addVehicle(v2);
        system.addParkingSlot(s);
        system.book(v1, s, start, end);
        assertFalse(system.getAvailableParkingSlots(v2, start, end).contains(s));
    }

    @Test
    void testGetAvailableSlotsIncludesSlotAfterNonOverlappingBooking() {
        Vehicle v1   = new Vehicle(1, VehicleType.CAR, 1000.0);
        Vehicle v2   = new Vehicle(2, VehicleType.CAR, 1000.0);
        ParkingSlot s = new ParkingSlot("S1", ParkingSlotType.REGULAR);
        system.addVehicle(v1);
        system.addVehicle(v2);
        system.addParkingSlot(s);
        system.book(v1, s, start, end);
        // v2 requests a window that starts exactly when v1 ends — no overlap
        assertTrue(system.getAvailableParkingSlots(v2, end, end.plusHours(2)).contains(s));
    }

    @Test
    void testGetAvailableSlotsIncludesSlotAfterCancellation() {
        // BUG-01: after cancellation the slot must reappear in the available list.
        Vehicle v1   = new Vehicle(1, VehicleType.CAR, 1000.0);
        Vehicle v2   = new Vehicle(2, VehicleType.CAR, 1000.0);
        ParkingSlot s = new ParkingSlot("S1", ParkingSlotType.REGULAR);
        system.addVehicle(v1);
        system.addVehicle(v2);
        system.addParkingSlot(s);
        Booking b = system.book(v1, s, start, end);
        system.cancelBooking(b);
        assertTrue(system.getAvailableParkingSlots(v2, start, end).contains(s));
    }

    @Test
    void testGetAvailableSlotsReturnsOnlyCompatibleFromMixedList() {
        Vehicle v        = new Vehicle(1, VehicleType.CAR, 1000.0);
        ParkingSlot regular = new ParkingSlot("S1", ParkingSlotType.REGULAR); // compatible
        ParkingSlot compact = new ParkingSlot("S2", ParkingSlotType.COMPACT); // incompatible
        system.addVehicle(v);
        system.addParkingSlot(regular);
        system.addParkingSlot(compact);
        List<ParkingSlot> available = system.getAvailableParkingSlots(v, start, end);
        assertTrue(available.contains(regular));
        assertFalse(available.contains(compact));
    }

    @Test
    void testGetAvailableSlotsReturnsEmptyListWhenNoneRegistered() {
        Vehicle v = new Vehicle(1, VehicleType.CAR, 1000.0);
        assertTrue(system.getAvailableParkingSlots(v, start, end).isEmpty());
    }

    // ── helpers ───────────────────────────────────────────────────────────────

    /** Books `hours` hours starting from `start` and returns the Booking. */
    private Booking book(VehicleType vType, ParkingSlotType sType, int hours) {
        Vehicle v    = new Vehicle(1, vType, 10_000.0);
        ParkingSlot s = new ParkingSlot("S1", sType);
        return system.book(v, s, start, start.plusHours(hours));
    }
}
