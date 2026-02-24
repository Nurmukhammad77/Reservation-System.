package ui;

import db.DatabaseManager;
import model.*;
import network.Client;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.io.FileWriter;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.ArrayList;

public class ReservationSystemGUI extends JFrame {

    // --- Data ---
    //Madamin - Bu data strukturalari logic uchun
    public ArrayList<User> users = new ArrayList<>();
    public ArrayList<Ticket> allTickets = new ArrayList<>();
    private Transport[] transports = new Transport[3];
    private User currentUser = null;

    // --- GUI components ---
    //Nurmuhammad - Bu GUI komponentlari
    private CardLayout cardLayout = new CardLayout();
    private JPanel mainPanel = new JPanel(cardLayout);

    private JTextField regUserField = new JTextField(15);
    private JPasswordField regPassField = new JPasswordField(15);
    private JCheckBox regAdminCheck = new JCheckBox("Register as admin");

    private JTextField loginUserField = new JTextField(15);
    private JPasswordField loginPassField = new JPasswordField(15);

    private DefaultListModel<String> userTicketsListModel = new DefaultListModel<>();
    private JList<String> userTicketsList = new JList<>(userTicketsListModel);

    private DefaultListModel<String> adminTicketsListModel = new DefaultListModel<>();
    private JList<String> adminTicketsList = new JList<>(adminTicketsListModel);

    private JComboBox<Transport> transportCombo;
    private JTextField dateField = new JTextField(10);

    public ReservationSystemGUI() {
        //  Nurmuhammad - Asosiy oyna sozlash
        setTitle("Ticket Reservation System");
        setSize(800, 500);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        //  Nurmuhammad - Fon rangi
        getContentPane().setBackground(new Color(240, 240, 240));

        //  Nurmuhammad - Transportlarni yaratish
        transports[0] = new Bus("New York", 25.50);
        transports[1] = new Train("Los Angeles", 50.00);
        transports[2] = new Airplane("Chicago", 200.75);

        //  Nurmuhammad - Barcha ekranlarni qo'shish
        mainPanel.add(buildWelcomePanel(), "welcome");
        mainPanel.add(buildRegisterPanel(), "register");
        mainPanel.add(buildLoginPanel(), "login");
        mainPanel.add(buildUserPanel(), "user");
        mainPanel.add(buildAdminPanel(), "admin");

        add(mainPanel);
        cardLayout.show(mainPanel, "welcome");
    }

    // ---------------------- PANELS ----------------------

    private JPanel buildWelcomePanel() {
        //  Nurmuhammad - Welcome panel dizayni
        JPanel p = new JPanel(new BorderLayout(10, 10)); // gap between components
        p.setBorder(new EmptyBorder(20, 20, 20, 20));
        p.setBackground(new Color(240, 240, 240)); //border of welcome window

        JLabel title = new JLabel("Welcome to the Ticket Reservation System", SwingConstants.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 20));// name of font
        p.add(title, BorderLayout.NORTH);

        JPanel center = new JPanel();
        center.setLayout(new BoxLayout(center, BoxLayout.Y_AXIS));
        center.setBorder(new EmptyBorder(10, 100, 10, 100));
        center.setBackground(new Color(240, 240, 240)); // welcome entered window

        //  Nurmuhammad - Tugmalarni yaratish va navigatsiya qo'shish
        JButton btnRegister = createBlueButton("Register");
        btnRegister.addActionListener(e -> cardLayout.show(mainPanel, "register"));

        JButton btnLogin = createBlueButton("Login");
        btnLogin.addActionListener(e -> cardLayout.show(mainPanel, "login"));

        //  Nurmuhammad - Tugma yaratish
        JButton btnSave = createBlueButton("Save Bookings (Async)");
        //  Madamin - Bu tugma uchun action listener
        btnSave.addActionListener(e -> saveBookingsAsync());

