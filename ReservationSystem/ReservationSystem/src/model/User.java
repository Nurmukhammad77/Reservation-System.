package model;

import java.util.ArrayList;
import java.util.List;

public class User {
    private String username;
    private String password;
    private boolean isAdmin;
    private ArrayList<Ticket> myTickets = new ArrayList<>();

    public User(String username, String password, boolean isAdmin) {
        this.username = username;
        this.password = password;
        this.isAdmin = isAdmin;
    }

    public String getUsername() { return username; }
    public String getPassword() { return password; }
    public boolean checkPassword(String pwd) { return password.equals(pwd); }
    public boolean isAdmin() { return isAdmin; }

    public void addTicket(Ticket t) { myTickets.add(t); }

    public boolean removeTicketByID(int ticketID) {
        for (int i = 0; i < myTickets.size(); i++) {
            if (myTickets.get(i).getTicketID() == ticketID) {
                myTickets.remove(i);
                return true;
            }
        }
        return false;
    }

    public List<Ticket> getMyTickets() { return myTickets; }
}