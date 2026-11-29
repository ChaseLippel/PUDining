package com.chaselippel;

import com.google.gson.annotations.SerializedName;

import java.util.List;


public class Menu {

    @SerializedName("Meals")
    private List<Meal> meals;

    public List<Meal> getMeals() {
        return this.meals;
    }
}
