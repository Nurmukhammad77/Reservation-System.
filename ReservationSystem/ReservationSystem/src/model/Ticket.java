package model;

public class Ticket {
    private static int ticketCounter = 0;
    private int ticketID;
    private String passengerName;
    private Transport transport;
    private String travelDate;

    // Yangi ticket yaratish
    public Ticket(String passengerName, Transport transport, String travelDate) {
        this.ticketID = ++ticketCounter;
        this.passengerName = passengerName;
        this.transport = transport;
        this.travelDate = travelDate;
    }

    // Database dan yuklash uchun
    public Ticket(int ticketID, String passengerName, Transport transport, String travelDate) {
        this.ticketID = ticketID;
        this.passengerName = passengerName;
        this.transport = transport;
        this.travelDate = travelDate;
        // Counter ni yangilash
        if (ticketID > ticketCounter) {
            ticketCounter = ticketID;
        }
    }

    public int getTicketID() { return ticketID; }
    public String getPassengerName() { return passengerName; }
    public Transport getTransport() { return transport; }
    public String getTravelDate() { return travelDate; }

    public String displayTicket() {
        return String.format("ID:%d | %s | %s | Date:%s", ticketID, passengerName, transport.display(), travelDate);
    }
}