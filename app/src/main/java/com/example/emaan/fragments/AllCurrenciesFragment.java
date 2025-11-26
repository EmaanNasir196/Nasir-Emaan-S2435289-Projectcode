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

import java.util.ArrayList;
import java.util.List;

/**
 * All Currencies Fragment - Shows complete list of all currencies
 */
public class AllCurrenciesFragment extends Fragment {

    private RecyclerView recyclerView;
    private ExchangeRateAdapter adapter;
    private SwipeRefreshLayout swipeRefresh;
    private TextView txtCurrencyCount, txtLastUpdate;
    private View loadingState;
    
    private List<ExchangeRate> allCurrencies;
    private OnFragmentInteractionListener listener;

    public interface OnFragmentInteractionListener {
        void onRefreshRequested();
        void onCurrencyClicked(ExchangeRate rate);
        String getLastUpdateTime();
    }

    public AllCurrenciesFragment() {
        // Required empty public constructor
    }

    public static AllCurrenciesFragment newInstance() {
        return new AllCurrenciesFragment();
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_all_currencies, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // Initialize views
        recyclerView = view.findViewById(R.id.recyclerViewAll);
        swipeRefresh = view.findViewById(R.id.swipeRefreshAll);
        txtCurrencyCount = view.findViewById(R.id.txtCurrencyCount);
        txtLastUpdate = view.findViewById(R.id.txtLastUpdateAll);
        loadingState = view.findViewById(R.id.loadingStateAll);
        
        // Show loading state initially
        showLoading(true);

        // Setup RecyclerView with optimizations for large lists
        allCurrencies = new ArrayList<>();
        adapter = new ExchangeRateAdapter();
        
        LinearLayoutManager layoutManager = new LinearLayoutManager(getContext());
        recyclerView.setLayoutManager(layoutManager);
        recyclerView.setAdapter(adapter);
        
        // Performance optimizations for large lists
        recyclerView.setHasFixedSize(true);
        recyclerView.setItemViewCacheSize(20);
        recyclerView.setDrawingCacheEnabled(true);
        recyclerView.setDrawingCacheQuality(View.DRAWING_CACHE_QUALITY_HIGH);

        // Setup listeners
        swipeRefresh.setOnRefreshListener(() -> {
            if (listener != null) {
                listener.onRefreshRequested();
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
     * Update the displayed currencies (all available)
     * Optimized for large lists - updates UI smoothly
     */
    public void updateCurrencies(List<ExchangeRate> rates) {
        if (rates == null || allCurrencies == null || adapter == null) {
            android.util.Log.w("AllCurrenciesFragment", "Cannot update currencies - views not ready");
            return;
        }
        
        if (getView() == null) {
            android.util.Log.w("AllCurrenciesFragment", "Fragment view not created yet");
            return;
        }
        
        // Hide loading state immediately for smoother transition
        showLoading(false);
        
        // Update data in background to avoid UI blocking
        allCurrencies.clear();
        allCurrencies.addAll(rates);
        
        // Update adapter efficiently
        if (getActivity() != null) {
            getActivity().runOnUiThread(() -> {
                adapter.updateData(allCurrencies);
                
                // Update count
                if (txtCurrencyCount != null) {
                    txtCurrencyCount.setText("Showing " + allCurrencies.size() + " currencies");
                }
                
                android.util.Log.d("AllCurrenciesFragment", "Updated with " + allCurrencies.size() + " currencies");
            });
        }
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

