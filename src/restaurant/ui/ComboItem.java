package restaurant.ui;

/** An item for a combo box: shows text but remembers the database id. */
public class ComboItem {
    private int id;
    private String text;

    public ComboItem(int id, String text) {
        this.id = id;
        this.text = text;
    }

    public int getId() {
        return id;
    }

    @Override
    public String toString() {
        return text;
    }
}
