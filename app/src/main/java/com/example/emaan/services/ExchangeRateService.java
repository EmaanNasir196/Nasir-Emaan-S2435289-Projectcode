package com.example.emaan.services;

import android.util.Log;

import com.example.emaan.models.FeedData;
import com.example.emaan.parsers.RSSParser;

import java.io.BufferedReader;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.zip.GZIPInputStream;

/**
 * Optimized service for fetching exchange rate data
 * Features:
 * - HTTP compression support (gzip)
 * - Proper timeout configuration
 * - Efficient data reading
 * - Better error handling
 */
public class ExchangeRateService {
    private static final String TAG = "ExchangeRateService";
    private static final String RSS_URL = "https://www.fx-exchange.com/gbp/rss.xml";
    
    // Optimized timeouts for faster response
    private static final int CONNECT_TIMEOUT = 3000; // 3 seconds (reduced from 5)
    private static final int READ_TIMEOUT = 5000;    // 5 seconds (reduced from 8)
    
    // Cache for the last successful response
    private static String cachedResponse = null;
    private static long lastFetchTime = 0;
    private static final long CACHE_DURATION = 30000; // 30 seconds cache (reduced from 1 min for fresher data)

    /**
     * Fetch exchange rates with caching and compression support
     * @return FeedData object containing parsed exchange rates, or null on error
     */
    public static FeedData fetchExchangeRates() {
        // Check cache first (1 minute cache to reduce unnecessary API calls)
        long currentTime = System.currentTimeMillis();
        if (cachedResponse != null && (currentTime - lastFetchTime) < CACHE_DURATION) {
            Log.d(TAG, "Returning cached data (age: " + (currentTime - lastFetchTime) + "ms)");
            return RSSParser.parse(cachedResponse);
        }

        HttpURLConnection connection = null;
        try {
            Log.d(TAG, "Fetching data from: " + RSS_URL);
            long startTime = System.currentTimeMillis();
            
            URL url = new URL(RSS_URL);
            connection = (HttpURLConnection) url.openConnection();
            
            // Configure connection for better performance
            connection.setRequestMethod("GET");
            connection.setConnectTimeout(CONNECT_TIMEOUT);
            connection.setReadTimeout(READ_TIMEOUT);
            connection.setUseCaches(true);
            
            // Request compressed response (can reduce size by 70-80%)
            connection.setRequestProperty("Accept-Encoding", "gzip, deflate");
            connection.setRequestProperty("User-Agent", "CurrencyExchangeApp/1.0");
            connection.setRequestProperty("Connection", "keep-alive");
            
            // Connect and check response code
            int responseCode = connection.getResponseCode();
            Log.d(TAG, "Response code: " + responseCode);
            
            if (responseCode != HttpURLConnection.HTTP_OK) {
                Log.e(TAG, "HTTP error: " + responseCode + " - " + connection.getResponseMessage());
                // Return cached data if available, even if expired
                if (cachedResponse != null) {
                    Log.d(TAG, "Returning stale cached data due to HTTP error");
                    return RSSParser.parse(cachedResponse);
                }
                return null;
            }
            
            // Read response efficiently
            InputStream inputStream = connection.getInputStream();
            
            // Check if response is gzip compressed
            String encoding = connection.getContentEncoding();
            if (encoding != null && encoding.equalsIgnoreCase("gzip")) {
                Log.d(TAG, "Response is gzip compressed");
                inputStream = new GZIPInputStream(inputStream);
            }
            
            // Read data efficiently using byte buffer (faster than line-by-line)
            String result = readStream(inputStream);
            inputStream.close();
            
            long fetchTime = System.currentTimeMillis() - startTime;
            Log.d(TAG, "Data fetched successfully in " + fetchTime + "ms. Size: " + result.length() + " bytes");
            
            // Clean up XML
            int startIndex = result.indexOf("<?");
            if (startIndex > 0) {
                result = result.substring(startIndex);
            }
            
            int endIndex = result.indexOf("</rss>");
            if (endIndex > 0) {
                result = result.substring(0, endIndex + 6);
            }
            
            // Cache the response
            cachedResponse = result;
            lastFetchTime = currentTime;
            
            // Parse and return
            FeedData feedData = RSSParser.parse(result);
            Log.d(TAG, "Parsed " + (feedData != null ? feedData.getExchangeRates().size() : 0) + " exchange rates");
            
            return feedData;
            
        } catch (IOException e) {
            Log.e(TAG, "Error fetching data: " + e.getMessage(), e);
            
            // Return cached data if available, even if expired
            if (cachedResponse != null) {
                Log.d(TAG, "Returning stale cached data due to network error");
                return RSSParser.parse(cachedResponse);
            }
            
            return null;
        } finally {
            if (connection != null) {
                connection.disconnect();
            }
        }
    }
    
    /**
     * Efficiently read entire stream into a String
     * Much faster than reading line by line
     */
    private static String readStream(InputStream inputStream) throws IOException {
        ByteArrayOutputStream result = new ByteArrayOutputStream();
        byte[] buffer = new byte[8192]; // 8KB buffer
        int length;
        
        while ((length = inputStream.read(buffer)) != -1) {
            result.write(buffer, 0, length);
        }
        
        return result.toString("UTF-8");
    }
    
    /**
     * Clear the cache to force a fresh fetch on next request
     */
    public static void clearCache() {
        cachedResponse = null;
        lastFetchTime = 0;
        Log.d(TAG, "Cache cleared");
    }
    
    /**
     * Check if cached data is available
     */
    public static boolean hasCachedData() {
        return cachedResponse != null;
    }
}

