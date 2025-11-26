package com.example.emaan.models;

import java.io.Serializable;

/**
 * Model class to represent a currency exchange rate
 * Contains information about currency code, name, country, and exchange rate from GBP
 * Implements Serializable to survive configuration changes (rotation)
 */
public class ExchangeRate implements Serializable {
    private static final long serialVersionUID = 1L;
    private String currencyCode;      // e.g., "USD", "EUR"
    private String currencyName;      // e.g., "US Dollar"
    private String country;           // e.g., "United States"
    private double rate;              // Exchange rate from GBP
    private String description;       // Full description from RSS

    public ExchangeRate() {
    }

    public ExchangeRate(String currencyCode, String currencyName, String country, double rate) {
        this.currencyCode = currencyCode;
        this.currencyName = currencyName;
        this.country = country;
        this.rate = rate;
    }

    // Getters and Setters
    public String getCurrencyCode() {
        return currencyCode;
    }

    public void setCurrencyCode(String currencyCode) {
        this.currencyCode = currencyCode;
    }

    public String getCurrencyName() {
        return currencyName;
    }

    public void setCurrencyName(String currencyName) {
        this.currencyName = currencyName;
    }

    public String getCountry() {
        return country;
    }

    public void setCountry(String country) {
        this.country = country;
    }

    public double getRate() {
        return rate;
    }

    public void setRate(double rate) {
        this.rate = rate;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    /**
     * Determine color category based on exchange rate strength
     * @return color category (0: <1.0, 1: 1.0-5.0, 2: 5.0-10.0, 3: >10.0)
     */
    public int getColorCategory() {
        if (rate < 1.0) return 0;
        else if (rate < 5.0) return 1;
        else if (rate < 10.0) return 2;
        else return 3;
    }

    /**
     * Convert amount from GBP to this currency
     */
    public double convertFromGBP(double gbpAmount) {
        return gbpAmount * rate;
    }

    /**
     * Convert amount from this currency to GBP
     */
    public double convertToGBP(double foreignAmount) {
        return foreignAmount / rate;
    }

    @Override
    public String toString() {
        return String.format("%s (%s) - %s: %.4f", currencyCode, country, currencyName, rate);
    }
}

