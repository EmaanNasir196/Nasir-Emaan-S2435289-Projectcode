package com.example.emaan;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.FragmentActivity;
import android.widget.Toast;

import com.example.emaan.models.ExchangeRate;
import com.example.emaan.utils.CountryFlags;
import com.example.emaan.utils.CurrencyLocations;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.MarkerOptions;

import java.util.List;

/**
 * Maps Activity to show currency locations on Google Maps
 * Displays markers for selected currencies with their exchange rates
 * 
 * Configuration:
 * 1. Get API key from: https://console.cloud.google.com/
 * 2. Add to AndroidManifest.xml meta-data section
 * 3. Enable Maps SDK for Android
 */
public class MapsActivity extends FragmentActivity implements OnMapReadyCallback {

    private GoogleMap mMap;
    private ExchangeRate selectedCurrency;
    private List<ExchangeRate> allCurrencies;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_maps);

        // Get currency data from intent
        String currencyCode = getIntent().getStringExtra("CURRENCY_CODE");
        double rate = getIntent().getDoubleExtra("CURRENCY_RATE", 0.0);
        String currencyName = getIntent().getStringExtra("CURRENCY_NAME");
        String country = getIntent().getStringExtra("COUNTRY");
        
        if (currencyCode != null) {
            selectedCurrency = new ExchangeRate();
            selectedCurrency.setCurrencyCode(currencyCode);
            selectedCurrency.setRate(rate);
            selectedCurrency.setCurrencyName(currencyName);
            selectedCurrency.setCountry(country);
        }

        // Initialize map
        SupportMapFragment mapFragment = (SupportMapFragment) getSupportFragmentManager()
                .findFragmentById(R.id.map);
        if (mapFragment != null) {
            mapFragment.getMapAsync(this);
        }
    }

    @Override
    public void onMapReady(GoogleMap googleMap) {
        mMap = googleMap;

        try {
            // Enable zoom controls
            mMap.getUiSettings().setZoomControlsEnabled(true);
            mMap.getUiSettings().setZoomGesturesEnabled(true);
            mMap.getUiSettings().setScrollGesturesEnabled(true);

            if (selectedCurrency != null) {
                // Show specific currency location
                showCurrencyOnMap(selectedCurrency);
            } else {
                // Show main currencies (GBP, USD, EUR, JPY)
                showMainCurrencies();
            }

            Toast.makeText(this, 
                    "Tap markers to see currency details", 
                    Toast.LENGTH_LONG).show();

        } catch (Exception e) {
            Toast.makeText(this, 
                    "Error loading map: " + e.getMessage(), 
                    Toast.LENGTH_SHORT).show();
        }
    }

    /**
     * Display a specific currency on the map
     */
    private void showCurrencyOnMap(ExchangeRate currency) {
        CurrencyLocations.Location location = 
                CurrencyLocations.getLocationForCurrency(currency.getCurrencyCode());

        if (location != null) {
            LatLng position = new LatLng(location.latitude, location.longitude);
            String flag = CountryFlags.getFlagForCurrency(currency.getCurrencyCode());
            
            // Add marker
            mMap.addMarker(new MarkerOptions()
                    .position(position)
                    .title(flag + " " + currency.getCurrencyCode() + " - " + currency.getCountry())
                    .snippet(String.format("1 GBP = %.4f %s\nLocation: %s", 
                            currency.getRate(), 
                            currency.getCurrencyCode(),
                            location.cityName)));

            // Move camera to location
            mMap.animateCamera(CameraUpdateFactory.newLatLngZoom(position, 5f));
        } else {
            Toast.makeText(this, 
                    "Location not available for " + currency.getCurrencyCode(), 
                    Toast.LENGTH_SHORT).show();
            
            // Default to London (GBP)
            LatLng london = new LatLng(51.5074, -0.1278);
            mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(london, 3f));
        }
    }

    /**
     * Display main currencies (GBP, USD, EUR, JPY) on the map
     */
    private void showMainCurrencies() {
        // GBP - London
        CurrencyLocations.Location gbpLoc = CurrencyLocations.getLocationForCurrency("GBP");
        if (gbpLoc != null) {
            mMap.addMarker(new MarkerOptions()
                    .position(new LatLng(gbpLoc.latitude, gbpLoc.longitude))
                    .title("GBP - British Pound")
                    .snippet(gbpLoc.cityName));
        }

        // USD - Washington DC
        CurrencyLocations.Location usdLoc = CurrencyLocations.getLocationForCurrency("USD");
        if (usdLoc != null) {
            mMap.addMarker(new MarkerOptions()
                    .position(new LatLng(usdLoc.latitude, usdLoc.longitude))
                    .title("USD - US Dollar")
                    .snippet(usdLoc.cityName));
        }

        // EUR - Brussels
        CurrencyLocations.Location eurLoc = CurrencyLocations.getLocationForCurrency("EUR");
        if (eurLoc != null) {
            mMap.addMarker(new MarkerOptions()
                    .position(new LatLng(eurLoc.latitude, eurLoc.longitude))
                    .title("EUR - Euro")
                    .snippet(eurLoc.cityName));
        }

        // JPY - Tokyo
        CurrencyLocations.Location jpyLoc = CurrencyLocations.getLocationForCurrency("JPY");
        if (jpyLoc != null) {
            mMap.addMarker(new MarkerOptions()
                    .position(new LatLng(jpyLoc.latitude, jpyLoc.longitude))
                    .title("JPY - Japanese Yen")
                    .snippet(jpyLoc.cityName));
        }

        // Set camera to show London with good zoom to see Europe
        LatLng center = new LatLng(40.0, 0.0); // Center on Europe/Atlantic
        mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(center, 2f));
    }
}

