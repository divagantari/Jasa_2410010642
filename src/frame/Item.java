package frame;

public class Item {

    public final String id;
    public final String label;
    public final String extra; 

    public Item(String id, String label) {
        this(id, label, "");
    }

    public Item(String id, String label, String extra) {
        this.id = id;
        this.label = label;
        this.extra = extra;
    }

    @Override
    public String toString() {
        return label;
    }
}
