package com.example.apirest.electricity;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ListView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.example.apirest.R;
import com.example.apirest.common.EdgeToEdgeHelper;
import com.example.apirest.common.RetrofitClient;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * Mandatory Activity (PER ENTREGAR):
 * Checks device date against SharedPreferences last update date.
 * If equal, displays the 24 hourly electricity prices from local SQLite DB.
 * Otherwise, fetches prices from the Ministry/ESIOS API, updates SQLite and SharedPreferences.
 */
public class ElectricityActivity extends AppCompatActivity {

    private static final String PREFS_NAME = "electricity_prefs";
    private static final String KEY_LAST_UPDATE_DATE = "last_update_date";

    private ElectricityDbHelper dbHelper;
    private SharedPreferences prefs;

    private TextView statusSourceText;
    private TextView statusDatesText;
    private ProgressBar progressBar;

    private final ArrayList<HourlyPrice> priceList = new ArrayList<>();
    private ElectricityAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_electricity);
        EdgeToEdgeHelper.setup(this, R.id.electricity_root);
        EdgeToEdgeHelper.setupBackToolbar(this, R.id.toolbar);

        dbHelper = new ElectricityDbHelper(this);
        prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);

        statusSourceText = findViewById(R.id.electricity_status_source);
        statusDatesText = findViewById(R.id.electricity_status_dates);
        progressBar = findViewById(R.id.progress_bar);
        Button clearCacheButton = findViewById(R.id.electricity_refresh_btn);
        ListView listView = findViewById(R.id.list);

        adapter = new ElectricityAdapter(this, priceList);
        listView.setAdapter(adapter);

        clearCacheButton.setOnClickListener(v -> {
            prefs.edit().remove(KEY_LAST_UPDATE_DATE).apply();
            dbHelper.clearAll();
            loadPrices();
        });

        loadPrices();
    }

    @Override
    protected void onDestroy() {
        dbHelper.close();
        super.onDestroy();
    }

    private void loadPrices() {
        String deviceDate = getDeviceDate();
        String savedDate = prefs.getString(KEY_LAST_UPDATE_DATE, "");

        if (deviceDate.equals(savedDate)) {
            List<HourlyPrice> cached = dbHelper.getPricesForDate(deviceDate);
            if (!cached.isEmpty()) {
                displayPrices(cached, true, deviceDate, savedDate);
                return;
            }
        }

        fetchFromApi(deviceDate, savedDate);
    }

    private void fetchFromApi(String deviceDate, String previousSavedDate) {
        progressBar.setVisibility(View.VISIBLE);
        statusSourceText.setText(R.string.electricity_loading_api);
        statusDatesText.setText(getString(R.string.electricity_dates_format,
                deviceDate,
                previousSavedDate.isEmpty() ? getString(R.string.electricity_never) : previousSavedDate));

        EsiosService service = RetrofitClient.createService(EsiosService.BASE_URL, EsiosService.class);
        service.getPvpcPrices("es", deviceDate).enqueue(new Callback<EsiosResponse>() {
            @Override
            public void onResponse(@NonNull Call<EsiosResponse> call, @NonNull Response<EsiosResponse> response) {
                progressBar.setVisibility(View.GONE);
                if (!response.isSuccessful() || response.body() == null || response.body().getPvpc() == null) {
                    Toast.makeText(ElectricityActivity.this,
                            getString(R.string.error_http, response.code()),
                            Toast.LENGTH_SHORT).show();
                    return;
                }

                List<HourlyPrice> parsed = parseEntries(deviceDate, response.body().getPvpc());
                if (parsed.isEmpty()) {
                    Toast.makeText(ElectricityActivity.this,
                            R.string.electricity_empty_api,
                            Toast.LENGTH_SHORT).show();
                    return;
                }

                dbHelper.savePricesForDate(deviceDate, parsed);
                prefs.edit().putString(KEY_LAST_UPDATE_DATE, deviceDate).apply();
                displayPrices(parsed, false, deviceDate, deviceDate);
            }

            @Override
            public void onFailure(@NonNull Call<EsiosResponse> call, @NonNull Throwable t) {
                progressBar.setVisibility(View.GONE);
                Toast.makeText(ElectricityActivity.this,
                        getString(R.string.error_network, t.getLocalizedMessage()),
                        Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void displayPrices(List<HourlyPrice> prices, boolean fromLocalDb, String deviceDate, String savedDate) {
        priceList.clear();
        priceList.addAll(prices);
        adapter.updateRange(priceList);
        adapter.notifyDataSetChanged();

        statusSourceText.setText(fromLocalDb
                ? R.string.electricity_source_db
                : R.string.electricity_source_api);
        statusDatesText.setText(getString(R.string.electricity_dates_format, deviceDate, savedDate));
    }

    private List<HourlyPrice> parseEntries(String date, List<EsiosResponse.PvpcEntry> entries) {
        List<HourlyPrice> result = new ArrayList<>(entries.size());
        for (EsiosResponse.PvpcEntry entry : entries) {
            double pcb = parseSpanishDecimal(entry.getPcb());
            double cym = parseSpanishDecimal(entry.getCym());
            result.add(new HourlyPrice(date, entry.getHora(), pcb, cym));
        }
        return result;
    }

    private static double parseSpanishDecimal(String raw) {
        if (raw == null || raw.trim().isEmpty()) {
            return 0.0;
        }
        try {
            return Double.parseDouble(raw.trim().replace(',', '.'));
        } catch (NumberFormatException e) {
            return 0.0;
        }
    }

    private static String getDeviceDate() {
        return new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(new Date());
    }
}
