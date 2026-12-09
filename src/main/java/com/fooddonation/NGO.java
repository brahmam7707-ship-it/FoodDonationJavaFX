package com.fooddonation;
public record NGO(String name, String phone, String address, String need) {
    public String toString() { return name + " | " + phone + " | " + address + " | Need: " + need; }
}
