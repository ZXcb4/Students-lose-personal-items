public class LostItem {
    private int id;
    private String itemName;
    private String location;
    private String contact;
    private String status;

    public LostItem(int id, String itemName, String location, String contact, String status) {
        this.id = id;
        this.itemName = itemName;
        this.location = location;
        this.contact = contact;
        this.status = status;
    }

    public LostItem(String itemName, String location, String contact, String status) {
        this(0, itemName, location, contact, status);
    }

    public int getId() {
        return id;
    }

    public String getItemName() {
        return itemName;
    }

    public String getLocation() {
        return location;
    }

    public String getContact() {
        return contact;
    }

    public String getStatus() {
        return status;
    }
}