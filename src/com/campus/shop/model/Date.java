// Lab 3 - Task 1: move this file to src/com/campus/shop/model/
// Our own simple date class. Java also has a class called Date (java.util.Date).
package com.campus.shop.model;

public class Date {
    int day;
    int month;
    int year;

    public Date(int day, int month, int year) {
        this.day = day;
        this.month = month;
        this.year = year;
    }

    public String toString() {
        return day + "/" + month + "/" + year;
    }
}
