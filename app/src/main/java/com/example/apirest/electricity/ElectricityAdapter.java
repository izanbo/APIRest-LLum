package com.example.apirest.electricity;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;

import com.example.apirest.R;

import java.util.List;
import java.util.Locale;

/**
 * Custom ListView adapter displaying each hour's PVPC price in EUR/kWh and EUR/MWh
 * with relative color coding across the day's price range.
 */
public class ElectricityAdapter extends ArrayAdapter<HourlyPrice> {

    private double minPrice = 0.0;
    private double maxPrice = 0.0;

    public ElectricityAdapter(@NonNull Context context, @NonNull List<HourlyPrice> prices) {
        super(context, 0, prices);
    }

    public void updateRange(List<HourlyPrice> prices) {
        if (prices.isEmpty()) {
            minPrice = 0.0;
            maxPrice = 0.0;
            return;
        }
        minPrice = Double.MAX_VALUE;
        maxPrice = Double.MIN_VALUE;
        for (HourlyPrice p : prices) {
            minPrice = Math.min(minPrice, p.getPcbMwh());
            maxPrice = Math.max(maxPrice, p.getPcbMwh());
        }
    }

    @NonNull
    @Override
    public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
        ViewHolder holder;
        if (convertView == null) {
            convertView = LayoutInflater.from(getContext()).inflate(R.layout.item_electricity_hour, parent, false);
            holder = new ViewHolder(convertView);
            convertView.setTag(holder);
        } else {
            holder = (ViewHolder) convertView.getTag();
        }

        HourlyPrice item = getItem(position);
        if (item != null) {
            holder.hourText.setText(getContext().getString(R.string.electricity_hour_format, item.getHour()));
            holder.kwhText.setText(String.format(Locale.getDefault(), "%.4f €/kWh", item.getPcbKwh()));
            holder.mwhText.setText(String.format(Locale.getDefault(), "%.2f €/MWh", item.getPcbMwh()));
            holder.kwhText.setTextColor(resolvePriceColor(item.getPcbMwh()));
        }
        return convertView;
    }

    private int resolvePriceColor(double priceMwh) {
        double span = maxPrice - minPrice;
        if (span <= 0.001) {
            return ContextCompat.getColor(getContext(), R.color.price_medium);
        }
        double ratio = (priceMwh - minPrice) / span;
        if (ratio < 0.33) {
            return ContextCompat.getColor(getContext(), R.color.price_low);
        } else if (ratio < 0.66) {
            return ContextCompat.getColor(getContext(), R.color.price_medium);
        } else {
            return ContextCompat.getColor(getContext(), R.color.price_high);
        }
    }

    private static class ViewHolder {
        final TextView hourText;
        final TextView kwhText;
        final TextView mwhText;

        ViewHolder(View view) {
            hourText = view.findViewById(R.id.hour_range_text);
            kwhText = view.findViewById(R.id.price_kwh_text);
            mwhText = view.findViewById(R.id.price_mwh_text);
        }
    }
}
