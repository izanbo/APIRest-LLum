package com.example.apirest.photos;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ImageView;
import android.widget.ListView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;
import com.example.apirest.R;
import com.example.apirest.common.EdgeToEdgeHelper;
import com.example.apirest.common.RetrofitClient;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * Activity 2 (Voluntary): fetches photos from JSONPlaceholder, lists them in a ListView,
 * and shows the full image from its URL when selected.
 */
public class PhotosActivity extends AppCompatActivity {

    private static final int MAX_PHOTOS = 100;

    private final ArrayList<Photo> photoList = new ArrayList<>();
    private PhotoAdapter adapter;
    private ProgressBar progressBar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_photos);
        EdgeToEdgeHelper.setup(this, R.id.photos_root);
        EdgeToEdgeHelper.setupBackToolbar(this, R.id.toolbar);

        progressBar = findViewById(R.id.progress_bar);
        ListView list = findViewById(R.id.list);

        adapter = new PhotoAdapter(this, photoList);
        list.setAdapter(adapter);
        list.setOnItemClickListener((parent, view, position, id) -> {
            Photo photo = photoList.get(position);
            showPhotoDialog(photo);
        });

        loadPhotos();
    }

    private void loadPhotos() {
        progressBar.setVisibility(View.VISIBLE);
        PhotoService service = RetrofitClient.createService(PhotoService.BASE_URL, PhotoService.class);
        service.getPhotos().enqueue(new Callback<List<Photo>>() {
            @Override
            public void onResponse(@NonNull Call<List<Photo>> call, @NonNull Response<List<Photo>> response) {
                progressBar.setVisibility(View.GONE);
                if (!response.isSuccessful() || response.body() == null) {
                    Toast.makeText(PhotosActivity.this,
                            getString(R.string.error_http, response.code()),
                            Toast.LENGTH_SHORT).show();
                    return;
                }

                photoList.clear();
                List<Photo> body = response.body();
                int limit = Math.min(body.size(), MAX_PHOTOS);
                for (int i = 0; i < limit; i++) {
                    photoList.add(body.get(i));
                }
                adapter.notifyDataSetChanged();
            }

            @Override
            public void onFailure(@NonNull Call<List<Photo>> call, @NonNull Throwable t) {
                progressBar.setVisibility(View.GONE);
                Toast.makeText(PhotosActivity.this,
                        getString(R.string.error_network, t.getLocalizedMessage()),
                        Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void showPhotoDialog(Photo photo) {
        View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_photo_preview, null);
        ImageView imageView = dialogView.findViewById(R.id.dialog_photo_image);
        TextView urlText = dialogView.findViewById(R.id.dialog_photo_url);

        urlText.setText(photo.getUrl());
        Glide.with(this)
                .load(photo.getUrl())
                .placeholder(android.R.drawable.ic_menu_gallery)
                .error(android.R.drawable.ic_menu_report_image)
                .into(imageView);

        new MaterialAlertDialogBuilder(this)
                .setTitle(getString(R.string.photo_title_format, photo.getId(), photo.getTitle()))
                .setView(dialogView)
                .setPositiveButton(R.string.open_in_browser, (d, w) -> {
                    Intent browserIntent = new Intent(Intent.ACTION_VIEW, Uri.parse(photo.getUrl()));
                    startActivity(browserIntent);
                })
                .setNegativeButton(android.R.string.ok, null)
                .show();
    }
}
