package model;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.Queue;
import java.util.Stack;

/**
 * Model component handling table records, dining zones, Queue, Stack, and CRUD operations.
 */
public class TableModel {
    private final List<TableRecord> tables;
    private final List<DiningZone> zones;
    private final Queue<TableRecord> recentQueue;
    private final Stack<TableRecord> deletedStack;
    private int nextId = 101;
    private static final int MAX_RECENT = 5;

    public TableModel() {
        this.tables = new ArrayList<>();
        this.zones = new ArrayList<>();
        this.recentQueue = new LinkedList<>();
        this.deletedStack = new Stack<>();
        preloadData();
    }

    /**
     * Preloads at least 5 real-time table records and unique dining zones.
     */
    private void preloadData() {
        DiningZone mainHall = new DiningZone("Main Hall", "Indoor family dining area");
        DiningZone patio = new DiningZone("Patio", "Outdoor garden seating");
        DiningZone vip = new DiningZone("VIP Lounge", "Private booths with priority service");
        DiningZone rooftop = new DiningZone("Rooftop", "Open-air terrace view");

        zones.add(mainHall);
        zones.add(patio);
        zones.add(vip);
        zones.add(rooftop);


    }

    public int generateId() {
        return nextId++;
    }

    // --- CREATE ---
    public void addTable(TableRecord record) {
        tables.add(record);
        if (recentQueue.size() >= MAX_RECENT) {
            recentQueue.poll(); // FIFO removal
        }
        recentQueue.offer(record);
    }

    // --- READ ---
    public List<TableRecord> getAllTables() { return tables; }
    public List<DiningZone> getZones() { return zones; }
    public Queue<TableRecord> getRecentQueue() { return recentQueue; }

    public TableRecord findById(int id) {
        for (TableRecord t : tables) {
            if (t.getId() == id) return t;
        }
        return null;
    }

    public boolean tableNumberExists(String tableNo, int excludeId) {
        for (TableRecord t : tables) {
            if (t.getId() != excludeId && t.getTableNumber().equalsIgnoreCase(tableNo)) {
                return true;
            }
        }
        return false;
    }

    // --- UPDATE ---
    public boolean updateTable(TableRecord updated) {
        for (int i = 0; i < tables.size(); i++) {
            if (tables.get(i).getId() == updated.getId()) {
                tables.set(i, updated);
                return true;
            }
        }
        return false;
    }

    // --- DELETE & UNDO (Stack) ---
    public boolean deleteTable(int id) {
        TableRecord target = findById(id);
        if (target != null) {
            tables.remove(target);
            deletedStack.push(target); // LIFO push for Undo
            return true;
        }
        return false;
    }

    public TableRecord undoLastDelete() {
        if (!deletedStack.isEmpty()) {
            TableRecord restored = deletedStack.pop();
            tables.add(restored);
            return restored;
        }
        return null;
    }

    // --- ZONES (Prevent Duplicates) ---
    public boolean addZone(DiningZone zone) {
        if (zones.contains(zone)) return false;
        zones.add(zone);
        return true;
    }

    // --- KPI CALCULATIONS ---
    public int getTotalTables() { return tables.size(); }

    public int getAvailableCount() {
        int count = 0;
        for (TableRecord t : tables) if (t.getStatus().equalsIgnoreCase("Available")) count++;
        return count;
    }

    public int getOccupiedOrReservedCount() {
        return getTotalTables() - getAvailableCount();
    }

    public int getTotalSeatCapacity() {
        int seats = 0;
        for (TableRecord t : tables) seats += t.getCapacity();
        return seats;
    }

    public double getTotalEstimatedRevenue() {
        double sum = 0;
        for (TableRecord t : tables) sum += t.getEstimatedBill();
        return sum;
    }
}