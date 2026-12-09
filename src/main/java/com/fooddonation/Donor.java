package com.fooddonation;
public record Donor(String name, String phone, String address) {
    public String toString() { return name + " | " + phone + " | " + address; }
}
