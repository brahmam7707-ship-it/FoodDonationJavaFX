package com.fooddonation;
public record FoodDonation(String donor, String food, int quantity, String unit, String expiry, String status) {
    public String toString() { return food + " — " + quantity + " " + unit + " — expires " + expiry + " — " + status + " (" + donor + ")"; }
}
