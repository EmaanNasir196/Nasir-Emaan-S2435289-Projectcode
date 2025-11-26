package com.example.emaan.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.example.emaan.R;
import com.example.emaan.adapters.ExchangeRateAdapter;
import com.example.emaan.models.ExchangeRate;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.ArrayList;
import java.util.List;

/**
 * Main Currencies Fragment - Shows main 3 currencies (USD, EUR, JPY)
 * Includes converter button and pull-to-refresh
 */
public class MainCurrenciesFragment extends Fragment {

    private RecyclerView recyclerView;
    private ExchangeRateAdapter adapter;
    private SwipeRefreshLayout swipeRefresh;
    private TextView txtLastUpdate;
    private FloatingActionButton fabConverter;
    private View loadingState;
    
    private List<ExchangeRate> mainCurrencies;
    private OnFragmentInteractionListener listener;

    public interface OnFragmentInteractionListener {
        void onRefreshRequested();
        void onConverterClicked();
        void onMapViewClicked();
        void onCurrencyClicked(ExchangeRate rate);
        String getLastUpdateTime();
    }

    public MainCurrenciesFragment() {
        // Required empty public constructor
    }

    public static MainCurrenciesFragment newInstance() {
        return new MainCurrenciesFragment();
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_home, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // Initialize views
        recyclerView = view.findViewById(R.id.recyclerViewHome);
        swipeRefresh = view.findViewById(R.id.swipeRefreshHome);
        txtLastUpdate = view.findViewById(R.id.txtLastUpdateHome);
        fabConverter = view.findViewById(R.id.fabConverter);
        loadingState = view.findViewById(R.id.loadingStateHome);
        
        // Show loading state initially
        showLoading(true);

        // Setup RecyclerView with optimizations
        mainCurrencies = new ArrayList<>();
        adapter = new ExchangeRateAdapter();
        
        LinearLayoutManager layoutManager = new LinearLayoutManager(getContext());
        recyclerView.setLayoutManager(layoutManager);
        recyclerView.setAdapter(adapter);
        
        // Performance optimizations
        recyclerView.setHasFixedSize(true);
        recyclerView.setItemViewCacheSize(10);

        // Setup listeners
        swipeRefresh.setOnRefreshListener(() -> {
            if (listener != null) {
                listener.onRefreshRequested();
            }
        });

        // FAB Click Listener - Opens Converter Dialog
        fabConverter.setOnClickListener(v -> {
            if (listener != null) {
                listener.onConverterClicked();
            }
        });

        adapter.setOnItemClickListener(rate -> {
            if (listener != null) {
                listener.onCurrencyClicked(rate);
            }
        });

        updateLastUpdateTime();
    }

    public void setListener(OnFragmentInteractionListener listener) {
        this.listener = listener;
    }

    /**
     * Update the displayed currencies (main 3: USD, EUR, JPY)
     * Optimized for smooth UI updates
     */
    public void updateCurrencies(List<ExchangeRate> allRates) {
        if (allRates == null || mainCurrencies == null || adapter == null) {
            android.util.Log.w("MainCurrenciesFragment", "Cannot update currencies - views not ready");
            return;
        }
        
        if (getView() == null) {
            android.util.Log.w("MainCurrenciesFragment", "Fragment view not created yet");
            return;
        }
        
        // Hide loading state immediately for smoother transition
        showLoading(false);
        
        mainCurrencies.clear();
        
        // Filter for main currencies
        for (ExchangeRate rate : allRates) {
            String code = rate.getCurrencyCode();
            if (code.equals("USD") || code.equals("EUR") || code.equals("JPY")) {
                mainCurrencies.add(rate);
            }
        }
        
        adapter.updateData(mainCurrencies);
        android.util.Log.d("MainCurrenciesFragment", "Updated with " + mainCurrencies.size() + " main currencies");
    }
    
    /**
     * Show or hide the loading state
     */
    public void showLoading(boolean show) {
        if (loadingState != null) {
            loadingState.setVisibility(show ? View.VISIBLE : View.GONE);
        }
    }

    /**
     * Stop the refresh animation
     */
    public void setRefreshing(boolean refreshing) {
        if (swipeRefresh != null) {
            swipeRefresh.setRefreshing(refreshing);
        }
    }

    /**
     * Update the last update time display
     */
    public void updateLastUpdateTime() {
        if (txtLastUpdate != null && listener != null) {
            String time = listener.getLastUpdateTime();
            txtLastUpdate.setText(time != null ? time : "Last updated: --");
        }
    }

    @Override
    public void onResume() {
        super.onResume();
        updateLastUpdateTime();
    }
}

