package com.chaselippel;

import com.google.gson.annotations.SerializedName;
import java.util.List;

public class Station {
    @SerializedName("Name")
    private String name;

    @SerializedName("Items")
    private List<Item> items;

    public String getName() {
        return this.name;
    }

    public List<Item> getItems() {
        return this.items;
    }
}
