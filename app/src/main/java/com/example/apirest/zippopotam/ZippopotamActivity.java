package com.example.apirest.zippopotam;

import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.text.InputType;
import android.text.TextUtils;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.ProgressBar;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.example.apirest.R;
import com.example.apirest.common.EdgeToEdgeHelper;
import com.example.apirest.common.RetrofitClient;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * Activity 1 (Voluntary): Searches Spanish towns by postal code or Catalan locality name
 * using api.zippopotam.us and opens the selected town in Google Maps.
 */
public class ZippopotamActivity extends AppCompatActivity {

    private static class PlaceDisplayItem {
        final String displayText;
        final String label;
        final String latitude;
        final String longitude;

        PlaceDisplayItem(String displayText, String label, String latitude, String longitude) {
            this.displayText = displayText;
            this.label = label;
            this.latitude = latitude;
            this.longitude = longitude;
        }
    }

    private EditText queryInput;
    private RadioGroup modeGroup;
    private ProgressBar progressBar;
    private TextView emptyView;

    private final ArrayList<String> displayList = new ArrayList<>();
    private final ArrayList<PlaceDisplayItem> items = new ArrayList<>();
    private ArrayAdapter<String> adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_zippopotam);
        EdgeToEdgeHelper.setup(this, R.id.zip_root);
        EdgeToEdgeHelper.setupBackToolbar(this, R.id.toolbar);

        queryInput = findViewById(R.id.zip_input);
        modeGroup = findViewById(R.id.zip_mode_group);
        Button searchButton = findViewById(R.id.zip_search_btn);
        progressBar = findViewById(R.id.progress_bar);
        emptyView = findViewById(R.id.zip_empty_text);
        ListView listView = findViewById(R.id.list);

        adapter = new ArrayAdapter<>(this, R.layout.item_simple_dark, displayList);
        listView.setAdapter(adapter);
        listView.setEmptyView(emptyView);

        modeGroup.setOnCheckedChangeListener((group, checkedId) -> updateInputMode(checkedId));
        updateInputMode(modeGroup.getCheckedRadioButtonId());

        searchButton.setOnClickListener(v -> performSearch());
        listView.setOnItemClickListener((parent, view, position, id) -> {
            if (position < items.size()) {
                openInGoogleMaps(items.get(position));
            }
        });
    }

    private void updateInputMode(int checkedId) {
        if (checkedId == R.id.mode_postal_code) {
            queryInput.setHint(R.string.zip_hint_cp);
            queryInput.setInputType(InputType.TYPE_CLASS_NUMBER);
        } else {
            queryInput.setHint(R.string.zip_hint_city);
            queryInput.setInputType(InputType.TYPE_CLASS_TEXT);
        }
        queryInput.setText("");
    }

    private void performSearch() {
        String query = queryInput.getText().toString().trim();
        if (TextUtils.isEmpty(query)) {
            queryInput.setError(getString(R.string.zip_error_empty));
            return;
        }

        boolean byPostalCode = modeGroup.getCheckedRadioButtonId() == R.id.mode_postal_code;
        if (byPostalCode && !query.matches("\\d{5}")) {
            queryInput.setError(getString(R.string.zip_error_cp_format));
            return;
        }

        progressBar.setVisibility(View.VISIBLE);
        ZippopotamService service = RetrofitClient.createService(ZippopotamService.BASE_URL, ZippopotamService.class);
        Call<ZipResponse> call = byPostalCode
                ? service.getByPostalCode(query)
                : service.getByCatalanCity(query.toLowerCase(Locale.ROOT));

        call.enqueue(new Callback<ZipResponse>() {
            @Override
            public void onResponse(@NonNull Call<ZipResponse> call, @NonNull Response<ZipResponse> response) {
                progressBar.setVisibility(View.GONE);
                items.clear();
                displayList.clear();

                if (response.code() == 404) {
                    adapter.notifyDataSetChanged();
                    emptyView.setText(R.string.zip_no_results);
                    return;
                }

                if (!response.isSuccessful() || response.body() == null) {
                    adapter.notifyDataSetChanged();
                    Toast.makeText(ZippopotamActivity.this,
                            getString(R.string.error_http, response.code()),
                            Toast.LENGTH_SHORT).show();
                    return;
                }

                ZipResponse body = response.body();
                List<ZipPlace> places = body.getPlaces();
                if (places == null || places.isEmpty()) {
                    adapter.notifyDataSetChanged();
                    emptyView.setText(R.string.zip_no_results);
                    return;
                }

                for (ZipPlace place : places) {
                    String cp = place.getPostCode() != null ? place.getPostCode() : body.getPostCode();
                    String state = place.getState() != null ? place.getState() : body.getState();
                    String line = getString(R.string.zip_item_format,
                            place.getPlaceName(),
                            cp != null ? cp : "-",
                            state != null ? state : "");
                    items.add(new PlaceDisplayItem(line, place.getPlaceName(), place.getLatitude(), place.getLongitude()));
                    displayList.add(line);
                }
                adapter.notifyDataSetChanged();
            }

            @Override
            public void onFailure(@NonNull Call<ZipResponse> call, @NonNull Throwable t) {
                progressBar.setVisibility(View.GONE);
                Toast.makeText(ZippopotamActivity.this,
                        getString(R.string.error_network, t.getLocalizedMessage()),
                        Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void openInGoogleMaps(PlaceDisplayItem item) {
        if (TextUtils.isEmpty(item.latitude) || TextUtils.isEmpty(item.longitude)) {
            Toast.makeText(this, R.string.zip_no_coordinates, Toast.LENGTH_SHORT).show();
            return;
        }

        Uri geoUri = Uri.parse("geo:" + item.latitude + "," + item.longitude
                + "?q=" + item.latitude + "," + item.longitude + "(" + Uri.encode(item.label) + ")");

        Intent mapIntent = new Intent(Intent.ACTION_VIEW, geoUri);
        mapIntent.setPackage("com.google.android.apps.maps");
        if (mapIntent.resolveActivity(getPackageManager()) != null) {
            startActivity(mapIntent);
            return;
        }

        Intent genericMapIntent = new Intent(Intent.ACTION_VIEW, geoUri);
        if (genericMapIntent.resolveActivity(getPackageManager()) != null) {
            startActivity(genericMapIntent);
            return;
        }

        Uri webMapsUri = Uri.parse("https://www.google.com/maps/search/?api=1&query="
                + item.latitude + "," + item.longitude);
        try {
            startActivity(new Intent(Intent.ACTION_VIEW, webMapsUri));
        } catch (ActivityNotFoundException e) {
            Toast.makeText(this, R.string.zip_no_maps_app, Toast.LENGTH_SHORT).show();
        }
    }
}
