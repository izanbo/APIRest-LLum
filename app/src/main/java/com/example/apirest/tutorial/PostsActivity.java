package com.example.apirest.tutorial;

import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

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
 * Tutorial activity (pages 1-8): displays the first 50 posts from JSONPlaceholder in a ListView.
 */
public class PostsActivity extends AppCompatActivity {

    private static final int MAX_POSTS = 50;

    private final ArrayList<String> titles = new ArrayList<>();
    private final ArrayList<Post> loadedPosts = new ArrayList<>();
    private ArrayAdapter<String> arrayAdapter;
    private ProgressBar progressBar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_posts);
        EdgeToEdgeHelper.setup(this, R.id.posts_root);
        EdgeToEdgeHelper.setupBackToolbar(this, R.id.toolbar);

        progressBar = findViewById(R.id.progress_bar);
        ListView list = findViewById(R.id.list);

        arrayAdapter = new ArrayAdapter<>(this, R.layout.item_simple_dark, titles);
        list.setAdapter(arrayAdapter);
        list.setOnItemClickListener((parent, view, position, id) -> {
            if (position < loadedPosts.size()) {
                Post post = loadedPosts.get(position);
                new MaterialAlertDialogBuilder(this)
                        .setTitle("#" + post.getId() + " - " + post.getTitle())
                        .setMessage(post.getBody())
                        .setPositiveButton(android.R.string.ok, null)
                        .show();
            }
        });

        getPosts();
    }

    private void getPosts() {
        progressBar.setVisibility(View.VISIBLE);
        PostService postService = RetrofitClient.createService(PostService.BASE_URL, PostService.class);
        Call<List<Post>> call = postService.getPost();

        call.enqueue(new Callback<List<Post>>() {
            @Override
            public void onResponse(@NonNull Call<List<Post>> call, @NonNull Response<List<Post>> response) {
                progressBar.setVisibility(View.GONE);
                if (!response.isSuccessful() || response.body() == null) {
                    Toast.makeText(PostsActivity.this,
                            getString(R.string.error_http, response.code()),
                            Toast.LENGTH_SHORT).show();
                    return;
                }

                titles.clear();
                loadedPosts.clear();
                List<Post> posts = response.body();
                int limit = Math.min(posts.size(), MAX_POSTS);
                for (int i = 0; i < limit; i++) {
                    Post post = posts.get(i);
                    loadedPosts.add(post);
                    titles.add(post.getTitle());
                }
                arrayAdapter.notifyDataSetChanged();
            }

            @Override
            public void onFailure(@NonNull Call<List<Post>> call, @NonNull Throwable t) {
                progressBar.setVisibility(View.GONE);
                Toast.makeText(PostsActivity.this,
                        getString(R.string.error_network, t.getLocalizedMessage()),
                        Toast.LENGTH_SHORT).show();
            }
        });
    }
}
