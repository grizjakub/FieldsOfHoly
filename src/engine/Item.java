package engine;

public class Item {
    public final String id;
    public final String name;
    public final String category;    // "weapon" or "tome"
    public final String type;        // Melee, Ranged, Spell, Passive...
    public final String description;
    public final String stat;        // passive tomes only, else null

    public Item(String id, String name, String category,
                String type, String description, String stat) {
        this.id          = id;
        this.name        = name;
        this.category    = category;
        this.type        = type;
        this.description = description;
        this.stat        = stat;
    }

    @Override public String toString() { return name + " (" + category + "/" + type + ")"; }
}