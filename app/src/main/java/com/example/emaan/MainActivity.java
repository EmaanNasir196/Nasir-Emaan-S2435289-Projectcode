/*  Mobile Platform Development - Currency Exchange App
    
    Student Name:        _________________
    Student ID:          _________________
    Programme of Study:  _________________
*/

package com.example.emaan;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.engine.DiskCacheStrategy;
import com.example.emaan.adapters.CurrencySelectionAdapter;
import com.example.emaan.fragments.AllCurrenciesFragment;
import com.example.emaan.fragments.MainCurrenciesFragment;
import com.example.emaan.fragments.WelcomeFragment;
import com.example.emaan.models.ExchangeRate;
import com.example.emaan.models.FeedData;
import com.example.emaan.parsers.RSSParser;
import com.example.emaan.services.ExchangeRateService;
import com.example.emaan.utils.CircleClipHelper;
import com.example.emaan.utils.CountryFlags;
import com.example.emaan.utils.CurrencyLocations;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.navigation.NavigationView;
import com.google.android.material.textfield.TextInputEditText;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Main Activity with Bottom Navigation
 * Manages fragments: Welcome (Home), Main Currencies, All Currencies
 */
public class MainActivity extends AppCompatActivity implements
        WelcomeFragment.OnFragmentInteractionListener,
        MainCurrenciesFragment.OnFragmentInteractionListener,
        AllCurrenciesFragment.OnFragmentInteractionListener {

    private static final String TAG = "MainActivity";
    private static final String URL_SOURCE = "https://www.fx-exchange.com/gbp/rss.xml";
    private static final long AUTO_UPDATE_INTERVAL = 300000; // 5 minutes

    // UI Components
    private MaterialToolbar toolbar;
    private DrawerLayout drawerLayout;
    private NavigationView navigationView;
    private ActionBarDrawerToggle drawerToggle;
    private BottomNavigationView bottomNavigation;

    // Fragments
    private WelcomeFragment welcomeFragment;
    private MainCurrenciesFragment mainCurrenciesFragment;
    private AllCurrenciesFragment allCurrenciesFragment;
    private Fragment currentFragment;

    // Data
    private FeedData feedData;
    private String lastUpdateTime = "Last updated: --";

    // Threading
    private ExecutorService executorService;
    private Handler mainHandler;
    private Handler autoUpdateHandler;
    private Runnable autoUpdateRunnable;

    // State
    private boolean isLoading = false;
    private static final String KEY_FEED_DATA = "feed_data";
    private static final String KEY_LAST_UPDATE = "last_update";
    private static final String KEY_CURRENT_FRAGMENT = "current_fragment";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        
        try {
            setContentView(R.layout.activity_main);

            initializeComponents();
            setupBottomNavigation();
            setupAutoUpdate();
            setupBackPressHandler();

            // Load initial fragment and fetch data immediately
            if (savedInstanceState == null) {
                loadFragment(welcomeFragment);
                // Start fetching data immediately in background
                fetchExchangeRates();
            } else {
                // Restore saved state
                restoreInstanceState(savedInstanceState);
                
                // Restore the fragment that was active before orientation change
                Fragment fragmentToLoad = welcomeFragment;
                String savedFragment = savedInstanceState.getString(KEY_CURRENT_FRAGMENT, "welcome");
                if ("main".equals(savedFragment)) {
                    fragmentToLoad = mainCurrenciesFragment;
                    bottomNavigation.setSelectedItemId(R.id.navigation_main);
                } else if ("all".equals(savedFragment)) {
                    fragmentToLoad = allCurrenciesFragment;
                    bottomNavigation.setSelectedItemId(R.id.navigation_all);
                } else {
                    bottomNavigation.setSelectedItemId(R.id.navigation_home);
                }
                loadFragment(fragmentToLoad);
                
                // If no data was restored, fetch it
                if (feedData == null || feedData.getExchangeRates() == null || feedData.getExchangeRates().isEmpty()) {
                    fetchExchangeRates();
                } else {
                    // Update fragments with restored data after a short delay to ensure views are created
                    mainHandler.postDelayed(() -> {
                        updateFragmentsWithData();
                    }, 100);
                }
            }
        } catch (Exception e) {
            Log.e(TAG, "Error in onCreate: " + e.getMessage(), e);
            Toast.makeText(this, "Error initializing app: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    private void initializeComponents() {
        // Setup Toolbar (may be null in landscape)
        toolbar = findViewById(R.id.toolbar);
        if (toolbar != null) {
            setSupportActionBar(toolbar);
        }
        
        // Setup Navigation Drawer (only available in portrait mode)
        drawerLayout = findViewById(R.id.drawer_layout);
        navigationView = findViewById(R.id.nav_view);
        
        // Only setup drawer if it exists (portrait mode)
        if (drawerLayout != null && navigationView != null && toolbar != null) {
            // Setup drawer toggle (hamburger icon)
            drawerToggle = new ActionBarDrawerToggle(
                this, drawerLayout, toolbar,
                R.string.navigation_drawer_open, R.string.navigation_drawer_close
            );
            drawerLayout.addDrawerListener(drawerToggle);
            drawerToggle.syncState();
            
            // Force hamburger icon to be white
            if (getSupportActionBar() != null) {
                getSupportActionBar().setHomeAsUpIndicator(android.R.drawable.ic_menu_sort_by_size);
            }
            // Set all toolbar icons to white
            toolbar.setNavigationIconTint(getResources().getColor(R.color.white, null));
            
            // Setup navigation view item listener
            navigationView.setNavigationItemSelectedListener(item -> {
                handleNavigationItemSelected(item.getItemId());
                drawerLayout.closeDrawer(GravityCompat.START);
                return true;
            });
        }
        
        bottomNavigation = findViewById(R.id.bottom_navigation);
        
        if (bottomNavigation == null) {
            throw new RuntimeException("Bottom navigation not found in layout");
        }

        executorService = Executors.newSingleThreadExecutor();
        mainHandler = new Handler(Looper.getMainLooper());
        autoUpdateHandler = new Handler(Looper.getMainLooper());

        // Create fragments
        welcomeFragment = WelcomeFragment.newInstance();
        mainCurrenciesFragment = MainCurrenciesFragment.newInstance();
        allCurrenciesFragment = AllCurrenciesFragment.newInstance();
        
        // Set listeners after fragments are added to avoid NPE
    }

    private void setupBottomNavigation() {
        bottomNavigation.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();

            if (itemId == R.id.navigation_home) {
                loadFragment(welcomeFragment);
                return true;
            } else if (itemId == R.id.navigation_main) {
                loadFragment(mainCurrenciesFragment);
                return true;
            } else if (itemId == R.id.navigation_all) {
                loadFragment(allCurrenciesFragment);
                return true;
            }

            return false;
        });
    }

    private void loadFragment(Fragment fragment) {
        if (fragment == currentFragment) {
            return;
        }

        try {
            FragmentManager fragmentManager = getSupportFragmentManager();
            FragmentTransaction transaction = fragmentManager.beginTransaction();

            if (currentFragment != null) {
                transaction.hide(currentFragment);
            }

            if (fragment.isAdded()) {
                transaction.show(fragment);
            } else {
                transaction.add(R.id.fragment_container, fragment);
            }

            transaction.commitNow(); // Use commitNow() to ensure immediate execution
            currentFragment = fragment;

            // Set listener after fragment is added
            if (fragment == welcomeFragment) {
                welcomeFragment.setListener(this);
            } else if (fragment == mainCurrenciesFragment) {
                mainCurrenciesFragment.setListener(this);
            } else if (fragment == allCurrenciesFragment) {
                allCurrenciesFragment.setListener(this);
            }

            // Update fragment with current data if available
            if (feedData != null && feedData.getExchangeRates() != null && !feedData.getExchangeRates().isEmpty()) {
                // Update immediately since commitNow() ensures fragment is added
                mainHandler.post(() -> updateFragmentsWithData());
            } else {
                // Show loading state immediately if no data available yet
                if (fragment == mainCurrenciesFragment && mainCurrenciesFragment.isAdded()) {
                    mainCurrenciesFragment.showLoading(true);
                } else if (fragment == allCurrenciesFragment && allCurrenciesFragment.isAdded()) {
                    allCurrenciesFragment.showLoading(true);
                }
            }
        } catch (Exception e) {
            Log.e(TAG, "Error loading fragment: " + e.getMessage(), e);
            Toast.makeText(this, "Error loading screen", Toast.LENGTH_SHORT).show();
        }
    }

    private void setupAutoUpdate() {
        autoUpdateRunnable = new Runnable() {
            @Override
            public void run() {
                fetchExchangeRates();
                autoUpdateHandler.postDelayed(this, AUTO_UPDATE_INTERVAL);
            }
        };
        autoUpdateHandler.postDelayed(autoUpdateRunnable, AUTO_UPDATE_INTERVAL);
    }
    
    private void setupBackPressHandler() {
        // Modern way to handle back press (replaces deprecated onBackPressed)
        getOnBackPressedDispatcher().addCallback(this, new androidx.activity.OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (drawerLayout != null && drawerLayout.isDrawerOpen(GravityCompat.START)) {
                    drawerLayout.closeDrawer(GravityCompat.START);
                } else {
                    setEnabled(false);
                    getOnBackPressedDispatcher().onBackPressed();
                }
            }
        });
    }

    private void fetchExchangeRates() {
        if (isLoading) {
            return;
        }

        isLoading = true;
        executorService.execute(new FetchDataTask());
    }

    private class FetchDataTask implements Runnable {
        @Override
        public void run() {
            try {
                Log.d(TAG, "Fetching exchange rates using optimized service...");
                long startTime = System.currentTimeMillis();
                
                // Use the optimized service
                feedData = ExchangeRateService.fetchExchangeRates();
                
                long fetchTime = System.currentTimeMillis() - startTime;
                Log.d(TAG, "Total fetch time: " + fetchTime + "ms");
                
                if (feedData != null && feedData.getExchangeRates() != null && !feedData.getExchangeRates().isEmpty()) {
                    mainHandler.post(() -> onDataFetched(true, null));
                } else {
                    mainHandler.post(() -> onDataFetched(false, "No data received from server"));
                }
                
            } catch (Exception e) {
                Log.e(TAG, "Error fetching data: " + e.getMessage(), e);
                mainHandler.post(() -> onDataFetched(false, e.getMessage()));
            }
        }
    }

    private void onDataFetched(boolean success, String errorMessage) {
        isLoading = false;

        if (success && feedData != null && feedData.getExchangeRates() != null && !feedData.getExchangeRates().isEmpty()) {
            updateLastUpdateTime();
            
            // Update fragments immediately
            updateFragmentsWithData();
            Log.d(TAG, "Successfully updated " + feedData.getExchangeRates().size() + " currencies");
            
            Toast.makeText(this, "Exchange rates updated", Toast.LENGTH_SHORT).show();
        } else {
            Log.e(TAG, "Failed to fetch data: " + errorMessage);
            showError("Failed to fetch data. Please check your internet connection and try again.");
            
            // Hide loading states on error immediately
            if (mainCurrenciesFragment != null && mainCurrenciesFragment.isAdded()) {
                mainCurrenciesFragment.showLoading(false);
            }
            if (allCurrenciesFragment != null && allCurrenciesFragment.isAdded()) {
                allCurrenciesFragment.showLoading(false);
            }
        }

        // Stop refresh animations immediately
        if (mainCurrenciesFragment != null && mainCurrenciesFragment.isAdded()) {
            mainCurrenciesFragment.setRefreshing(false);
        }
        if (allCurrenciesFragment != null && allCurrenciesFragment.isAdded()) {
            allCurrenciesFragment.setRefreshing(false);
        }
    }

    private void updateFragmentsWithData() {
        if (feedData == null || feedData.getExchangeRates() == null) {
            return;
        }

        List<ExchangeRate> rates = feedData.getExchangeRates();

        // Update main currencies fragment if it's added and view is created
        if (mainCurrenciesFragment != null && mainCurrenciesFragment.isAdded()) {
            // Wait for view to be created if not ready yet
            if (mainCurrenciesFragment.getView() != null) {
                mainCurrenciesFragment.updateCurrencies(rates);
                mainCurrenciesFragment.updateLastUpdateTime();
            } else {
                // Post update after view is created
                mainHandler.post(() -> {
                    if (mainCurrenciesFragment.getView() != null) {
                        mainCurrenciesFragment.updateCurrencies(rates);
                        mainCurrenciesFragment.updateLastUpdateTime();
                    }
                });
            }
        }
        
        // Update welcome fragment with last update time
        if (welcomeFragment != null && welcomeFragment.isAdded()) {
            if (welcomeFragment.getView() != null) {
                welcomeFragment.updateLastUpdateTime();
            } else {
                mainHandler.post(() -> {
                    if (welcomeFragment.getView() != null) {
                        welcomeFragment.updateLastUpdateTime();
                    }
                });
            }
        }

        // Update all currencies fragment if it's added and view is created
        if (allCurrenciesFragment != null && allCurrenciesFragment.isAdded()) {
            // Wait for view to be created if not ready yet
            if (allCurrenciesFragment.getView() != null) {
                allCurrenciesFragment.updateCurrencies(rates);
                allCurrenciesFragment.updateLastUpdateTime();
            } else {
                // Post update after view is created
                mainHandler.post(() -> {
                    if (allCurrenciesFragment.getView() != null) {
                        allCurrenciesFragment.updateCurrencies(rates);
                        allCurrenciesFragment.updateLastUpdateTime();
                    }
                });
            }
        }
    }

    private void updateLastUpdateTime() {
        SimpleDateFormat dateFormat = new SimpleDateFormat("HH:mm:ss dd/MM/yyyy", Locale.getDefault());
        lastUpdateTime = "Last updated: " + dateFormat.format(new Date());
    }

    // Fragment interaction implementations

    @Override
    public void onRefreshRequested() {
        // Clear cache to force fresh data fetch
        ExchangeRateService.clearCache();
        fetchExchangeRates();
    }
    
    @Override
    public void onViewMainCurrenciesClicked() {
        // Navigate to main currencies screen when button is clicked on welcome screen
        bottomNavigation.setSelectedItemId(R.id.navigation_main);
    }

    @Override
    public void onConverterClicked() {
        showConverterSelectionDialog();
    }

    @Override
    public void onMapViewClicked() {
        openMapView();
    }

    @Override
    public void onCurrencyClicked(ExchangeRate rate) {
        showCurrencyOptionsDialog(rate);
    }

    @Override
    public String getLastUpdateTime() {
        return lastUpdateTime;
    }

    public List<ExchangeRate> getAllCurrencies() {
        if (feedData != null && feedData.getExchangeRates() != null) {
            return feedData.getExchangeRates();
        }
        return new ArrayList<>();
    }

    /**
     * Show beautiful glassmorphism dialog when a currency is clicked
     */
    private void showCurrencyOptionsDialog(ExchangeRate rate) {
        // Inflate the custom dialog layout
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_currency_details, null);

        // Find views
        TextView txtCurrencyCode = dialogView.findViewById(R.id.txtDialogCurrencyCode);
        TextView txtCurrencyName = dialogView.findViewById(R.id.txtDialogCurrencyName);
        TextView txtCountry = dialogView.findViewById(R.id.txtDialogCountry);
        TextView txtRate = dialogView.findViewById(R.id.txtDialogRate);
        TextView txtRateCurrency = dialogView.findViewById(R.id.txtDialogRateCurrency);
        Button btnConvert = dialogView.findViewById(R.id.btnDialogConvert);
