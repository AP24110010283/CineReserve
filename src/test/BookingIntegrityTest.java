package test;
import database.*;
import model.*;
import java.nio.file.Files;
import java.sql.*;
import java.util.List;

/** Runs on a fresh temporary database, never on a customer's reservations. */
public class BookingIntegrityTest {
    public static void main(String[] args) throws Exception {
        var file=Files.createTempFile("cinereserve-integrity-", ".db");
        System.setProperty("cineseat.db.path",file.toString());
        try {
            DBConnection.initializeDatabase();
            var dao=new BookingDAO();
            Seat seat=new SeatDAO().getSeatInventoryForShow(1).stream().filter(Seat::isAvailable).findFirst().orElseThrow();
            double expected=seat.getPrice(); seat.setPrice(1);
            Booking booking=dao.createBooking(1,1,List.of(seat));
            if(booking.getTotalAmount()!=expected) throw new AssertionError("Booking trusted caller price instead of database price");
            dao.cancelBooking(booking.getBookingId(),1);
            System.out.println("PASS: authoritative database price is used");
            try(Connection c=DBConnection.getConnection(); Statement st=c.createStatement()) {
                st.executeUpdate("UPDATE shows SET status='CANCELLED' WHERE show_id=1");
            }
            expectRejected(()->dao.createBooking(1,1,List.of(seat)),"cancelled show");
            try(Connection c=DBConnection.getConnection(); Statement st=c.createStatement()) {
                st.executeUpdate("UPDATE shows SET status='ACTIVE' WHERE show_id=1");
                st.executeUpdate("INSERT INTO screens(screen_id,cinema_id,screen_name) VALUES(99,1,'Other test screen')");
                st.executeUpdate("INSERT INTO seats(seat_id,screen_id,row_label,seat_number,seat_category,price,x_coordinate,y_coordinate) VALUES(999,99,'A',1,'REGULAR',200,0,5)");
            }
            Seat wrong=new Seat(999,99,"A",1,"REGULAR",200,0,5);
            expectRejected(()->dao.createBooking(1,1,List.of(seat,wrong)),"seat from another screen");
            expectRejected(()->dao.createBooking(1,1,List.of(seat,seat)),"duplicate seat input");
            Booking finalBooking=dao.createBooking(1,1,List.of(seat));
            if(finalBooking.getBookedSeats().size()!=1) throw new AssertionError("Unexpected partial booking");
            System.out.println("PASS: rejected bookings leave seats available");
        } finally { Files.deleteIfExists(file); }
    }
    interface Operation { void run() throws Exception; }
    static void expectRejected(Operation op,String scenario) throws Exception {
        try { op.run(); } catch(SQLException|IllegalArgumentException expected) {
            System.out.println("PASS: rejects "+scenario); return;
        }
        throw new AssertionError("Accepted "+scenario);
    }
}
