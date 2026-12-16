package com.example.apirest;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

import com.example.apirest.common.EdgeToEdgeHelper;
import com.example.apirest.electricity.ElectricityActivity;
import com.example.apirest.photos.PhotosActivity;
import com.example.apirest.tutorial.PostsActivity;
import com.example.apirest.zippopotam.ZippopotamActivity;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        EdgeToEdgeHelper.setup(this, R.id.main);

        findViewById(R.id.card_electricity).setOnClickListener(v ->
                startActivity(new Intent(this, ElectricityActivity.class)));

        findViewById(R.id.card_tutorial_posts).setOnClickListener(v ->
                startActivity(new Intent(this, PostsActivity.class)));

        findViewById(R.id.card_zippopotam).setOnClickListener(v ->
                startActivity(new Intent(this, ZippopotamActivity.class)));

        findViewById(R.id.card_photos).setOnClickListener(v ->
                startActivity(new Intent(this, PhotosActivity.class)));
    }
}