        //  Nurmuhammad - Tugma yaratish
        JButton btnPing = createBlueButton("Ping Server");
        //  Madamin - Bu tugma uchun action listener
        btnPing.addActionListener(e -> {
            String result = Client.pingServer();
            JOptionPane.showMessageDialog(this, "Server response: " + result);
        });

        //  Nurmuhammad - Exit tugmasi va navigatsiya
        JButton btnExit = createRedButton("Exit");
        btnExit.addActionListener(e -> System.exit(0));

        //  Nurmuhammad - Tugmalarni joylashtirish
        center.add(Box.createVerticalStrut(20));
        center.add(btnRegister);
        center.add(Box.createVerticalStrut(10));
        center.add(btnLogin);
        center.add(Box.createVerticalStrut(10));
        center.add(btnSave);
        center.add(Box.createVerticalStrut(10));
        center.add(btnPing);
        center.add(Box.createVerticalStrut(10));
        center.add(btnExit);

        p.add(center, BorderLayout.CENTER);
        return p;
    }

    private JPanel buildRegisterPanel() {
        //  Nurmuhammad - Register panel dizayni
        JPanel p = new JPanel(new BorderLayout(10, 10));
        p.setBorder(new EmptyBorder(20, 120, 20, 120));
        p.setBackground(new Color(240, 240, 240)); // inside colour of register

        JLabel lbl = new JLabel("Register New User", SwingConstants.CENTER);
        lbl.setFont(new Font("Arial", Font.BOLD, 18));
        p.add(lbl, BorderLayout.NORTH);

        //  Nurmuhammad - Forma elementlarini joylashtirish
        JPanel form = new JPanel(new GridLayout(4, 2, 8, 8));
        form.setBackground(new Color(240, 240, 240)); //inside colour of register window
        form.add(new JLabel("Username:"));
        form.add(regUserField);
        form.add(new JLabel("Password:"));
        form.add(regPassField);
        form.add(new JLabel(""));
        form.add(regAdminCheck);

        //  Nurmuhammad - Register tugmasi yaratish
        JButton btnReg = createBlueButton("Register");
        //  Madamin - Register logikasi
        btnReg.addActionListener(e -> {
            String uname = regUserField.getText().trim();
            String pwd = new String(regPassField.getPassword()).trim();
            boolean admin = regAdminCheck.isSelected();

            if (uname.isEmpty() || pwd.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Enter username and password.");
                return;
            }

            for (User u : users)
                if (u.getUsername().equals(uname)) {
                    JOptionPane.showMessageDialog(this, "User already exists!");
                    return;
                }

            User newUser = new User(uname, pwd, admin);
            users.add(newUser);
            saveUserToDB(newUser);

            JOptionPane.showMessageDialog(this, "Registration successful!");
            regUserField.setText("");
            regPassField.setText("");
            regAdminCheck.setSelected(false);
            cardLayout.show(mainPanel, "welcome");
        });

        //  Nurmuhammad - Back tugmasi va navigatsiya
        JButton btnBack = createRedButton("Back");
        btnBack.addActionListener(e -> cardLayout.show(mainPanel, "welcome"));

        JPanel bottom = new JPanel();
        bottom.setBackground(new Color(240, 240, 240)); // around colour of back
        bottom.add(btnReg);
        bottom.add(btnBack);
        p.add(form, BorderLayout.CENTER);
        p.add(bottom, BorderLayout.SOUTH);
        return p;
    }

    private JPanel buildLoginPanel() {
        //  Nurmuhammad - Login panel dizayni
        JPanel p = new JPanel(new BorderLayout(10, 10));
        p.setBorder(new EmptyBorder(20, 120, 20, 120));
        p.setBackground(new Color(240, 240, 240)); // inside colour of login btn

        JLabel lbl = new JLabel("Login", SwingConstants.CENTER);
        lbl.setFont(new Font("Arial", Font.BOLD, 18));
        p.add(lbl, BorderLayout.NORTH);

        //  Nurmuhammad - Forma elementlarini joylashtirish
        JPanel form = new JPanel(new GridLayout(3, 2, 8, 8));
        form.setBackground(new Color(240, 240, 240));
        form.add(new JLabel("Username:"));
        form.add(loginUserField);
        form.add(new JLabel("Password:"));
        form.add(loginPassField);

        //  Nurmuhammad - Login tugmasi yaratish
        JButton btnLogin = createBlueButton("Login");
        //  Madamin - Login logikasi
        btnLogin.addActionListener(e -> {
            String uname = loginUserField.getText().trim();
            String pwd = new String(loginPassField.getPassword()).trim();

            User found = null;
            for (User u : users)
                if (u.getUsername().equals(uname) && u.checkPassword(pwd)) {
                    found = u;
                    break;
                }
            if (found == null) {
                JOptionPane.showMessageDialog(this, "Invalid credentials.");
                return;
            }

            currentUser = found;
            loginUserField.setText("");
            loginPassField.setText("");

            if (currentUser.isAdmin()) {
                refreshAdminTickets();
                cardLayout.show(mainPanel, "admin");
            } else {
                refreshUserTickets();
                cardLayout.show(mainPanel, "user");
            }
        });

        //  Nurmuhammad - Back tugmasi va navigatsiya
        JButton btnBack = createRedButton("Back");
        btnBack.addActionListener(e -> cardLayout.show(mainPanel, "welcome"));

        JPanel bottom = new JPanel();
        bottom.setBackground(new Color(240, 240, 240));
        bottom.add(btnLogin);
        bottom.add(btnBack);
        p.add(form, BorderLayout.CENTER);
        p.add(bottom, BorderLayout.SOUTH);
        return p;
    }

    private JPanel buildUserPanel() {
        //  Nurmuhammad - User panel dizayni
        JPanel p = new JPanel(new BorderLayout(10, 10));
        p.setBorder(new EmptyBorder(10, 10, 10, 10));
        p.setBackground(new Color(240, 240, 240));

        JLabel lbl = new JLabel("User Menu", SwingConstants.CENTER);
        lbl.setFont(new Font("Arial", Font.BOLD, 18));
        p.add(lbl, BorderLayout.NORTH);

        //  Nurmuhammad - Ro'yxat va scroll panel yaratish
        userTicketsList.setVisibleRowCount(12);
        JScrollPane scroll = new JScrollPane(userTicketsList);
        JPanel center = new JPanel(new BorderLayout());
        center.setBackground(new Color(240, 240, 240));
        center.add(new JLabel("My Tickets:"), BorderLayout.NORTH);
        center.add(scroll, BorderLayout.CENTER);
        p.add(center, BorderLayout.CENTER);

        JPanel buttons = new JPanel();
        buttons.setBackground(new Color(240, 240, 240));

        //  Nurmuhammad - Book Ticket tugmasi va dialog
        JButton btnBook = createBlueButton("Book Ticket");
        btnBook.addActionListener(e -> showBookingDialog());

        //  Nurmuhammad - Cancel Ticket tugmasi
        JButton btnCancel = createRedButton("Cancel Ticket");
        // PERSON 2: Madamin - Cancel ticket logikasi
        btnCancel.addActionListener(e -> cancelSelectedTicketForUser());

        //  Nurmuhammad - Logout tugmasi va navigatsiya
        JButton btnLogout = createRedButton("Logout");
        btnLogout.addActionListener(e -> {
            currentUser = null;
            cardLayout.show(mainPanel, "welcome");
        });

        buttons.add(btnBook);
        buttons.add(btnCancel);
        buttons.add(btnLogout);
        p.add(buttons, BorderLayout.SOUTH);

        return p;
    }

    private JPanel buildAdminPanel() {
        //  Nurmuhammad - Admin panel dizayni
        JPanel p = new JPanel(new BorderLayout(10, 10));
        p.setBorder(new EmptyBorder(10, 10, 10, 10));
        p.setBackground(new Color(240, 240, 240));

        JLabel lbl = new JLabel("Admin Menu", SwingConstants.CENTER);
        lbl.setFont(new Font("Arial", Font.BOLD, 18));
        p.add(lbl, BorderLayout.NORTH);

        //  Nurmuhammad - Admin ro'yxati va scroll panel
        adminTicketsList.setVisibleRowCount(12);
        JScrollPane scroll = new JScrollPane(adminTicketsList);
        p.add(scroll, BorderLayout.CENTER);

        JPanel buttons = new JPanel();
        buttons.setBackground(new Color(240, 240, 240));

        //  Nurmuhammad - Refresh tugmasi
        JButton btnRefresh = createBlueButton("Refresh");
        //  Madamin - Refresh logikasi
        btnRefresh.addActionListener(e -> refreshAdminTickets());

        //  Nurmuhammad - Save Bookings tugmasi
        JButton btnSave = createBlueButton("Save Bookings (Async)");
        //  Madamin - Save logikasi
        btnSave.addActionListener(e -> saveBookingsAsync());

        //  Nurmuhammad - Logout tugmasi va navigatsiya
        JButton btnLogout = createRedButton("Logout");
        btnLogout.addActionListener(e -> {
            currentUser = null;
            cardLayout.show(mainPanel, "welcome");
        });

        buttons.add(btnRefresh);
        buttons.add(btnSave);
        buttons.add(btnLogout);
        p.add(buttons, BorderLayout.SOUTH);

        return p;
    }

    // ---------------------- YORDAMCHI METHODLAR ----------------------

    //  Nurmuhammad - Tugma dizayni
    private JButton createBlueButton(String text) {
        JButton button = new JButton(text);
        button.setBackground(new Color(90, 130, 180)); // Moviy rang, for buttons itself
        button.setForeground(Color.WHITE); // background shrift
        return button;
    }

    //  Nurmuhammad - Tugma dizayni
    private JButton createRedButton(String text) {
        JButton button = new JButton(text);
        button.setBackground(new Color(220, 60, 60)); // Qizil rang for exit buttons
        button.setForeground(Color.WHITE); //background shrift
        return button;
    }

    // ---------------------- BOOKING / TICKETS ----------------------

    private void showBookingDialog() {
        //  Nurmuhammad - Booking dialog oynasi dizayni
        JDialog dialog = new JDialog(this, "Book Ticket", true);
        dialog.setSize(400, 250);
        dialog.setLocationRelativeTo(this);
        dialog.getContentPane().setBackground(new Color(240, 240, 240));

        //  Nurmuhammad - Dialog kontenti dizayni
        JPanel content = new JPanel(new GridLayout(4, 2, 8, 8));
        content.setBorder(new EmptyBorder(12, 12, 12, 12));
        content.setBackground(new Color(240, 240, 240));

        //  Nurmuhammad - Transport tanlash combobox
        transportCombo = new JComboBox<>(transports);
        content.add(new JLabel("Select Transport:"));
        content.add(transportCombo);

        //  Nurmuhammad - Sana kiritish maydoni
        dateField.setText("");
        content.add(new JLabel("Travel Date (YYYY-MM-DD):"));
        content.add(dateField);

        //  Nurmuhammad - Book tugmasi
        JButton btnBook = createBlueButton("Book");
        //  Madamin - Booking logikasi
        btnBook.addActionListener(e -> {
            Transport t = (Transport) transportCombo.getSelectedItem();
            String date = dateField.getText().trim();

            if (t == null || date.isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "Select transport and date.");
                return;
            }

            Ticket newTicket = new Ticket(currentUser.getUsername(), t, date);
            allTickets.add(newTicket);
            currentUser.addTicket(newTicket);

            JOptionPane.showMessageDialog(dialog, "Ticket booked! ID:" + newTicket.getTicketID());
            refreshUserTickets();
            dialog.dispose();
        });

        //  Nurmuhammad - Cancel tugmasi va dialog yopish
        JButton btnCancel = createRedButton("Cancel");
        btnCancel.addActionListener(e -> dialog.dispose());

        JPanel bottom = new JPanel();
        bottom.setBackground(new Color(240, 240, 240));
        bottom.add(btnBook);
        bottom.add(btnCancel);

        dialog.setLayout(new BorderLayout());
        dialog.add(content, BorderLayout.CENTER);
        dialog.add(bottom, BorderLayout.SOUTH);
        dialog.setVisible(true);
    }

    //  Madamin - Foydalanuvchi biletlarini yangilash logikasi
    private void refreshUserTickets() {
        userTicketsListModel.clear();
        if (currentUser != null)
            for (Ticket t : currentUser.getMyTickets())
                userTicketsListModel.addElement(t.displayTicket());
    }

    //  Madamin - Admin biletlarini yangilash logikasi
    private void refreshAdminTickets() {
        adminTicketsListModel.clear();
        for (Ticket t : allTickets)
            adminTicketsListModel.addElement(t.displayTicket());
    }

    //  Madamin - Biletni bekor qilish logikasi
    private void cancelSelectedTicketForUser() {
        int index = userTicketsList.getSelectedIndex();
        if (index == -1) {
            JOptionPane.showMessageDialog(this, "Select ticket to cancel.");
            return;
        }

        String selected = userTicketsListModel.getElementAt(index);
        int id = parseTicketID(selected);
        if (id == -1) {
            JOptionPane.showMessageDialog(this, "Cannot parse ticket ID.");
            return;
        }

        boolean removedFromUser = currentUser.removeTicketByID(id);
        if (!removedFromUser) {
            JOptionPane.showMessageDialog(this, "Ticket not found.");
            return;
        }

        allTickets.removeIf(t -> t.getTicketID() == id);

        JOptionPane.showMessageDialog(this, "Ticket cancelled.");
        refreshUserTickets();
        refreshAdminTickets();
    }

    //  Madamin - Ticket ID ni parse qilish logikasi
    private int parseTicketID(String s) {
        try {
            s = s.trim();
            if (!s.startsWith("ID:")) return -1;
            int idx = s.indexOf('|');
            String idPart = idx == -1 ? s.substring(3).trim() : s.substring(3, idx).trim();
            return Integer.parseInt(idPart);
        } catch (Exception e) {
            return -1;
        }
    }

    // ---------------------- DATABASE / THREAD ----------------------

    //  Madamin - Database ga foydalanuvchini saqlash
    private void saveUserToDB(User user) {
        new Thread(() -> {
            try {
                Connection conn = DatabaseManager.getInstance().getConnection();
                PreparedStatement ps = conn.prepareStatement(
                        "INSERT OR IGNORE INTO users(username,password,isAdmin) VALUES(?,?,?)");
                ps.setString(1, user.getUsername());
                ps.setString(2, user.checkPassword(user.getUsername()) ? user.getUsername() : user.getUsername());
                ps.setInt(3, user.isAdmin() ? 1 : 0);
                ps.executeUpdate();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }).start();
    }

    //  Madamin - Biletlarni asinxron saqlash
    private void saveBookingsAsync() {
        new Thread(this::saveBookingsToFile).start();
    }

    //  Madamin - Biletlarni faylga saqlash
    private void saveBookingsToFile() {
        try (FileWriter writer = new FileWriter("bookings.csv")) {
            writer.append("TicketID;Passenger;TransportType;Destination;Price;TravelDate\n");
            for (Ticket t : allTickets) {
                Transport tr = t.getTransport();
                writer.append(String.format("%d;%s;%s;%s;%.2f;%s\n",
                        t.getTicketID(), t.getPassengerName(), tr.getType(),
                        tr.getDestination(), tr.getPrice(), t.getTravelDate()));
            }
            JOptionPane.showMessageDialog(this, "Bookings saved to bookings.csv");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
        }
    }
}