//        Button btnMap = dialogView.findViewById(R.id.btnDialogMap);
        Button btnClose = dialogView.findViewById(R.id.btnDialogClose);

        // Set currency data
        txtCurrencyCode.setText(rate.getCurrencyCode());
        txtCurrencyName.setText(rate.getCurrencyName());
        txtCountry.setText(rate.getCountry());
        txtRate.setText(String.format(Locale.getDefault(), "%.4f", rate.getRate()));
        txtRateCurrency.setText(" " + rate.getCurrencyCode());

        // Create dialog with custom background
        AlertDialog dialog = new AlertDialog.Builder(this)
                .setView(dialogView)
                .create();

        // Make dialog background transparent for glassmorphism effect
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
            
            // Set dialog window properties for better landscape support
            android.view.WindowManager.LayoutParams params = dialog.getWindow().getAttributes();
            params.width = (int) (getResources().getDisplayMetrics().widthPixels * 0.9);
            params.height = android.view.WindowManager.LayoutParams.WRAP_CONTENT;
            dialog.getWindow().setAttributes(params);
        }

        // Set button click listeners
        btnConvert.setOnClickListener(v -> {
            dialog.dismiss();
            showConverterDialog(rate);
        });

//        btnMap.setOnClickListener(v -> {
//            dialog.dismiss();
//            openMapViewForCurrency(rate);
//        });

        btnClose.setOnClickListener(v -> dialog.dismiss());

        dialog.show();
        
        // After dialog is shown, adjust for landscape mode if needed
        if (dialog.getWindow() != null) {
            android.widget.ScrollView scrollView = (android.widget.ScrollView) dialogView;
            if (scrollView != null) {
                scrollView.post(() -> {
                    int screenHeight = getResources().getDisplayMetrics().heightPixels;
                    int maxDialogHeight = (int) (screenHeight * 0.85);
                    
                    // If content is taller than max, constrain the ScrollView
                    android.view.View child = scrollView.getChildAt(0);
                    if (child != null) {
                        int contentHeight = child.getMeasuredHeight();
                        if (contentHeight > maxDialogHeight) {
                            android.view.ViewGroup.LayoutParams lp = scrollView.getLayoutParams();
                            lp.height = maxDialogHeight;
                            scrollView.setLayoutParams(lp);
                        }
                    }
                });
            }
        }
    }

    /**
     * Show currency converter dialog for a specific currency
     */
    private void showConverterDialog(ExchangeRate rate) {
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_converter, null);

        EditText editAmount = dialogView.findViewById(R.id.editAmount);
        View fromFlagContainer = dialogView.findViewById(R.id.fromFlagContainer);
        View toFlagContainer = dialogView.findViewById(R.id.toFlagContainer);
        ImageView imgFromFlag = dialogView.findViewById(R.id.imgFromFlag);
        TextView txtFromCurrency = dialogView.findViewById(R.id.txtFromCurrency);
        ImageView imgToFlag = dialogView.findViewById(R.id.imgToFlag);
        TextView txtToCurrency = dialogView.findViewById(R.id.txtToCurrency);
        TextView txtResult = dialogView.findViewById(R.id.txtResult);
        View resultContainer = dialogView.findViewById(R.id.resultContainer);
        Button btnConvert = dialogView.findViewById(R.id.btnConvert);
        Button btnSwap = dialogView.findViewById(R.id.btnSwap);
        
        // Apply circular clipping to flag containers
        if (fromFlagContainer != null) {
            CircleClipHelper.applyCircleClip(fromFlagContainer);
        }
        if (toFlagContainer != null) {
            CircleClipHelper.applyCircleClip(toFlagContainer);
        }

        final boolean[] isGBPtoForeign = {true};

        // Set initial currencies with flag images and fallback
        Glide.with(this)
                .load(CountryFlags.getFlagUrlForCurrency("GBP"))
                .diskCacheStrategy(DiskCacheStrategy.ALL)
                .override(100, 100)
                .timeout(5000)
                .placeholder(android.R.color.transparent)
                .error(Glide.with(this)
                        .load(CountryFlags.getFlagUrlFallback("GBP"))
                        .diskCacheStrategy(DiskCacheStrategy.ALL)
                        .override(100, 100)
                        .timeout(5000))
                .into(imgFromFlag);
        txtFromCurrency.setText("GBP - British Pound");
        
        Glide.with(this)
                .load(CountryFlags.getFlagUrlForCurrency(rate.getCurrencyCode()))
                .diskCacheStrategy(DiskCacheStrategy.ALL)
                .override(100, 100)
                .timeout(5000)
                .placeholder(android.R.color.transparent)
                .error(Glide.with(this)
                        .load(CountryFlags.getFlagUrlFallback(rate.getCurrencyCode()))
                        .diskCacheStrategy(DiskCacheStrategy.ALL)
                        .override(100, 100)
                        .timeout(5000))
                .into(imgToFlag);
        txtToCurrency.setText(rate.getCurrencyCode() + " - " + rate.getCurrencyName());

        // Convert button
        btnConvert.setOnClickListener(v -> {
            String amountStr = editAmount.getText().toString().trim();
            if (amountStr.isEmpty()) {
                Toast.makeText(this, "Please enter an amount", Toast.LENGTH_SHORT).show();
                return;
            }

            try {
                double amount = Double.parseDouble(amountStr);
                double result;

                if (isGBPtoForeign[0]) {
                    result = rate.convertFromGBP(amount);
                    txtResult.setText(String.format(Locale.getDefault(),
                            "%.2f GBP = %.2f %s", amount, result, rate.getCurrencyCode()));
                } else {
                    result = rate.convertToGBP(amount);
                    txtResult.setText(String.format(Locale.getDefault(),
                            "%.2f %s = %.2f GBP", amount, rate.getCurrencyCode(), result));
                }
                resultContainer.setVisibility(View.VISIBLE);
            } catch (NumberFormatException e) {
                Toast.makeText(this, "Invalid amount", Toast.LENGTH_SHORT).show();
            }
        });

        // Swap button
        btnSwap.setOnClickListener(v -> {
            isGBPtoForeign[0] = !isGBPtoForeign[0];
            if (isGBPtoForeign[0]) {
                Glide.with(this)
                        .load(CountryFlags.getFlagUrlForCurrency("GBP"))
                        .diskCacheStrategy(DiskCacheStrategy.ALL)
                        .override(100, 100)
                        .timeout(5000)
                        .placeholder(android.R.color.transparent)
                        .error(Glide.with(this)
                                .load(CountryFlags.getFlagUrlFallback("GBP"))
                                .diskCacheStrategy(DiskCacheStrategy.ALL)
                                .override(100, 100)
                                .timeout(5000))
                        .into(imgFromFlag);
                txtFromCurrency.setText("GBP - British Pound");
                
                Glide.with(this)
                        .load(CountryFlags.getFlagUrlForCurrency(rate.getCurrencyCode()))
                        .diskCacheStrategy(DiskCacheStrategy.ALL)
                        .override(100, 100)
                        .timeout(5000)
                        .placeholder(android.R.color.transparent)
                        .error(Glide.with(this)
                                .load(CountryFlags.getFlagUrlFallback(rate.getCurrencyCode()))
                                .diskCacheStrategy(DiskCacheStrategy.ALL)
                                .override(100, 100)
                                .timeout(5000))
                        .into(imgToFlag);
                txtToCurrency.setText(rate.getCurrencyCode() + " - " + rate.getCurrencyName());
            } else {
                Glide.with(this)
                        .load(CountryFlags.getFlagUrlForCurrency(rate.getCurrencyCode()))
                        .diskCacheStrategy(DiskCacheStrategy.ALL)
                        .override(100, 100)
                        .timeout(5000)
                        .placeholder(android.R.color.transparent)
                        .error(Glide.with(this)
                                .load(CountryFlags.getFlagUrlFallback(rate.getCurrencyCode()))
                                .diskCacheStrategy(DiskCacheStrategy.ALL)
                                .override(100, 100)
                                .timeout(5000))
                        .into(imgFromFlag);
                txtFromCurrency.setText(rate.getCurrencyCode() + " - " + rate.getCurrencyName());
                
                Glide.with(this)
                        .load(CountryFlags.getFlagUrlForCurrency("GBP"))
                        .diskCacheStrategy(DiskCacheStrategy.ALL)
                        .override(100, 100)
                        .timeout(5000)
                        .placeholder(android.R.color.transparent)
                        .error(Glide.with(this)
                                .load(CountryFlags.getFlagUrlFallback("GBP"))
                                .diskCacheStrategy(DiskCacheStrategy.ALL)
                                .override(100, 100)
                                .timeout(5000))
                        .into(imgToFlag);
                txtToCurrency.setText("GBP - British Pound");
            }
            resultContainer.setVisibility(View.GONE);
            editAmount.setText("");
        });

        // Create dialog with glassmorphism background
        AlertDialog dialog = new AlertDialog.Builder(this)
                .setView(dialogView)
                .create();

        // Make dialog background transparent for glassmorphism effect
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
            
            // Set dialog window properties for better landscape support
            android.view.WindowManager.LayoutParams params = dialog.getWindow().getAttributes();
            params.width = (int) (getResources().getDisplayMetrics().widthPixels * 0.9);
            params.height = android.view.WindowManager.LayoutParams.WRAP_CONTENT;
            dialog.getWindow().setAttributes(params);
        }

        dialog.show();
        
        // After dialog is shown, adjust for landscape mode if needed
        if (dialog.getWindow() != null) {
            android.widget.ScrollView scrollView = (android.widget.ScrollView) dialogView;
            if (scrollView != null) {
                scrollView.post(() -> {
                    int screenHeight = getResources().getDisplayMetrics().heightPixels;
                    int maxDialogHeight = (int) (screenHeight * 0.85);
                    
                    // If content is taller than max, constrain the ScrollView
                    android.view.View child = scrollView.getChildAt(0);
                    if (child != null) {
                        int contentHeight = child.getMeasuredHeight();
                        if (contentHeight > maxDialogHeight) {
                            android.view.ViewGroup.LayoutParams lp = scrollView.getLayoutParams();
                            lp.height = maxDialogHeight;
                            scrollView.setLayoutParams(lp);
                        }
                    }
                });
            }
        }
    }

    /**
     * Show beautiful glassmorphism dialog to select a currency for conversion
     */
    private void showConverterSelectionDialog() {
        if (feedData == null || feedData.getExchangeRates().isEmpty()) {
            Toast.makeText(this, "Please load currency data first", Toast.LENGTH_SHORT).show();
            return;
        }

        // Inflate the custom dialog layout
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_currency_selection, null);

        // Find views
        TextInputEditText editSearch = dialogView.findViewById(R.id.editSearchCurrency);
        RecyclerView recyclerView = dialogView.findViewById(R.id.recyclerCurrencySelection);
        Button btnClose = dialogView.findViewById(R.id.btnCloseSelection);

        // Setup RecyclerView
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        CurrencySelectionAdapter adapter = new CurrencySelectionAdapter();
        recyclerView.setAdapter(adapter);
        adapter.setCurrencies(feedData.getExchangeRates());

        // Create dialog with custom background
        AlertDialog dialog = new AlertDialog.Builder(this)
                .setView(dialogView)
                .create();

        // Make dialog background transparent for glassmorphism effect
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
        }

        // Setup search functionality
        if (editSearch != null) {
            editSearch.addTextChangedListener(new android.text.TextWatcher() {
                @Override
                public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

                @Override
                public void onTextChanged(CharSequence s, int start, int before, int count) {
                    adapter.filter(s.toString());
                }

                @Override
                public void afterTextChanged(android.text.Editable s) {}
            });
        }

        // Setup item click listener
        adapter.setOnCurrencySelectedListener(rate -> {
            dialog.dismiss();
            showConverterDialog(rate);
        });

        // Setup close button
        btnClose.setOnClickListener(v -> dialog.dismiss());

        dialog.show();
    }

    /**
     * Open Google Maps view showing a specific currency location
     */
    private void openMapViewForCurrency(ExchangeRate rate) {
        try {
            Intent intent = new Intent(this, MapsActivity.class);
            intent.putExtra("CURRENCY_CODE", rate.getCurrencyCode());
            intent.putExtra("CURRENCY_NAME", rate.getCurrencyName());
            intent.putExtra("CURRENCY_RATE", rate.getRate());
            intent.putExtra("COUNTRY", rate.getCountry());
            startActivity(intent);
        } catch (Exception e) {
            Toast.makeText(this,
                    "Google Maps not available. Please ensure Play Services is installed.",
                    Toast.LENGTH_LONG).show();
            Log.e(TAG, "Error opening map: " + e.getMessage());
        }
    }

    /**
     * Open Google Maps view showing main currency locations
     */
    private void openMapView() {
        if (feedData == null || feedData.getExchangeRates().isEmpty()) {
            Toast.makeText(this, "Please load currency data first", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            Intent intent = new Intent(this, MapsActivity.class);
            startActivity(intent);
            Toast.makeText(this, "Loading map with currency locations...", Toast.LENGTH_SHORT).show();
        } catch (Exception e) {
            Toast.makeText(this,
                    "Google Maps not available. Please ensure Play Services is installed.",
                    Toast.LENGTH_LONG).show();
            Log.e(TAG, "Error opening map: " + e.getMessage());
        }
    }

    private void showError(String message) {
        Toast.makeText(this, message, Toast.LENGTH_LONG).show();
        Log.e(TAG, message);
    }
    
    // Navigation Drawer Methods
    
    private void handleNavigationItemSelected(int itemId) {
        if (itemId == R.id.nav_main_currencies) {
            // Navigate to Main Currencies
            bottomNavigation.setSelectedItemId(R.id.navigation_main);
            Toast.makeText(this, "Main Currencies", Toast.LENGTH_SHORT).show();
        } else if (itemId == R.id.nav_all_currencies) {
            // Navigate to All Currencies
            bottomNavigation.setSelectedItemId(R.id.navigation_all);
            Toast.makeText(this, "All Currencies", Toast.LENGTH_SHORT).show();
        } else if (itemId == R.id.nav_search) {
            // Open Search Dialog
            showSearchDialog();
        } else if (itemId == R.id.nav_refresh) {
            // Refresh all prices
            Toast.makeText(this, "Refreshing exchange rates...", Toast.LENGTH_SHORT).show();
            ExchangeRateService.clearCache();
            fetchExchangeRates();
        }
    }
    
    /**
     * Show search dialog to filter currencies
     */
    private void showSearchDialog() {
        if (feedData == null || feedData.getExchangeRates().isEmpty()) {
            Toast.makeText(this, "Please load currency data first", Toast.LENGTH_SHORT).show();
            return;
        }
        
        // Create search dialog
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_currency_selection, null);
        
        // Find views
        TextInputEditText editSearch = dialogView.findViewById(R.id.editSearchCurrency);
        RecyclerView recyclerView = dialogView.findViewById(R.id.recyclerCurrencySelection);
        Button btnClose = dialogView.findViewById(R.id.btnCloseSelection);
        
        // Setup RecyclerView
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        CurrencySelectionAdapter adapter = new CurrencySelectionAdapter();
        recyclerView.setAdapter(adapter);
        adapter.setCurrencies(feedData.getExchangeRates());
        
        // Create dialog
        AlertDialog dialog = new AlertDialog.Builder(this)
                .setView(dialogView)
                .create();
        
        // Make dialog background transparent
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
        }
        
        // Setup search functionality
        if (editSearch != null) {
            editSearch.addTextChangedListener(new android.text.TextWatcher() {
                @Override
                public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
                
                @Override
                public void onTextChanged(CharSequence s, int start, int before, int count) {
                    adapter.filter(s.toString());
                }
                
                @Override
                public void afterTextChanged(android.text.Editable s) {}
            });
        }
        
        // Setup item click listener
        adapter.setOnCurrencySelectedListener(rate -> {
            dialog.dismiss();
            showCurrencyOptionsDialog(rate);
        });
        
        // Setup close button
        btnClose.setOnClickListener(v -> dialog.dismiss());
        
        dialog.show();
    }
    
    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        // Save current data to survive orientation changes
        if (feedData != null) {
            outState.putSerializable(KEY_FEED_DATA, feedData);
        }
        outState.putString(KEY_LAST_UPDATE, lastUpdateTime);
        
        // Save which fragment is currently active
        if (currentFragment == welcomeFragment) {
            outState.putString(KEY_CURRENT_FRAGMENT, "welcome");
        } else if (currentFragment == mainCurrenciesFragment) {
            outState.putString(KEY_CURRENT_FRAGMENT, "main");
        } else if (currentFragment == allCurrenciesFragment) {
            outState.putString(KEY_CURRENT_FRAGMENT, "all");
        }
    }
    
    private void restoreInstanceState(Bundle savedInstanceState) {
        // Restore data after orientation change
        if (savedInstanceState != null) {
            Object savedFeedData = savedInstanceState.getSerializable(KEY_FEED_DATA);
            if (savedFeedData instanceof FeedData) {
                feedData = (FeedData) savedFeedData;
                Log.d(TAG, "Restored feed data with " + 
                    (feedData.getExchangeRates() != null ? feedData.getExchangeRates().size() : 0) + 
                    " currencies");
            }
            lastUpdateTime = savedInstanceState.getString(KEY_LAST_UPDATE, "Last updated: --");
        }
    }
    
    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (executorService != null) {
            executorService.shutdown();
        }
        if (autoUpdateHandler != null && autoUpdateRunnable != null) {
            autoUpdateHandler.removeCallbacks(autoUpdateRunnable);
        }
    }
}

