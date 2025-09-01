
package com.mbyn.chamedoon;

public class TodoItem {
    private String itemId;
    private String itemText;
    private boolean checked;


    public TodoItem() {}

    public TodoItem(String itemId, String itemText) {
        this.itemId = itemId;
        this.itemText = itemText;
        this.checked = false;
    }


    public String getItemId() { return itemId; }
    public void setItemId(String itemId) { this.itemId = itemId; }

    public String getItemText() { return itemText; }
    public void setItemText(String itemText) { this.itemText = itemText; }

    public boolean isChecked() { return checked; }
    public void setChecked(boolean checked) { this.checked = checked; }
}