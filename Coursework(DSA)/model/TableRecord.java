package model;

import java.time.LocalDate;

/**
 * Represents a single restaurant table record and its reservation/billing details.
 */
public class TableRecord {
    private int id;
    private String tableNumber;
    private DiningZone zone;
    private int capacity;
    private String status; // Available, Occupied, Reserved
    private String guestName;
    private LocalDate reservationDate;
    private double estimatedBill;

    public TableRecord(int id, String tableNumber, DiningZone zone, int capacity,
                       String status, String guestName, LocalDate reservationDate, double estimatedBill) {
        this.id = id;
        this.tableNumber = tableNumber;
        this.zone = zone;
        this.capacity = capacity;
        this.status = status;
        this.guestName = guestName;
        this.reservationDate = reservationDate;
        this.estimatedBill = estimatedBill;
    }

    // Getters & Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getTableNumber() { return tableNumber; }
    public void setTableNumber(String tableNumber) { this.tableNumber = tableNumber; }

    public DiningZone getZone() { return zone; }
    public void setZone(DiningZone zone) { this.zone = zone; }

    public int getCapacity() { return capacity; }
    public void setCapacity(int capacity) { this.capacity = capacity; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getGuestName() { return guestName; }
    public void setGuestName(String guestName) { this.guestName = guestName; }

    public LocalDate getReservationDate() { return reservationDate; }
    public void setReservationDate(LocalDate reservationDate) { this.reservationDate = reservationDate; }

    public double getEstimatedBill() { return estimatedBill; }
    public void setEstimatedBill(double estimatedBill) { this.estimatedBill = estimatedBill; }
}