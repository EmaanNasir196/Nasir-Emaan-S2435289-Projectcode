package com.example.emaan.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.engine.DiskCacheStrategy;
import com.example.emaan.R;
import com.example.emaan.models.ExchangeRate;
import com.example.emaan.utils.CircleClipHelper;
import com.example.emaan.utils.CountryFlags;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Adapter for beautiful currency selection list with glass cards
 */
public class CurrencySelectionAdapter extends RecyclerView.Adapter<CurrencySelectionAdapter.ViewHolder> {

    private List<ExchangeRate> currencies;
    private List<ExchangeRate> filteredCurrencies;
    private OnCurrencySelectedListener listener;

    public interface OnCurrencySelectedListener {
        void onCurrencySelected(ExchangeRate rate);
    }

    public CurrencySelectionAdapter() {
        this.currencies = new ArrayList<>();
        this.filteredCurrencies = new ArrayList<>();
    }

    public void setCurrencies(List<ExchangeRate> currencies) {
        this.currencies = currencies;
        this.filteredCurrencies = new ArrayList<>(currencies);
        notifyDataSetChanged();
    }

    public void setOnCurrencySelectedListener(OnCurrencySelectedListener listener) {
        this.listener = listener;
    }

    public void filter(String query) {
        filteredCurrencies.clear();
        
        if (query == null || query.trim().isEmpty()) {
            filteredCurrencies.addAll(currencies);
        } else {
            String lowerQuery = query.toLowerCase(Locale.getDefault());
            for (ExchangeRate rate : currencies) {
                if (rate.getCurrencyCode().toLowerCase(Locale.getDefault()).contains(lowerQuery) ||
                    rate.getCurrencyName().toLowerCase(Locale.getDefault()).contains(lowerQuery) ||
                    rate.getCountry().toLowerCase(Locale.getDefault()).contains(lowerQuery)) {
                    filteredCurrencies.add(rate);
                }
            }
        }
        
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_currency_selection, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        ExchangeRate rate = filteredCurrencies.get(position);
        holder.bind(rate);
    }

    @Override
    public int getItemCount() {
        return filteredCurrencies.size();
    }

    class ViewHolder extends RecyclerView.ViewHolder {
        private final View flagContainer;
        private final ImageView imgFlag;
        private final TextView txtCurrencyCode;
        private final TextView txtCurrencyName;
        private final TextView txtRate;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            flagContainer = itemView.findViewById(R.id.selectionFlagContainer);
            imgFlag = itemView.findViewById(R.id.imgSelectionFlag);
            txtCurrencyCode = itemView.findViewById(R.id.txtSelectionCurrencyCode);
            txtCurrencyName = itemView.findViewById(R.id.txtSelectionCurrencyName);
            txtRate = itemView.findViewById(R.id.txtSelectionRate);
            
            // Apply circular clipping to flag container
            if (flagContainer != null) {
                CircleClipHelper.applyCircleClip(flagContainer);
            }
        }

        public void bind(ExchangeRate rate) {
            // Load flag image from Flagpedia.net with fallback to flagcdn.com
            String flagUrl = CountryFlags.getFlagUrlForCurrency(rate.getCurrencyCode());
            String fallbackUrl = CountryFlags.getFlagUrlFallback(rate.getCurrencyCode());
            
            Glide.with(itemView.getContext())
                    .load(flagUrl)
                    .diskCacheStrategy(DiskCacheStrategy.ALL)
                    .override(100, 100) // Optimize size for sharp rendering
                    .timeout(5000) // 5 second timeout
                    .placeholder(android.R.color.transparent)
                    .error(Glide.with(itemView.getContext())
                            .load(fallbackUrl)
                            .diskCacheStrategy(DiskCacheStrategy.ALL)
                            .override(100, 100)
                            .timeout(5000))
                    .into(imgFlag);
            
            txtCurrencyCode.setText(rate.getCurrencyCode());
            txtCurrencyName.setText(rate.getCurrencyName());
            
            // Display exchange rate with currency symbols (GBP £ on left, target currency on right)
            String currencySymbol = CountryFlags.getCurrencySymbol(rate.getCurrencyCode());
            txtRate.setText(String.format(Locale.getDefault(), "1 GBP £ = %.4f %s", 
                    rate.getRate(), currencySymbol));

            itemView.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onCurrencySelected(rate);
                }
            });
        }
    }
}

