import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.time.LocalDateTime;
import static org.junit.jupiter.api.Assertions.*;

public class ParkingSlotTest {

    private LocalDateTime start;
    private LocalDateTime end;

    @BeforeEach
    void setUp() {
        start = LocalDateTime.of(2026, 1, 1, 10, 0);
        end   = start.plusHours(2);
    }

    // ── Constructor ───────────────────────────────────────────────────────────

    @Test
    void testConstructorSetsSlotId() {
        assertEquals("S1", new ParkingSlot("S1", ParkingSlotType.REGULAR).getSlotId());
    }

    @Test
    void testConstructorSetsSlotType() {
        assertEquals(ParkingSlotType.COMPACT,
                new ParkingSlot("S1", ParkingSlotType.COMPACT).getSlotType());
    }

    @Test
    void testConstructorSlotIsActiveByDefault() {
        assertTrue(new ParkingSlot("S1", ParkingSlotType.REGULAR).isActive());
    }

    @Test
    void testConstructorBalanceIsZero() {
        assertEquals(0.0, new ParkingSlot("S1", ParkingSlotType.REGULAR).getBalance(), 0.001);
    }

    @Test
    void testConstructorBookingListIsEmpty() {
        assertTrue(new ParkingSlot("S1", ParkingSlotType.REGULAR).getBookings().isEmpty());
    }

    @Test
    void testConstructorWalletIsNotNull() {
        assertNotNull(new ParkingSlot("S1", ParkingSlotType.REGULAR).getWallet());
    }

    // ── activate / deactivate ─────────────────────────────────────────────────

    @Test
    void testDeactivateSetsInactive() {
        ParkingSlot slot = new ParkingSlot("S1", ParkingSlotType.REGULAR);
        slot.deactivate();
        assertFalse(slot.isActive());
    }

    @Test
    void testActivateRestoresActiveAfterDeactivate() {
        ParkingSlot slot = new ParkingSlot("S1", ParkingSlotType.REGULAR);
        slot.deactivate();
        slot.activate();
        assertTrue(slot.isActive());
    }

    // ── isCompatible: inactive slot always returns false ──────────────────────

    @Test
    void testIsCompatibleReturnsFalseWhenInactive() {
        ParkingSlot slot = new ParkingSlot("S1", ParkingSlotType.REGULAR);
        slot.deactivate();
        assertFalse(slot.isCompatible(VehicleType.CAR, start, end));
    }

    @Test
    void testIsCompatibleReturnsTrueAfterReactivation() {
        ParkingSlot slot = new ParkingSlot("S1", ParkingSlotType.REGULAR);
        slot.deactivate();
        slot.activate();
        assertTrue(slot.isCompatible(VehicleType.CAR, start, end));
    }

    // ── isCompatible: MOTORCYCLE  (COMPACT✓  REGULAR✓  LARGE✓  HANDICAPPED✗) ─

    @Test
    void testMotorcycleCompatibleWithCompact() {
        assertTrue(new ParkingSlot("S1", ParkingSlotType.COMPACT)
                .isCompatible(VehicleType.MOTORCYCLE, start, end));
    }

    @Test
    void testMotorcycleCompatibleWithRegular() {
        assertTrue(new ParkingSlot("S1", ParkingSlotType.REGULAR)
                .isCompatible(VehicleType.MOTORCYCLE, start, end));
    }

    @Test
    void testMotorcycleCompatibleWithLarge() {
        assertTrue(new ParkingSlot("S1", ParkingSlotType.LARGE)
                .isCompatible(VehicleType.MOTORCYCLE, start, end));
    }

    @Test
    void testMotorcycleIncompatibleWithHandicapped() {
        assertFalse(new ParkingSlot("S1", ParkingSlotType.HANDICAPPED)
                .isCompatible(VehicleType.MOTORCYCLE, start, end));
    }

    // ── isCompatible: CAR  (COMPACT✗  REGULAR✓  LARGE✓  HANDICAPPED✗) ────────

    @Test
    void testCarIncompatibleWithCompact() {
        assertFalse(new ParkingSlot("S1", ParkingSlotType.COMPACT)
                .isCompatible(VehicleType.CAR, start, end));
    }

    @Test
    void testCarCompatibleWithRegular() {
        assertTrue(new ParkingSlot("S1", ParkingSlotType.REGULAR)
                .isCompatible(VehicleType.CAR, start, end));
    }

    @Test
    void testCarCompatibleWithLarge() {
        assertTrue(new ParkingSlot("S1", ParkingSlotType.LARGE)
                .isCompatible(VehicleType.CAR, start, end));
    }

    @Test
    void testCarIncompatibleWithHandicapped() {
        assertFalse(new ParkingSlot("S1", ParkingSlotType.HANDICAPPED)
                .isCompatible(VehicleType.CAR, start, end));
    }

