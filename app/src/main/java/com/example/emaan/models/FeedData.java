package com.example.emaan.models;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * Model class to hold the complete RSS feed data
 * Includes metadata (title, date) and list of exchange rates
 * Implements Serializable to survive configuration changes (rotation)
 */
public class FeedData implements Serializable {
    private static final long serialVersionUID = 1L;
    private String title;
    private String link;
    private String description;
    private Date pubDate;
    private List<ExchangeRate> exchangeRates;

    public FeedData() {
        this.exchangeRates = new ArrayList<>();
    }

    // Getters and Setters
    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getLink() {
        return link;
    }

    public void setLink(String link) {
        this.link = link;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Date getPubDate() {
        return pubDate;
    }

    public void setPubDate(Date pubDate) {
        this.pubDate = pubDate;
    }

    public List<ExchangeRate> getExchangeRates() {
        return exchangeRates;
    }

    public void setExchangeRates(List<ExchangeRate> exchangeRates) {
        this.exchangeRates = exchangeRates;
    }

    public void addExchangeRate(ExchangeRate rate) {
        this.exchangeRates.add(rate);
    }

    /**
     * Get main currencies (USD, EUR, JPY)
     */
    public List<ExchangeRate> getMainCurrencies() {
        List<ExchangeRate> mainCurrencies = new ArrayList<>();
        for (ExchangeRate rate : exchangeRates) {
            String code = rate.getCurrencyCode();
            if ("USD".equals(code) || "EUR".equals(code) || "JPY".equals(code)) {
                mainCurrencies.add(rate);
            }
        }
        return mainCurrencies;
    }

    /**
     * Search for currency by code or country name
     */
    public List<ExchangeRate> search(String query) {
        List<ExchangeRate> results = new ArrayList<>();
        String searchTerm = query.toLowerCase().trim();
        
        for (ExchangeRate rate : exchangeRates) {
            if (rate.getCurrencyCode().toLowerCase().contains(searchTerm) ||
                rate.getCountry().toLowerCase().contains(searchTerm) ||
                rate.getCurrencyName().toLowerCase().contains(searchTerm)) {
                results.add(rate);
            }
        }
        return results;
    }

    /**
     * Find exchange rate by currency code
     */
    public ExchangeRate findByCurrencyCode(String code) {
        for (ExchangeRate rate : exchangeRates) {
            if (rate.getCurrencyCode().equalsIgnoreCase(code)) {
                return rate;
            }
        }
        return null;
    }
}

