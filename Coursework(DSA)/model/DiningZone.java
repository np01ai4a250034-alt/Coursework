package model;

/**
 * Represents a unique dining zone/area in the restaurant (e.g., Main Hall, Patio, VIP).
 */
public class DiningZone {
    private String name;
    private String description;

    public DiningZone(String name, String description) {
        this.name = name.trim();
        this.description = description.trim();
    }

    public String getName() { return name; }
    public void setName(String name) { this.name = name.trim(); }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description.trim(); }

    @Override
    public String toString() {
        return name;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (!(obj instanceof DiningZone)) return false;
        DiningZone other = (DiningZone) obj;
        return this.name.equalsIgnoreCase(other.name);
    }
}