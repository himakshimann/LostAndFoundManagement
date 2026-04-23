import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class GuiMain {
    private static final Color BACKGROUND = new Color(255, 250, 252);
    private static final Color SURFACE = new Color(255, 245, 248);
    private static final Color CARD = new Color(255, 238, 244);
    private static final Color ACCENT = new Color(235, 185, 210);
    private static final Color ACCENT_DARK = new Color(210, 155, 185);
    private static final Color TEXT = new Color(70, 60, 65);
    private static final Color MUTED = new Color(170, 150, 160);
    private static final Color WHITE = new Color(255, 255, 255);
    private final JFrame frame;
    private final CardLayout cardLayout;
    private final JPanel mainPanel;
    private final AuthService authService;
    private final ItemService itemService;
    private final ClaimService claimService;
    private User currentUser;

    private JLabel welcomeLabel;
    private JButton logoutButton;

    private DefaultTableModel browseItemModel;
    private DefaultTableModel myClaimModel;
    private DefaultTableModel adminItemModel;
    private DefaultTableModel adminClaimModel;
    private DefaultTableModel adminUserModel;

    private JComboBox<String> filterTypeCombo;
    private JTextField searchField;
    private JTextField claimProofField;

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new GuiMain().showGui());
    }

    public GuiMain() {
        this.authService = new AuthService();
        this.itemService = new ItemService();
        this.claimService = new ClaimService();

        frame = new JFrame("University Lost & Found");
        cardLayout = new CardLayout();
        mainPanel = new JPanel(cardLayout);

        mainPanel.add(buildLoginPanel(), "LOGIN");
        mainPanel.add(buildUserPanel(), "USER");
        mainPanel.add(buildAdminPanel(), "ADMIN");

        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(1000, 680);
        frame.setMinimumSize(new Dimension(900, 620));
        frame.getContentPane().setBackground(BACKGROUND);
        UIManager.put("Label.foreground", TEXT);
        UIManager.put("TabbedPane.background", CARD);
        UIManager.put("TabbedPane.foreground", TEXT);
        UIManager.put("TabbedPane.selected", ACCENT);
        frame.setLayout(new BorderLayout());
        frame.add(buildHeaderPanel(), BorderLayout.NORTH);
        frame.add(mainPanel, BorderLayout.CENTER);
    }

    private void showGui() {
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
        showPanel("LOGIN");
    }

    private JPanel buildHeaderPanel() {
        JPanel header = new JPanel();
        header.setBackground(CARD);
        header.setLayout(new BorderLayout());
        header.setBorder(new EmptyBorder(18, 24, 18, 24));

        JLabel title = new JLabel("Lost & Found Management");
        title.setForeground(TEXT);
        title.setFont(new Font("Segoe UI Semibold", Font.BOLD, 24));

        welcomeLabel = new JLabel("Welcome — please login or register.");
        welcomeLabel.setForeground(MUTED);
        welcomeLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));

        logoutButton = createButton("Logout");
        logoutButton.setVisible(false);
        logoutButton.addActionListener(e -> logout());

        JPanel left = new JPanel(new GridLayout(2, 1, 0, 6));
        left.setOpaque(false);
        left.add(title);
        left.add(welcomeLabel);

        header.add(left, BorderLayout.WEST);
        header.add(logoutButton, BorderLayout.EAST);

        return header;
    }

    private JPanel buildLoginPanel() {
        JPanel panel = new JPanel();
        panel.setBackground(BACKGROUND);
        panel.setLayout(new GridBagLayout());

        JPanel card = new JPanel(new GridBagLayout());
        card.setBackground(CARD);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(MUTED),
                new EmptyBorder(30, 36, 30, 36)
        ));

        JLabel title = new JLabel("Access the Lost & Found Portal");
        title.setFont(new Font("Segoe UI", Font.BOLD, 24));
        title.setForeground(TEXT);

        JTextField usernameField = new JTextField(20);
        JPasswordField passwordField = new JPasswordField(20);
        styleInputField(usernameField);
        styleInputField(passwordField);
        JButton loginButton = createButton("Login");
        JButton registerButton = createButton("Register");

        loginButton.addActionListener(e -> attemptLogin(usernameField.getText(), new String(passwordField.getPassword())));
        registerButton.addActionListener(e -> attemptRegister(usernameField.getText(), new String(passwordField.getPassword())));

        JLabel helper = new JLabel("Default admin: admin / admin123");
        helper.setFont(new Font("Segoe UI", Font.ITALIC, 12));
        helper.setForeground(MUTED);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(10, 0, 10, 0);
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        card.add(title, gbc);

        gbc.gridy++;
        gbc.gridwidth = 1;
        card.add(new JLabel("Username"), gbc);
        gbc.gridx = 1;
        card.add(usernameField, gbc);

        gbc.gridx = 0;
        gbc.gridy++;
        card.add(new JLabel("Password"), gbc);
        gbc.gridx = 1;
        card.add(passwordField, gbc);

        gbc.gridx = 0;
        gbc.gridy++;
        gbc.gridwidth = 2;
        card.add(helper, gbc);

        gbc.gridy++;
        JPanel buttonRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        buttonRow.setOpaque(false);
        buttonRow.add(loginButton);
        buttonRow.add(registerButton);
        card.add(buttonRow, gbc);

        panel.add(card);
        return panel;
    }

    private JPanel buildUserPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(BACKGROUND);

        JTabbedPane tabs = new JTabbedPane();
        tabs.setBackground(CARD);
        tabs.setForeground(TEXT);
        tabs.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        tabs.addTab("Browse Items", buildBrowseItemsPanel());
        tabs.addTab("Report Item", buildReportItemPanel());
        tabs.addTab("My Claim Requests", buildMyClaimsPanel());

        panel.add(tabs, BorderLayout.CENTER);
        return panel;
    }

    private JPanel buildAdminPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(BACKGROUND);

        JTabbedPane tabs = new JTabbedPane();
        tabs.setBackground(CARD);
        tabs.setForeground(TEXT);
        tabs.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        tabs.addTab("All Reports", buildAdminReportsPanel());
        tabs.addTab("Claims", buildAdminClaimsPanel());
        tabs.addTab("Users", buildAdminUsersPanel());

        panel.add(tabs, BorderLayout.CENTER);
        return panel;
    }

    private JPanel buildBrowseItemsPanel() {
        JPanel panel = new JPanel(new BorderLayout(12, 12));
        panel.setBorder(new EmptyBorder(16, 16, 16, 16));
        panel.setBackground(SURFACE);

        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        filterPanel.setOpaque(false);
        filterPanel.add(new JLabel("Type:"));

        filterTypeCombo = new JComboBox<>(new String[]{"All", "LOST", "FOUND"});
        filterTypeCombo.setPreferredSize(new Dimension(120, 28));
        filterTypeCombo.setBackground(WHITE);
        filterTypeCombo.setForeground(TEXT);
        filterTypeCombo.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        filterPanel.add(filterTypeCombo);

        filterPanel.add(new JLabel("Search item name:"));
        searchField = new JTextField(18);
        styleInputField(searchField);
        filterPanel.add(searchField);

        JButton searchButton = createButton("Search");
        JButton refreshButton = createButton("Refresh");
        filterPanel.add(searchButton);
        filterPanel.add(refreshButton);

        searchButton.addActionListener(e -> refreshBrowseItems());
        refreshButton.addActionListener(e -> refreshBrowseItems());

        panel.add(filterPanel, BorderLayout.NORTH);

        browseItemModel = createTableModel(new String[]{"ID", "Type", "Name", "Category", "Location", "Date", "Status", "Owner", "ReportedBy"});
        JTable table = new JTable(browseItemModel);
        table.setRowHeight(28);
        table.getTableHeader().setReorderingAllowed(false);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel actionPanel = new JPanel(new BorderLayout(10, 10));
        actionPanel.setOpaque(false);
        claimProofField = new JTextField();
        claimProofField.setPreferredSize(new Dimension(360, 32));
        styleInputField(claimProofField);
        actionPanel.add(claimProofField, BorderLayout.CENTER);

        JPanel buttonGroup = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        buttonGroup.setOpaque(false);
        JButton claimButton = createButton("Request Claim");
        buttonGroup.add(claimButton);
        actionPanel.add(buttonGroup, BorderLayout.EAST);

        actionPanel.add(new JLabel("Select an item then enter proof to request a claim."), BorderLayout.WEST);
        claimButton.addActionListener(e -> createClaim(table));

        panel.add(actionPanel, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel buildReportItemPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));
        panel.setBackground(SURFACE);

        JLabel title = new JLabel("Report a Lost or Found Item");
        title.setFont(new Font("Segoe UI", Font.BOLD, 20));
        title.setForeground(TEXT);

        JRadioButton lostButton = new JRadioButton("Lost", true);
        JRadioButton foundButton = new JRadioButton("Found");
        styleRadioButton(lostButton);
        styleRadioButton(foundButton);
        ButtonGroup reportTypeGroup = new ButtonGroup();
        reportTypeGroup.add(lostButton);
        reportTypeGroup.add(foundButton);

        JTextField nameField = new JTextField(26);
        JTextArea descriptionArea = new JTextArea(5, 26);
        JTextField categoryField = new JTextField(26);
        JTextField locationField = new JTextField(26);
        JTextField dateField = new JTextField(26);
        JTextField ownerField = new JTextField(26);
        styleInputField(nameField);
        styleInputField(descriptionArea);
        styleInputField(categoryField);
        styleInputField(locationField);
        styleInputField(dateField);
        styleInputField(ownerField);

        JButton submitButton = createButton("Submit Report");
        submitButton.addActionListener(e -> submitReport(
                lostButton.isSelected(),
                nameField.getText(),
                descriptionArea.getText(),
                categoryField.getText(),
                locationField.getText(),
                dateField.getText(),
                ownerField.getText()
        ));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        panel.add(title, gbc);

        gbc.gridy++;
        gbc.gridwidth = 1;
        panel.add(new JLabel("Report Type:"), gbc);
        gbc.gridx = 1;
        JPanel typePanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        typePanel.setOpaque(false);
        typePanel.add(lostButton);
        typePanel.add(foundButton);
        panel.add(typePanel, gbc);

        gbc.gridy++;
        gbc.gridx = 0;
        panel.add(new JLabel("Item Name:"), gbc);
        gbc.gridx = 1;
        panel.add(nameField, gbc);

        gbc.gridy++;
        gbc.gridx = 0;
        panel.add(new JLabel("Description:"), gbc);
        gbc.gridx = 1;
        panel.add(new JScrollPane(descriptionArea), gbc);

        gbc.gridy++;
        gbc.gridx = 0;
        panel.add(new JLabel("Category:"), gbc);
        gbc.gridx = 1;
        panel.add(categoryField, gbc);

        gbc.gridy++;
        gbc.gridx = 0;
        panel.add(new JLabel("Location:"), gbc);
        gbc.gridx = 1;
        panel.add(locationField, gbc);

        gbc.gridy++;
        gbc.gridx = 0;
        panel.add(new JLabel("Date (YYYY-MM-DD):"), gbc);
        gbc.gridx = 1;
        panel.add(dateField, gbc);

        gbc.gridy++;
        gbc.gridx = 0;
        panel.add(new JLabel("Owner (if known):"), gbc);
        gbc.gridx = 1;
        panel.add(ownerField, gbc);

        gbc.gridy++;
        gbc.gridx = 0;
        gbc.gridwidth = 2;
        panel.add(submitButton, gbc);

        return panel;
    }

    private JPanel buildMyClaimsPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(new EmptyBorder(16, 16, 16, 16));
        panel.setBackground(SURFACE);

        myClaimModel = createTableModel(new String[]{"Claim ID", "Item ID", "Proof", "Status"});
        JTable table = createStyledTable(myClaimModel);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);

        JButton refreshButton = createButton("Refresh Claims");
        refreshButton.addActionListener(e -> refreshMyClaims());
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        footer.setOpaque(false);
        footer.add(refreshButton);
        panel.add(footer, BorderLayout.SOUTH);

        return panel;
    }

    private JPanel buildAdminReportsPanel() {
        JPanel panel = new JPanel(new BorderLayout(12, 12));
        panel.setBackground(SURFACE);
        panel.setBorder(new EmptyBorder(16, 16, 16, 16));

        adminItemModel = createTableModel(new String[]{"ID", "Type", "Name", "Category", "Location", "Date", "Status", "Owner", "ReportedBy"});
        JTable table = createStyledTable(adminItemModel);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        actions.setOpaque(false);
        JButton refreshButton = createButton("Refresh");
        JButton returnedButton = createButton("Mark Returned");
        JButton deleteButton = createButton("Delete Report");
        actions.add(refreshButton);
        actions.add(returnedButton);
        actions.add(deleteButton);

        returnedButton.addActionListener(e -> markItemReturned(table));
        deleteButton.addActionListener(e -> deleteItem(table));
        refreshButton.addActionListener(e -> refreshAdminItems());

        panel.add(actions, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel buildAdminClaimsPanel() {
        JPanel panel = new JPanel(new BorderLayout(12, 12));
        panel.setBackground(SURFACE);
        panel.setBorder(new EmptyBorder(16, 16, 16, 16));

        adminClaimModel = createTableModel(new String[]{"Claim ID", "Item ID", "Requester", "Proof", "Status"});
        JTable table = createStyledTable(adminClaimModel);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        actions.setOpaque(false);
        JButton refreshButton = createButton("Refresh");
        JButton approveButton = createButton("Approve");
        JButton rejectButton = createButton("Reject");
        actions.add(refreshButton);
        actions.add(approveButton);
        actions.add(rejectButton);

        approveButton.addActionListener(e -> processClaim(table, true));
        rejectButton.addActionListener(e -> processClaim(table, false));
        refreshButton.addActionListener(e -> refreshAdminClaims());

        panel.add(actions, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel buildAdminUsersPanel() {
        JPanel panel = new JPanel(new BorderLayout(12, 12));
        panel.setBackground(SURFACE);
        panel.setBorder(new EmptyBorder(16, 16, 16, 16));

        adminUserModel = createTableModel(new String[]{"User ID", "Username", "Role"});
        JTable table = createStyledTable(adminUserModel);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        actions.setOpaque(false);
        JButton refreshButton = createButton("Refresh");
        JButton deleteButton = createButton("Delete User");
        actions.add(refreshButton);
        actions.add(deleteButton);

        deleteButton.addActionListener(e -> deleteUser(table));
        refreshButton.addActionListener(e -> refreshAdminUsers());

        panel.add(actions, BorderLayout.SOUTH);
        return panel;
    }

    private JButton createButton(String text) {
        JButton button = new JButton(text);
        button.setBackground(ACCENT);
        button.setForeground(TEXT);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(ACCENT_DARK),
                BorderFactory.createEmptyBorder(10, 20, 10, 20)
        ));
        button.setFont(new Font("Segoe UI Semibold", Font.PLAIN, 14));
        return button;
    }

    private void styleInputField(JComponent field) {
        field.setBackground(WHITE);
        field.setForeground(TEXT);
        field.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(MUTED),
                BorderFactory.createEmptyBorder(8, 10, 8, 10)
        ));
        if (field instanceof JTextArea) {
            ((JTextArea) field).setLineWrap(true);
            ((JTextArea) field).setWrapStyleWord(true);
        }
    }

    private DefaultTableModel createTableModel(String[] columns) {
        return new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }

    private JTable createStyledTable(DefaultTableModel model) {
        JTable table = new JTable(model);
        table.setRowHeight(28);
        table.setBackground(WHITE);
        table.setForeground(TEXT);
        table.setSelectionBackground(ACCENT);
        table.setSelectionForeground(TEXT);
        table.setShowGrid(false);
        table.setIntercellSpacing(new Dimension(0, 0));

        Color headerBackground = CARD;
        table.getTableHeader().setBackground(headerBackground);
        table.getTableHeader().setForeground(TEXT);
        table.getTableHeader().setFont(new Font("Segoe UI Semibold", Font.PLAIN, 13));
        table.getTableHeader().setReorderingAllowed(false);
        return table;
    }

    private void styleRadioButton(JRadioButton button) {
        button.setForeground(TEXT);
        button.setBackground(CARD);
        button.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        button.setFocusPainted(false);
    }

    private void showPanel(String name) {
        cardLayout.show(mainPanel, name);
        logoutButton.setVisible(!"LOGIN".equals(name));
        updateHeader();

        if ("USER".equals(name)) {
            refreshBrowseItems();
            refreshMyClaims();
        } else if ("ADMIN".equals(name)) {
            refreshAdminItems();
            refreshAdminClaims();
            refreshAdminUsers();
        }
    }

    private void updateHeader() {
        if (currentUser != null) {
            welcomeLabel.setText(String.format("Signed in as %s (%s)", currentUser.getUsername(), currentUser.getRole()));
        } else {
            welcomeLabel.setText("Welcome — please login or register.");
        }
    }

    private void attemptLogin(String username, String password) {
        try {
            User user = authService.login(username, password);
            if (user == null) {
                showError("Login failed", "Invalid username or password.");
                return;
            }
            currentUser = user;
            showPanel(user.getRole() == Role.ADMIN ? "ADMIN" : "USER");
        } catch (Exception ex) {
            showError("Login error", ex.getMessage());
        }
    }

    private void attemptRegister(String username, String password) {
        try {
            User user = authService.registerUser(username, password);
            authService.saveUsers();
            showInfo("Registration successful", "Your account has been created with ID: " + user.getId());
        } catch (IllegalArgumentException ex) {
            showError("Registration failed", ex.getMessage());
        }
    }

    private void logout() {
        currentUser = null;
        showPanel("LOGIN");
    }

    private void refreshBrowseItems() {
        browseItemModel.setRowCount(0);
        String type = filterTypeCombo.getSelectedItem().toString();
        String query = searchField.getText().trim();

        List<Item> items;
        if (query.isEmpty()) {
            items = "All".equals(type)
                    ? itemService.getAllItems()
                    : itemService.getItemsByType(type);
        } else {
            items = itemService.searchItems(query, "name");
            if (!"All".equals(type)) {
                items.removeIf(item -> !item.getType().equalsIgnoreCase(type));
            }
        }

        for (Item item : items) {
            browseItemModel.addRow(new Object[]{
                    item.getItemId(),
                    item.getType(),
                    item.getItemName(),
                    item.getCategory(),
                    item.getLocation(),
                    item.getDate(),
                    item.getStatus(),
                    item.getOwner(),
                    item.getReportedByUserId()
            });
        }
    }

    private void refreshMyClaims() {
        myClaimModel.setRowCount(0);
        if (currentUser == null) {
            return;
        }

        List<ClaimRequest> claims = claimService.getClaimsByUserId(currentUser.getId());
        for (ClaimRequest claim : claims) {
            myClaimModel.addRow(new Object[]{
                    claim.getClaimId(),
                    claim.getItemId(),
                    claim.getProof(),
                    claim.getStatus()
            });
        }
    }

    private void refreshAdminItems() {
        adminItemModel.setRowCount(0);
        List<Item> items = itemService.getAllItems();
        for (Item item : items) {
            adminItemModel.addRow(new Object[]{
                    item.getItemId(),
                    item.getType(),
                    item.getItemName(),
                    item.getCategory(),
                    item.getLocation(),
                    item.getDate(),
                    item.getStatus(),
                    item.getOwner(),
                    item.getReportedByUserId()
            });
        }
    }

    private void refreshAdminClaims() {
        adminClaimModel.setRowCount(0);
        for (ClaimRequest claim : claimService.getAllClaims()) {
            User requester = authService.getUserById(claim.getRequesterUserId());
            String requesterName = requester != null ? requester.getUsername() : "Unknown";
            adminClaimModel.addRow(new Object[]{
                    claim.getClaimId(),
                    claim.getItemId(),
                    requesterName,
                    claim.getProof(),
                    claim.getStatus()
            });
        }
    }

    private void refreshAdminUsers() {
        adminUserModel.setRowCount(0);
        for (User user : authService.getAllUsers()) {
            adminUserModel.addRow(new Object[]{
                    user.getId(),
                    user.getUsername(),
                    user.getRole()
            });
        }
    }

    private void createClaim(JTable table) {
        if (currentUser == null) {
            return;
        }
        int selectedRow = table.getSelectedRow();
        if (selectedRow < 0) {
            showError("Select item", "Please select an item from the table first.");
            return;
        }

        String proof = claimProofField.getText().trim();
        if (proof.isEmpty()) {
            showError("Proof required", "Enter a short proof or supporting detail before requesting a claim.");
            return;
        }

        int itemId = (int) browseItemModel.getValueAt(selectedRow, 0);
        try {
            claimService.createClaimRequest(itemId, currentUser.getId(), proof, itemService);
            showInfo("Claim submitted", "Your claim request has been submitted successfully.");
            claimProofField.setText("");
            refreshBrowseItems();
            refreshMyClaims();
        } catch (IllegalArgumentException ex) {
            showError("Claim failed", ex.getMessage());
        }
    }

    private void submitReport(boolean isLost,
                              String name,
                              String description,
                              String category,
                              String location,
                              String date,
                              String owner) {
        try {
            Item item = isLost
                    ? itemService.reportLostItem(name, description, category, location, date, owner, currentUser.getId())
                    : itemService.reportFoundItem(name, description, category, location, date, owner, currentUser.getId());
            showInfo("Report saved", "Item report submitted successfully (ID: " + item.getItemId() + ").");
            refreshBrowseItems();
        } catch (IllegalArgumentException ex) {
            showError("Report error", ex.getMessage());
        }
    }

    private void markItemReturned(JTable table) {
        int selectedRow = table.getSelectedRow();
        if (selectedRow < 0) {
            showError("Select item", "Select an item before marking it as returned.");
            return;
        }

        int itemId = (int) adminItemModel.getValueAt(selectedRow, 0);
        Item item = itemService.getItemById(itemId);
        if (item == null) {
            showError("Invalid item", "The selected item could not be found.");
            return;
        }
        item.setStatus(ItemStatus.RETURNED);
        itemService.saveItems();
        showInfo("Updated", "Item status marked as RETURNED.");
        refreshAdminItems();
    }

    private void deleteItem(JTable table) {
        int selectedRow = table.getSelectedRow();
        if (selectedRow < 0) {
            showError("Select item", "Select an item before deleting it.");
            return;
        }

        int itemId = (int) adminItemModel.getValueAt(selectedRow, 0);
        if (itemService.deleteItem(itemId)) {
            showInfo("Deleted", "Item report removed successfully.");
            refreshAdminItems();
        } else {
            showError("Delete failed", "The selected item could not be deleted.");
        }
    }

    private void processClaim(JTable table, boolean approve) {
        int selectedRow = table.getSelectedRow();
        if (selectedRow < 0) {
            showError("Select claim", "Select a claim request to process.");
            return;
        }

        int claimId = (int) adminClaimModel.getValueAt(selectedRow, 0);
        if (claimService.processClaim(claimId, approve, itemService)) {
            showInfo("Processed", "Claim request has been " + (approve ? "approved" : "rejected") + ".");
            refreshAdminClaims();
            refreshAdminItems();
        } else {
            showError("Unable to process", "This claim cannot be updated.");
        }
    }

    private void deleteUser(JTable table) {
        int selectedRow = table.getSelectedRow();
        if (selectedRow < 0) {
            showError("Select user", "Select a user from the table first.");
            return;
        }

        int userId = (int) adminUserModel.getValueAt(selectedRow, 0);
        if (authService.deleteUser(userId)) {
            authService.saveUsers();
            showInfo("Deleted", "User removed successfully.");
            refreshAdminUsers();
        } else {
            showError("Delete failed", "Unable to delete this user (admins cannot be removed). ");
        }
    }

    private void showError(String title, String message) {
        JOptionPane.showMessageDialog(frame, message, title, JOptionPane.ERROR_MESSAGE);
    }

    private void showInfo(String title, String message) {
        JOptionPane.showMessageDialog(frame, message, title, JOptionPane.INFORMATION_MESSAGE);
    }
}
