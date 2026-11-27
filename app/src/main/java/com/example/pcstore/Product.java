package com.example.pcstore;

public class Product {

    public int id;
    public String name;
    public String category;
    public int price;
    public int quantity;

    public Product(int id, String name, String category,
                   int price, int quantity) {

        this.id = id;
        this.name = name;
        this.category = category;
        this.price = price;
        this.quantity = quantity;
    }
}