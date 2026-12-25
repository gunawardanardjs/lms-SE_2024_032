package lms.ui;

import lms.exception.ItemNotAvailableException;
import lms.exception.MemberNotFoundException;
import lms.model.*;
import lms.service.Library;
import lms.service.LibraryController;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class  MainFrame extends JFrame {

    private final LibraryController libraryController;
    private final DefaultTableModel tableModel;
    private final JTable table;

    private final JTextField idField = new JTextField(12);
    private final JTextField titleField = new JTextField(12);
    private final JTextField detailField = new JTextField(12);
    private final JComboBox<String> typeBox = new JComboBox<>(new String[]{"Book", "DVD", "Magazine"});
    private final JComboBox<String> memberBox = new JComboBox<>();

    private final JButton addButton = new JButton("Add Item");
    private final JButton borrowButton = new JButton("Borrow");
    private final JButton returnButton = new JButton("Return");

    private final JLabel statusLabel = new JLabel(" Ready");

    public MainFrame(LibraryController libraryController) {
        super("Library Management System");
        this.libraryController = libraryController;

        // ---- table (CENTER) ----
        String[] columns = {"ID", "Title", "Type", "Detail", "Status"};
        tableModel = new DefaultTableModel(columns, 0){
            public boolean isCellEditable(int row, int col) {
                return false;
            }
        };
        table = new JTable(tableModel);
        table.setRowHeight(24);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getColumnModel().getColumn(1).setPreferredWidth(200);
        table.getColumnModel().getColumn(3).setPreferredWidth(140);
        table.getColumnModel().getColumn(4).setPreferredWidth(190);

        // ---- form (WEST) ----
        JPanel form = new JPanel(new GridLayout(0, 2, 6, 8));
        form.setBorder(BorderFactory.createTitledBorder("New item"));
        form.add(new JLabel("Type:"));    form.add(typeBox);
        form.add(new JLabel("ID:"));      form.add(idField);
        form.add(new JLabel("Title:"));   form.add(titleField);
        form.add(new JLabel("Detail:"));  form.add(detailField);
        form.add(new JLabel(""));         form.add(addButton);
        JPanel west = new JPanel(new BorderLayout());
        west.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 4));
        west.add(form, BorderLayout.NORTH);

        // ---- title (NORTH) ----
        JLabel heading = new JLabel("Library Management System", SwingConstants.CENTER);
        heading.setFont(heading.getFont().deriveFont(Font.BOLD, 20f));
        heading.setBorder(BorderFactory.createEmptyBorder(10, 0, 6, 0));

        // ---- buttons + status (SOUTH) ----
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 6));
        buttons.add(new JLabel("Member:"));
        buttons.add(memberBox);
        buttons.add(borrowButton);
        buttons.add(returnButton);
        JPanel south = new JPanel(new BorderLayout());
        south.add(statusLabel, BorderLayout.WEST);
        south.add(buttons, BorderLayout.EAST);

        // ---- assemble ----
        setLayout(new BorderLayout());
        add(heading, BorderLayout.NORTH);
        add(west, BorderLayout.WEST);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(south, BorderLayout.SOUTH);

        wireButtons();

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(820, 460);
        setLocationRelativeTo(null);

        loadMembers();
        refreshTable();
    }

    private void wireButtons(){
        addButton.addActionListener(e -> onAdd());
        borrowButton.addActionListener(e -> onBorrow());
        returnButton.addActionListener(e -> onReturn());
    }

    private void onAdd(){
        try{
            libraryController.addItem((String) typeBox.getSelectedItem(), idField.getText().trim(), titleField.getText(),detailField.getText());
            setStatus("Added " + titleField.getText().trim());
            idField.setText("");
            titleField.setText("");
            detailField.setText("");
            refreshTable();
        }catch(IllegalArgumentException e){
            showError("Cannot add item", e.getMessage());
        }
    }

    private void onBorrow(){
        String itemId = selectedItemId();
        if(itemId == null){
            return;
        }
        String memberId = ((String) memberBox.getSelectedItem()).split(" - ")[0];
        try{
            libraryController.borrow(itemId, memberId);
            setStatus(itemId + " borrowed by " + memberId);
            refreshTable();
        }catch (ItemNotAvailableException e){
            showError("Cannot borrow", e.getMessage());
        }catch (MemberNotFoundException e){
            showError("Cannot borrow", e.getMessage());
        }
    }

    private void onReturn(){
        String itemId = selectedItemId();
        if(itemId == null){
            return;
        }
        try{
            libraryController.giveBack(itemId);
            setStatus(itemId + " returned");
            refreshTable();
        }catch (ItemNotAvailableException e){
            showError("Cannot return", e.getMessage());
        }
    }

    private void setStatus(String text){
        statusLabel.setText(" " + text);
    }

    private void showError(String text, String messsage){
        JOptionPane.showMessageDialog(this, messsage, text, JOptionPane.WARNING_MESSAGE);
        setStatus(text + ": " + messsage);
    }

    private String selectedItemId(){
        int row = table.getSelectedRow();
        if(row < 0){
            JOptionPane.showMessageDialog(this, "Select a row in the table", "Nothing selected", JOptionPane.INFORMATION_MESSAGE);
            return null;
        }
        return (String) tableModel.getValueAt(row, 0);
    }

    private void refreshTable() {
        tableModel.setRowCount(0);
        for (LibraryItem item : libraryController.getitems()) {
            tableModel.addRow(new Object[]{
                    item.getId(), item.getTitle(), item.getClass().getSimpleName(),
                    detailOf(item), item.isBorrowed() ? "On loan : " + item.getBorrower().getName() : "Available"});
        }
    }

    private void loadMembers() {
        memberBox.removeAllItems();
        for (Member m : libraryController.getiMembers()) {
            memberBox.addItem(m.getMemberId() + " - " + m.getName());
        }
    }

    private String detailOf(LibraryItem item) {
        if (item instanceof Book b) return b.getAuthor();
        if (item instanceof DVD d) return d.getDurationMinutes() + " min";
        if (item instanceof Magazine m) return "Issue " + m.getIssueNumber();
        return "";
    }
}