    // ── isCompatible: BUS  (COMPACT✗  REGULAR✗  LARGE✓  HANDICAPPED✗) ────────

    @Test
    void testBusIncompatibleWithCompact() {
        assertFalse(new ParkingSlot("S1", ParkingSlotType.COMPACT)
                .isCompatible(VehicleType.BUS, start, end));
    }

    @Test
    void testBusIncompatibleWithRegular() {
        assertFalse(new ParkingSlot("S1", ParkingSlotType.REGULAR)
                .isCompatible(VehicleType.BUS, start, end));
    }

    @Test
    void testBusCompatibleWithLarge() {
        assertTrue(new ParkingSlot("S1", ParkingSlotType.LARGE)
                .isCompatible(VehicleType.BUS, start, end));
    }

    @Test
    void testBusIncompatibleWithHandicapped() {
        assertFalse(new ParkingSlot("S1", ParkingSlotType.HANDICAPPED)
                .isCompatible(VehicleType.BUS, start, end));
    }

    // ── isCompatible: BICYCLE  (COMPACT✓  REGULAR✓  LARGE✓  HANDICAPPED✓) ───

    @Test
    void testBicycleCompatibleWithCompact() {
        assertTrue(new ParkingSlot("S1", ParkingSlotType.COMPACT)
                .isCompatible(VehicleType.BICYCLE, start, end));
    }

    @Test
    void testBicycleCompatibleWithRegular() {
        assertTrue(new ParkingSlot("S1", ParkingSlotType.REGULAR)
                .isCompatible(VehicleType.BICYCLE, start, end));
    }

    @Test
    void testBicycleCompatibleWithLarge() {
        assertTrue(new ParkingSlot("S1", ParkingSlotType.LARGE)
                .isCompatible(VehicleType.BICYCLE, start, end));
    }

    @Test
    void testBicycleCompatibleWithHandicapped() {
        assertTrue(new ParkingSlot("S1", ParkingSlotType.HANDICAPPED)
                .isCompatible(VehicleType.BICYCLE, start, end));
    }

    // ── isCompatible: MICROCAR  (COMPACT✓  REGULAR✓  LARGE✗  HANDICAPPED✗) ──
    // Note — BUG-04: the switch case is missing a break statement but is accidentally correct.

    @Test
    void testMicrocarCompatibleWithCompact() {
        assertTrue(new ParkingSlot("S1", ParkingSlotType.COMPACT)
                .isCompatible(VehicleType.MICROCAR, start, end));
    }

    @Test
    void testMicrocarCompatibleWithRegular() {
        assertTrue(new ParkingSlot("S1", ParkingSlotType.REGULAR)
                .isCompatible(VehicleType.MICROCAR, start, end));
    }

    @Test
    void testMicrocarIncompatibleWithLarge() {
        assertFalse(new ParkingSlot("S1", ParkingSlotType.LARGE)
                .isCompatible(VehicleType.MICROCAR, start, end));
    }

    @Test
    void testMicrocarIncompatibleWithHandicapped() {
        assertFalse(new ParkingSlot("S1", ParkingSlotType.HANDICAPPED)
                .isCompatible(VehicleType.MICROCAR, start, end));
    }

    // ── isCompatible: TRUCK  (all✗) ──────────────────────────────────────────

    @Test
    void testTruckIncompatibleWithAllSlotTypes() {
        for (ParkingSlotType type : ParkingSlotType.values()) {
            assertFalse(new ParkingSlot("S1", type).isCompatible(VehicleType.TRUCK, start, end),
                    "TRUCK should be incompatible with " + type);
        }
    }

    // ── isCompatible: occupied slot ───────────────────────────────────────────

    @Test
    void testIsCompatibleReturnsFalseWhenSlotIsOccupied() {
        ParkingSlot slot = new ParkingSlot("S1", ParkingSlotType.REGULAR);
        Vehicle v = new Vehicle(1, VehicleType.CAR, 0.0);
        slot.getBookings().add(new Booking(1, v, slot, start, end, 20.0));
        assertFalse(slot.isCompatible(VehicleType.CAR, start, end));
    }

    // ── isAvailable: basic cases ─────────────────────────────────────────────

    @Test
    void testIsAvailableWithNoBookings() {
        assertTrue(new ParkingSlot("S1", ParkingSlotType.REGULAR).isAvailable(start, end));
    }

    @Test
    void testIsAvailableReturnsFalseForExactTimeOverlap() {
        ParkingSlot slot = new ParkingSlot("S1", ParkingSlotType.REGULAR);
        slot.getBookings().add(booking(slot, start, end));
        assertFalse(slot.isAvailable(start, end));
    }

