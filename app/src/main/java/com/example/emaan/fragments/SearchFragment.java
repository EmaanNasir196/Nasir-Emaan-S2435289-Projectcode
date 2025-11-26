package com.example.emaan.fragments;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.emaan.R;
import com.example.emaan.adapters.ExchangeRateAdapter;
import com.example.emaan.models.ExchangeRate;

import java.util.ArrayList;
import java.util.List;

/**
 * Search Fragment - Allows searching currencies by name or code
 */
public class SearchFragment extends Fragment {

    private EditText editSearch;
    private RecyclerView recyclerView;
    private TextView txtNoResults, txtResultsCount;
    private ExchangeRateAdapter adapter;
    
    private List<ExchangeRate> allCurrencies;
    private List<ExchangeRate> filteredCurrencies;
    private OnFragmentInteractionListener listener;

    public interface OnFragmentInteractionListener {
        void onCurrencyClicked(ExchangeRate rate);
        List<ExchangeRate> getAllCurrencies();
    }

    public SearchFragment() {
        // Required empty public constructor
    }

    public static SearchFragment newInstance() {
        return new SearchFragment();
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_search, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // Initialize views
        editSearch = view.findViewById(R.id.editSearchFragment);
        recyclerView = view.findViewById(R.id.recyclerViewSearch);
        txtNoResults = view.findViewById(R.id.txtNoResults);
        txtResultsCount = view.findViewById(R.id.txtResultsCount);

        // Setup RecyclerView
        filteredCurrencies = new ArrayList<>();
        adapter = new ExchangeRateAdapter();
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        recyclerView.setAdapter(adapter);

        // Setup search listener
        editSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                performSearch(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        adapter.setOnItemClickListener(rate -> {
            if (listener != null) {
                listener.onCurrencyClicked(rate);
            }
        });

        // Show initial message
        showNoResults("Enter currency name or code to search");
    }

    public void setListener(OnFragmentInteractionListener listener) {
        this.listener = listener;
    }

    /**
     * Update the available currencies for searching
     */
    public void updateCurrencies(List<ExchangeRate> rates) {
        if (rates == null) {
            return;
        }
        
        this.allCurrencies = rates;
        // Re-perform current search if any
        String currentQuery = editSearch != null ? editSearch.getText().toString() : "";
        if (!currentQuery.isEmpty()) {
            performSearch(currentQuery);
        }
    }

    /**
     * Perform search on currencies
     */
    private void performSearch(String query) {
        if (listener == null) {
            return;
        }

        // Get all currencies if not loaded
        if (allCurrencies == null || allCurrencies.isEmpty()) {
            allCurrencies = listener.getAllCurrencies();
        }

        if (query.isEmpty()) {
            showNoResults("Enter currency name or code to search");
            return;
        }

        // Filter currencies
        filteredCurrencies.clear();
        String lowerQuery = query.toLowerCase().trim();

        for (ExchangeRate rate : allCurrencies) {
            boolean matchesCode = rate.getCurrencyCode().toLowerCase().contains(lowerQuery);
            boolean matchesName = rate.getCurrencyName().toLowerCase().contains(lowerQuery);
            boolean matchesCountry = rate.getCountry().toLowerCase().contains(lowerQuery);

            if (matchesCode || matchesName || matchesCountry) {
                filteredCurrencies.add(rate);
            }
        }

        // Update UI
        if (filteredCurrencies.isEmpty()) {
            showNoResults("No currencies found for \"" + query + "\"");
        } else {
            showResults(filteredCurrencies.size());
        }
    }

    /**
     * Show no results message
     */
    private void showNoResults(String message) {
        if (txtNoResults != null) {
            txtNoResults.setVisibility(View.VISIBLE);
            txtNoResults.setText(message);
        }
        if (txtResultsCount != null) {
            txtResultsCount.setVisibility(View.GONE);
        }
        if (recyclerView != null) {
            recyclerView.setVisibility(View.GONE);
        }
        adapter.updateData(new ArrayList<>());
    }

    /**
     * Show search results
     */
    private void showResults(int count) {
        if (txtNoResults != null) {
            txtNoResults.setVisibility(View.GONE);
        }
        if (txtResultsCount != null) {
            txtResultsCount.setVisibility(View.VISIBLE);
            txtResultsCount.setText("Found " + count + " result" + (count == 1 ? "" : "s"));
        }
        if (recyclerView != null) {
            recyclerView.setVisibility(View.VISIBLE);
        }
        adapter.updateData(filteredCurrencies);
    }

    @Override
    public void onResume() {
        super.onResume();
        // Refresh search if there's a query
        if (editSearch != null && !editSearch.getText().toString().isEmpty()) {
            performSearch(editSearch.getText().toString());
        }
    }
}

