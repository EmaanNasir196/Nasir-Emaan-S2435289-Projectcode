package com.example.emaan.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.emaan.R;
import com.google.android.material.button.MaterialButton;

/**
 * Welcome/Home Fragment - Landing page with app introduction
 * Displays app features and provides navigation to main currencies
 */
public class WelcomeFragment extends Fragment {

    private MaterialButton btnViewMainCurrencies;
    private TextView txtLastUpdate;
    private OnFragmentInteractionListener listener;

    public interface OnFragmentInteractionListener {
        void onViewMainCurrenciesClicked();
        String getLastUpdateTime();
    }

    public WelcomeFragment() {
        // Required empty public constructor
    }

    public static WelcomeFragment newInstance() {
        return new WelcomeFragment();
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_welcome, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // Initialize views
        btnViewMainCurrencies = view.findViewById(R.id.btnViewMainCurrencies);
        txtLastUpdate = view.findViewById(R.id.txtLastUpdateWelcome);

        // Setup button click listener
        btnViewMainCurrencies.setOnClickListener(v -> {
            if (listener != null) {
                listener.onViewMainCurrenciesClicked();
            }
        });

        updateLastUpdateTime();
    }

    public void setListener(OnFragmentInteractionListener listener) {
        this.listener = listener;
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

