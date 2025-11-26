package com.example.emaan.adapters;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.engine.DiskCacheStrategy;
import com.example.emaan.R;
import com.example.emaan.models.ExchangeRate;
import com.example.emaan.utils.CircleClipHelper;
import com.example.emaan.utils.CountryFlags;
import com.google.android.material.card.MaterialCardView;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * RecyclerView Adapter for displaying exchange rates
 * Includes color coding based on rate strength
 */
public class ExchangeRateAdapter extends RecyclerView.Adapter<ExchangeRateAdapter.ViewHolder> {

    private List<ExchangeRate> exchangeRates;
    private OnItemClickListener listener;

    // Color scheme for different rate strengths
    private static final int[] COLORS = {
        Color.parseColor("#FFE0B2"),  // Light Orange - < 1.0
        Color.parseColor("#C8E6C9"),  // Light Green - 1.0-5.0
        Color.parseColor("#B3E5FC"),  // Light Blue - 5.0-10.0
        Color.parseColor("#F8BBD0")   // Light Pink - > 10.0
    };

    public interface OnItemClickListener {
        void onItemClick(ExchangeRate rate);
    }

    public ExchangeRateAdapter() {
        this.exchangeRates = new ArrayList<>();
        // Enable stable IDs for better performance with large lists
        setHasStableIds(true);
    }

    public void setOnItemClickListener(OnItemClickListener listener) {
        this.listener = listener;
    }

    public void setExchangeRates(List<ExchangeRate> rates) {
        this.exchangeRates = rates != null ? rates : new ArrayList<>();
        notifyDataSetChanged();
    }

    /**
     * Update adapter data (alias for setExchangeRates)
     */
    public void updateData(List<ExchangeRate> rates) {
        setExchangeRates(rates);
    }

    public void clearRates() {
        this.exchangeRates.clear();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_exchange_rate, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        ExchangeRate rate = exchangeRates.get(position);
        holder.bind(rate, listener);
    }

    @Override
    public int getItemCount() {
        return exchangeRates.size();
    }
    
    @Override
    public long getItemId(int position) {
        // Use currency code hash as stable ID for better performance
        return exchangeRates.get(position).getCurrencyCode().hashCode();
    }

    class ViewHolder extends RecyclerView.ViewHolder {
        private MaterialCardView cardView;
        private View flagContainer;
        private ImageView imgFlag;
        private TextView txtCurrencyCode;
        private TextView txtCountry;
        private TextView txtRate;
        private TextView txtCurrencyName;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            cardView = (MaterialCardView) itemView.findViewById(R.id.cardView);
            flagContainer = itemView.findViewById(R.id.flagContainer);
            imgFlag = itemView.findViewById(R.id.imgFlag);
            txtCurrencyCode = itemView.findViewById(R.id.txtCurrencyCode);
            txtCountry = itemView.findViewById(R.id.txtCountry);
            txtRate = itemView.findViewById(R.id.txtRate);
            txtCurrencyName = itemView.findViewById(R.id.txtCurrencyName);
            
            // Apply circular clipping to flag container
            if (flagContainer != null) {
                CircleClipHelper.applyCircleClip(flagContainer);
            }
        }

        public void bind(final ExchangeRate rate, final OnItemClickListener listener) {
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
            
            // Display currency code
            txtCurrencyCode.setText(rate.getCurrencyCode());
            
            // Display country name as tag
            txtCountry.setText(rate.getCountry());
            
            // Display exchange rate with currency symbols (GBP £ on left, target currency on right)
            String currencySymbol = CountryFlags.getCurrencySymbol(rate.getCurrencyCode());
            txtRate.setText(String.format(Locale.getDefault(), "1 GBP £ = %.4f %s", 
                    rate.getRate(), currencySymbol));
            
            // Display currency full name
            txtCurrencyName.setText(rate.getCurrencyName());

            // Apply color-coded background based on rate value
            // Only two colors: Red or Green
            // Lower values (< 1.2) = Light Red
            // Higher values (>= 1.2) = Light Green
            double rateValue = rate.getRate();
            int backgroundColor;
            int strokeColor;
            
            if (rateValue < 1.2) {
                // Lower value - Light Red background
                backgroundColor = ContextCompat.getColor(itemView.getContext(), R.color.rate_card_decrease);
                strokeColor = ContextCompat.getColor(itemView.getContext(), R.color.rate_border_decrease);
            } else {
                // Higher value - Light Green background
                backgroundColor = ContextCompat.getColor(itemView.getContext(), R.color.rate_card_increase);
                strokeColor = ContextCompat.getColor(itemView.getContext(), R.color.rate_border_increase);
            }
            
            cardView.setCardBackgroundColor(backgroundColor);
            cardView.setStrokeColor(strokeColor);
            cardView.setStrokeWidth(4); // 4dp stroke width

            // Set click listener
            itemView.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onItemClick(rate);
                }
            });
        }
    }
}

