package com.chaselippel;

import com.google.gson.annotations.SerializedName;

import java.util.List;

public class Meal {
    @SerializedName("Name")
    private String name;

    @SerializedName("Stations")
    private List<Station> stations;

    public String getName() {
        return this.name;
    }

    public List<Station> getStations() {
        return this.stations;
    }

}