    @Test
    void testIsAvailableReturnsFalseForOverlapAtStart() {
        // Existing 10:00–12:00 | Request 11:00–13:00
        ParkingSlot slot = new ParkingSlot("S1", ParkingSlotType.REGULAR);
        slot.getBookings().add(booking(slot, start, end));
        assertFalse(slot.isAvailable(start.plusHours(1), end.plusHours(1)));
    }

    @Test
    void testIsAvailableReturnsFalseForOverlapAtEnd() {
        // Existing 10:00–12:00 | Request 09:00–11:00
        ParkingSlot slot = new ParkingSlot("S1", ParkingSlotType.REGULAR);
        slot.getBookings().add(booking(slot, start, end));
        assertFalse(slot.isAvailable(start.minusHours(1), start.plusHours(1)));
    }

    @Test
    void testIsAvailableReturnsFalseWhenRequestContainedWithinBooking() {
        // Existing 10:00–14:00 | Request 11:00–13:00
        ParkingSlot slot = new ParkingSlot("S1", ParkingSlotType.REGULAR);
        slot.getBookings().add(booking(slot, start, start.plusHours(4)));
        assertFalse(slot.isAvailable(start.plusHours(1), start.plusHours(3)));
    }

    @Test
    void testIsAvailableReturnsFalseWhenRequestContainsBooking() {
        // Existing 11:00–13:00 | Request 10:00–14:00
        ParkingSlot slot = new ParkingSlot("S1", ParkingSlotType.REGULAR);
        slot.getBookings().add(booking(slot, start.plusHours(1), start.plusHours(3)));
        assertFalse(slot.isAvailable(start, start.plusHours(4)));
    }

    @Test
    void testIsAvailableTrueForAdjacentBookingImmediatelyBefore() {
        // Existing ends exactly when request starts — must not overlap
        ParkingSlot slot = new ParkingSlot("S1", ParkingSlotType.REGULAR);
        slot.getBookings().add(booking(slot, start, end));
        assertTrue(slot.isAvailable(end, end.plusHours(2)));
    }

    @Test
    void testIsAvailableTrueForAdjacentBookingImmediatelyAfter() {
        // Request ends exactly when existing starts — must not overlap
        ParkingSlot slot = new ParkingSlot("S1", ParkingSlotType.REGULAR);
        slot.getBookings().add(booking(slot, start, end));
        assertTrue(slot.isAvailable(start.minusHours(2), start));
    }

    @Test
    void testIsAvailableTrueInGapBetweenTwoBookings() {
        ParkingSlot slot = new ParkingSlot("S1", ParkingSlotType.REGULAR);
        slot.getBookings().add(booking(slot, start, end));
        slot.getBookings().add(booking(slot, end.plusHours(2), end.plusHours(4)));
        assertTrue(slot.isAvailable(end, end.plusHours(2)));
    }

    // ── BUG-01: isAvailable must ignore CANCELLED and COMPLETED bookings ──────

    @Test
    void testCancelledBookingFreesSlotForTheSameWindow() {
        // BUG-01: isAvailable() checks every booking regardless of status.
        // A CANCELLED booking must not count as occupying the slot.
        ParkingSlot slot = new ParkingSlot("S1", ParkingSlotType.REGULAR);
        Booking b = booking(slot, start, end);
        b.cancelBooking();
        slot.getBookings().add(b);
        assertTrue(slot.isAvailable(start, end));
    }

    @Test
    void testCompletedBookingFreesSlotForTheSameWindow() {
        // BUG-01: isAvailable() checks every booking regardless of status.
        // A COMPLETED booking must not count as occupying the slot.
        ParkingSlot slot = new ParkingSlot("S1", ParkingSlotType.REGULAR);
        Booking b = booking(slot, start, end);
        b.completeBooking();
        slot.getBookings().add(b);
        assertTrue(slot.isAvailable(start, end));
    }

    @Test
    void testActiveBookingStillBlocksSlotWhenCancelledBookingAlsoExists() {
        // The CANCELLED booking must be ignored; the ACTIVE one must still block.
        ParkingSlot slot = new ParkingSlot("S1", ParkingSlotType.REGULAR);
        Booking cancelled = booking(slot, start, end);
        cancelled.cancelBooking();
        Booking active = booking(slot, start, end);
        slot.getBookings().add(cancelled);
        slot.getBookings().add(active);
        assertFalse(slot.isAvailable(start, end));
    }

    // ── helper ────────────────────────────────────────────────────────────────

    private Booking booking(ParkingSlot slot, LocalDateTime s, LocalDateTime e) {
        return new Booking(1, new Vehicle(1, VehicleType.CAR, 0.0), slot, s, e, 0.0);
    }
}
