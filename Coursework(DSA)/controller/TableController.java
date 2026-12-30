package controller;

import model.DiningZone;
import model.TableModel;
import model.TableRecord;
import view.TableView;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;

/**
 * Controller coordinating TableModel and TableView with full CRUD,
 * validation, and exception handling.
 */
public class TableController {
    private final TableModel model;
    private final TableView view;

    public TableController(TableModel model, TableView view) {
        this.model = model;
        this.view = view;
        bindEvents();
        refreshAll();
    }

    private void bindEvents() {
        view.btnAdd.addActionListener(e -> handleAdd());
        view.btnUpdate.addActionListener(e -> handleUpdate());
        view.btnDelete.addActionListener(e -> handleDelete());
        view.btnUndo.addActionListener(e -> handleUndo());
        view.btnClear.addActionListener(e -> view.clearForm());
        view.btnAddZone.addActionListener(e -> handleAddZone());

        view.manageTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && view.manageTable.getSelectedRow() != -1) {
                int row = view.manageTable.getSelectedRow();
                view.txtId.setText(view.manageTableModel.getValueAt(row, 0).toString());
                view.txtTableNo.setText(view.manageTableModel.getValueAt(row, 1).toString());
                String zoneName = view.manageTableModel.getValueAt(row, 2).toString();
                for (int i = 0; i < view.cmbZone.getItemCount(); i++) {
                    if (view.cmbZone.getItemAt(i).getName().equalsIgnoreCase(zoneName)) {
                        view.cmbZone.setSelectedIndex(i);
                        break;
                    }
                }
                view.txtCapacity.setText(view.manageTableModel.getValueAt(row, 3).toString());
                view.cmbStatus.setSelectedItem(view.manageTableModel.getValueAt(row, 4).toString());
                view.txtGuestName.setText(view.manageTableModel.getValueAt(row, 5).toString());
                view.txtDate.setText(view.manageTableModel.getValueAt(row, 6).toString());
                view.txtBill.setText(view.manageTableModel.getValueAt(row, 7).toString());
            }
        });
    }

    private void handleAdd() {
        TableRecord record = validateAndBuild(model.generateId(), -1);
        if (record == null) return;
        model.addTable(record);
        refreshAll();
        view.clearForm();
        view.showSuccess("Table " + record.getTableNumber() + " added successfully!");
    }

    private void handleUpdate() {
        String idText = view.txtId.getText().trim();
        if (idText.isEmpty()) {
            view.showError("Select a table row from the list before updating.");
            return;
        }
        try {
            int id = Integer.parseInt(idText);
            TableRecord updated = validateAndBuild(id, id);
            if (updated == null) return;
            if (model.updateTable(updated)) {
                refreshAll();
                view.clearForm();
                view.showSuccess("Table " + updated.getTableNumber() + " updated!");
            } else {
                view.showError("Table record not found.");
            }
        } catch (NumberFormatException ex) {
            view.showError("Invalid Record ID format.");
        }
    }

    private void handleDelete() {
        String idText = view.txtId.getText().trim();
        if (idText.isEmpty()) {
            view.showError("Select a table row from the list to delete.");
            return;
        }
        try {
            int id = Integer.parseInt(idText);
            if (model.deleteTable(id)) {
                refreshAll();
                view.clearForm();
                view.showSuccess("Table deleted. Click 'Undo Delete' to restore if needed.");
            } else {
                view.showError("Table not found.");
            }
        } catch (NumberFormatException ex) {
            view.showError("Invalid Record ID format.");
        }
    }

    private void handleUndo() {
        TableRecord restored = model.undoLastDelete();
        if (restored != null) {
            refreshAll();
            view.showSuccess("Restored Table " + restored.getTableNumber() + "!");
        } else {
            view.showError("No deleted tables available to undo.");
        }
    }

    private void handleAddZone() {
        String name = view.txtZoneName.getText().trim();
        String desc = view.txtZoneDesc.getText().trim();
        if (name.isEmpty()) {
            view.showError("Zone name cannot be empty.");
            return;
        }
        if (model.addZone(new DiningZone(name, desc.isEmpty() ? "Custom dining area" : desc))) {
            view.txtZoneName.setText("");
            view.txtZoneDesc.setText("");
            view.refreshZones(model.getZones());
            view.showSuccess("Dining zone '" + name + "' added!");
        } else {
            view.showError("Duplicate zone! '" + name + "' already exists.");
        }
    }

    private TableRecord validateAndBuild(int id, int excludeId) {
        String tableNo = view.txtTableNo.getText().trim();
        if (tableNo.isEmpty()) {
            view.showError("Table Number cannot be empty (e.g., T-07).");
            return null;
        }
        if (model.tableNumberExists(tableNo, excludeId)) {
            view.showError("Table Number '" + tableNo + "' already exists. Please use a unique number.");
            return null;
        }

        DiningZone zone = (DiningZone) view.cmbZone.getSelectedItem();
        if (zone == null) {
            view.showError("Please select a valid Dining Zone.");
            return null;
        }

        int capacity;
        try {
            capacity = Integer.parseInt(view.txtCapacity.getText().trim());
            if (capacity <= 0 || capacity > 30) {
                view.showError("Seat capacity must be a positive number between 1 and 30.");
                return null;
            }
        } catch (NumberFormatException ex) {
            view.showError("Invalid Capacity! Enter a whole number (e.g., 2, 4, 6).");
            return null;
        }

        String status = view.cmbStatus.getSelectedItem().toString();
        String guest = view.txtGuestName.getText().trim();
        if (status.equalsIgnoreCase("Available")) {
            guest = "—";
        } else if (guest.isEmpty()) {
            view.showError("Guest Name is required when status is Occupied or Reserved.");
            return null;
        }

        LocalDate date;
        try {
            date = LocalDate.parse(view.txtDate.getText().trim());
            if (date.isBefore(LocalDate.of(2020, 1, 1)) || date.isAfter(LocalDate.of(2040, 12, 31))) {
                view.showError("Reservation date must be between 2020 and 2040.");
                return null;
            }
        } catch (DateTimeParseException ex) {
            view.showError("Invalid Date! Use YYYY-MM-DD format (e.g., 2026-12-27).");
            return null;
        }

        double bill;
        try {
            bill = Double.parseDouble(view.txtBill.getText().trim());
            if (bill < 0) {
                view.showError("Estimated bill cannot be negative.");
                return null;
            }
        } catch (NumberFormatException ex) {
            view.showError("Invalid Bill amount! Enter a valid number (e.g., 1500.00).");
            return null;
        }

        return new TableRecord(id, tableNo, zone, capacity, status, guest, date, bill);
    }

    private void refreshAll() {
        view.refreshTables(model.getAllTables());
        view.refreshZones(model.getZones());
        view.refreshRecentQueue(model.getRecentQueue());
        view.refreshKpis(
                model.getTotalTables(),
                model.getAvailableCount(),
                model.getOccupiedOrReservedCount(),
                model.getTotalSeatCapacity(),
                model.getTotalEstimatedRevenue()
        );
    }
}