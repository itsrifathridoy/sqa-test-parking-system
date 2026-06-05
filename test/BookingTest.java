import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.time.LocalDateTime;
import static org.junit.jupiter.api.Assertions.*;

public class BookingTest {

    private Vehicle vehicle;
    private ParkingSlot slot;
    private LocalDateTime start;
    private LocalDateTime end;

    @BeforeEach
    void setUp() {
        vehicle = new Vehicle(1, VehicleType.CAR, 500.0);
        slot    = new ParkingSlot("S1", ParkingSlotType.REGULAR);
        start   = LocalDateTime.of(2026, 1, 1, 10, 0);
        end     = start.plusHours(2);
    }

    // ── Constructor ───────────────────────────────────────────────────────────

    @Test
    void testConstructorSetsStatusToActive() {
        assertEquals(BookingStatus.ACTIVE,
                new Booking(1, vehicle, slot, start, end, 20.0).getBookingStatus());
    }

    @Test
    void testConstructorSetsBookingId() {
        assertEquals(42, new Booking(42, vehicle, slot, start, end, 35.5).getBookingId());
    }

    @Test
    void testConstructorSetsVehicle() {
        assertSame(vehicle, new Booking(1, vehicle, slot, start, end, 20.0).getVehicle());
    }

    @Test
    void testConstructorSetsParkingSlot() {
        assertSame(slot, new Booking(1, vehicle, slot, start, end, 20.0).getParkingSlot());
    }

    @Test
    void testConstructorSetsStartTime() {
        assertEquals(start, new Booking(1, vehicle, slot, start, end, 20.0).getStartTime());
    }

    @Test
    void testConstructorSetsEndTime() {
        assertEquals(end, new Booking(1, vehicle, slot, start, end, 20.0).getEndTime());
    }

    @Test
    void testConstructorSetsAmount() {
        assertEquals(35.5, new Booking(1, vehicle, slot, start, end, 35.5).getAmount(), 0.001);
    }

    @Test
    void testConstructorWithZeroAmountIsAllowed() {
        Booking b = new Booking(1, vehicle, slot, start, end, 0.0);
        assertEquals(0.0, b.getAmount(), 0.001);
        assertEquals(BookingStatus.ACTIVE, b.getBookingStatus());
    }

    // ── completeBooking ───────────────────────────────────────────────────────

    @Test
    void testCompleteBookingSetsStatusToCompleted() {
        Booking b = new Booking(1, vehicle, slot, start, end, 20.0);
        b.completeBooking();
        assertEquals(BookingStatus.COMPLETED, b.getBookingStatus());
    }

    @Test
    void testCompleteBookingDoesNotChangeAmount() {
        Booking b = new Booking(1, vehicle, slot, start, end, 20.0);
        b.completeBooking();
        assertEquals(20.0, b.getAmount(), 0.001);
    }

    @Test
    void testCompleteBookingDoesNotChangeVehicle() {
        Booking b = new Booking(1, vehicle, slot, start, end, 20.0);
        b.completeBooking();
        assertSame(vehicle, b.getVehicle());
    }

    @Test
    void testCompleteBookingDoesNotChangeParkingSlot() {
        Booking b = new Booking(1, vehicle, slot, start, end, 20.0);
        b.completeBooking();
        assertSame(slot, b.getParkingSlot());
    }

    // ── cancelBooking ─────────────────────────────────────────────────────────

    @Test
    void testCancelBookingSetsStatusToCancelled() {
        Booking b = new Booking(1, vehicle, slot, start, end, 20.0);
        b.cancelBooking();
        assertEquals(BookingStatus.CANCELLED, b.getBookingStatus());
    }

    @Test
    void testCancelBookingDoesNotChangeAmount() {
        Booking b = new Booking(1, vehicle, slot, start, end, 20.0);
        b.cancelBooking();
        assertEquals(20.0, b.getAmount(), 0.001);
    }

    @Test
    void testCancelBookingDoesNotChangeVehicle() {
        Booking b = new Booking(1, vehicle, slot, start, end, 20.0);
        b.cancelBooking();
        assertSame(vehicle, b.getVehicle());
    }

    // ── Initial status ────────────────────────────────────────────────────────

    @Test
    void testInitialStatusIsNotCompletedOrCancelled() {
        Booking b = new Booking(1, vehicle, slot, start, end, 20.0);
        assertNotEquals(BookingStatus.COMPLETED,  b.getBookingStatus());
        assertNotEquals(BookingStatus.CANCELLED,  b.getBookingStatus());
    }

    // ── toString ──────────────────────────────────────────────────────────────

    @Test
    void testToStringContainsBookingId() {
        assertTrue(new Booking(99, vehicle, slot, start, end, 20.0).toString().contains("99"));
    }
}
