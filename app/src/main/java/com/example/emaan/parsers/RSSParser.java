package com.example.emaan.parsers;

import android.util.Log;

import com.example.emaan.models.ExchangeRate;
import com.example.emaan.models.FeedData;

import org.xmlpull.v1.XmlPullParser;
import org.xmlpull.v1.XmlPullParserException;
import org.xmlpull.v1.XmlPullParserFactory;

import java.io.IOException;
import java.io.StringReader;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * RSS Feed Parser using XmlPullParser
 * Parses the FX Exchange RSS feed and extracts currency exchange rates
 */
public class RSSParser {
    private static final String TAG = "RSSParser";
    
    // XML tags to parse
    private static final String TAG_CHANNEL = "channel";
    private static final String TAG_TITLE = "title";
    private static final String TAG_LINK = "link";
    private static final String TAG_DESCRIPTION = "description";
    private static final String TAG_PUB_DATE = "pubDate";
    private static final String TAG_ITEM = "item";

    /**
     * Parse the RSS XML string and return FeedData object
     */
    public static FeedData parse(String xmlData) {
        FeedData feedData = new FeedData();
        
        try {
            XmlPullParserFactory factory = XmlPullParserFactory.newInstance();
            factory.setNamespaceAware(true);
            XmlPullParser parser = factory.newPullParser();
            parser.setInput(new StringReader(xmlData));

            int eventType = parser.getEventType();
            boolean inChannel = false;
            boolean inItem = false;
            String currentTag = "";
            
            // Temporary variables for building ExchangeRate objects
            String itemTitle = "";
            String itemDescription = "";
            String itemLink = "";

            while (eventType != XmlPullParser.END_DOCUMENT) {
                String tagName = parser.getName();

                switch (eventType) {
                    case XmlPullParser.START_TAG:
                        currentTag = tagName;
                        
                        if (TAG_CHANNEL.equalsIgnoreCase(tagName)) {
                            inChannel = true;
                        } else if (TAG_ITEM.equalsIgnoreCase(tagName)) {
                            inItem = true;
                            // Reset item variables
                            itemTitle = "";
                            itemDescription = "";
                            itemLink = "";
                        }
                        break;

                    case XmlPullParser.TEXT:
                        String text = parser.getText().trim();
                        
                        if (inItem) {
                            // Parse item (currency) data
                            if (TAG_TITLE.equalsIgnoreCase(currentTag)) {
                                itemTitle = text;
                            } else if (TAG_DESCRIPTION.equalsIgnoreCase(currentTag)) {
                                itemDescription = text;
                            } else if (TAG_LINK.equalsIgnoreCase(currentTag)) {
                                itemLink = text;
                            }
                        } else if (inChannel) {
                            // Parse channel (feed metadata) data
                            if (TAG_TITLE.equalsIgnoreCase(currentTag)) {
                                feedData.setTitle(text);
                            } else if (TAG_DESCRIPTION.equalsIgnoreCase(currentTag)) {
                                feedData.setDescription(text);
                            } else if (TAG_LINK.equalsIgnoreCase(currentTag)) {
                                feedData.setLink(text);
                            } else if (TAG_PUB_DATE.equalsIgnoreCase(currentTag)) {
                                feedData.setPubDate(parseDate(text));
                            }
                        }
                        break;

                    case XmlPullParser.END_TAG:
                        if (TAG_ITEM.equalsIgnoreCase(tagName) && inItem) {
                            // Process completed item
                            ExchangeRate rate = parseExchangeRate(itemTitle, itemDescription);
                            if (rate != null) {
                                feedData.addExchangeRate(rate);
                                Log.d(TAG, "Parsed rate: " + rate.toString());
                            }
                            inItem = false;
                        } else if (TAG_CHANNEL.equalsIgnoreCase(tagName)) {
                            inChannel = false;
                        }
                        currentTag = "";
                        break;
                }
                
                eventType = parser.next();
            }

            Log.d(TAG, "Parsing complete. Found " + feedData.getExchangeRates().size() + " exchange rates");

        } catch (XmlPullParserException e) {
            Log.e(TAG, "XML Pull Parser Exception: " + e.getMessage());
            e.printStackTrace();
        } catch (IOException e) {
            Log.e(TAG, "IO Exception: " + e.getMessage());
            e.printStackTrace();
        }

        return feedData;
    }

    /**
     * Parse exchange rate from title and description
     * Title format: "British Pound Sterling(GBP)/United Arab Emirates Dirham(AED)"
     * Description format: "1 British Pound Sterling = 4.8102 United Arab Emirates Dirham"
     */
    private static ExchangeRate parseExchangeRate(String title, String description) {
        try {
            // Extract currency code and name from title
            // Format: "British Pound Sterling(GBP)/United Arab Emirates Dirham(AED)"
            String[] parts = title.split("/");
            if (parts.length < 2) {
                Log.w(TAG, "Invalid title format: " + title);
                return null;
            }

            // Extract target currency (after the "/")
            String targetPart = parts[1].trim();
            
            // Extract currency name and code
            // Pattern: "Currency Name(CODE)"
            Pattern codePattern = Pattern.compile("([^(]+)\\(([A-Z]{3})\\)");
            Matcher codeMatcher = codePattern.matcher(targetPart);
            
            String currencyName = "";
            String currencyCode = "";
            
            if (codeMatcher.find()) {
                currencyName = codeMatcher.group(1).trim();
                currencyCode = codeMatcher.group(2).trim();
            } else {
                Log.w(TAG, "Could not extract currency info from: " + targetPart);
                return null;
            }

            // Extract rate from description
            // Format: "1 British Pound Sterling = 4.8102 United Arab Emirates Dirham"
            Pattern ratePattern = Pattern.compile("=\\s*([0-9.]+)");
            Matcher rateMatcher = ratePattern.matcher(description);
            
            double rate = 0.0;
            if (rateMatcher.find()) {
                rate = Double.parseDouble(rateMatcher.group(1));
            } else {
                Log.w(TAG, "Could not extract rate from: " + description);
                return null;
            }

            // Use currency name as both country and currency name
            // (The feed doesn't separate country from currency name)
            ExchangeRate exchangeRate = new ExchangeRate();
            exchangeRate.setCurrencyCode(currencyCode);
            exchangeRate.setCurrencyName(currencyName);
            exchangeRate.setCountry(currencyName); // Using currency name as country
            exchangeRate.setRate(rate);
            exchangeRate.setDescription(description);

            return exchangeRate;

        } catch (Exception e) {
            Log.e(TAG, "Error parsing exchange rate: " + e.getMessage());
            e.printStackTrace();
            return null;
        }
    }

    /**
     * Parse date string to Date object
     */
    private static Date parseDate(String dateString) {
        try {
            // RSS date format: "Wed, 23 Nov 2025 12:00:00 +0000"
            SimpleDateFormat format = new SimpleDateFormat("EEE, dd MMM yyyy HH:mm:ss Z", Locale.ENGLISH);
            return format.parse(dateString);
        } catch (ParseException e) {
            Log.e(TAG, "Date parse error: " + e.getMessage());
            return new Date(); // Return current date as fallback
        }
    }
}

