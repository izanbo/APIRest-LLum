package com.example.apirest.electricity;

/**
 * Domain model for a single hourly electricity price stored in SQLite and displayed in the UI.
 */
public class HourlyPrice {
    private final String date;
    private final String hour;
    private final double pcbMwh;
    private final double cymMwh;

    public HourlyPrice(String date, String hour, double pcbMwh, double cymMwh) {
        this.date = date;
        this.hour = hour;
        this.pcbMwh = pcbMwh;
        this.cymMwh = cymMwh;
    }

    public String getDate() {
        return date;
    }

    public String getHour() {
        return hour;
    }

    public double getPcbMwh() {
        return pcbMwh;
    }

    public double getCymMwh() {
        return cymMwh;
    }

    public double getPcbKwh() {
        return pcbMwh / 1000.0;
    }
}
