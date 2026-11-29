package com.chaselippel;

import com.google.gson.annotations.SerializedName;

public class Item {
    @SerializedName("Name")
    private String name;


    public String getName() {
        return this.name;
    }
}
