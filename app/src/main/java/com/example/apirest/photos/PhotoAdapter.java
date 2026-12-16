package com.example.apirest.photos;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.bumptech.glide.Glide;
import com.example.apirest.R;

import java.util.List;

/**
 * Custom ListView adapter that renders a photo thumbnail, title, and URL.
 */
public class PhotoAdapter extends ArrayAdapter<Photo> {

    public PhotoAdapter(@NonNull Context context, @NonNull List<Photo> photos) {
        super(context, 0, photos);
    }

    @NonNull
    @Override
    public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
        ViewHolder holder;
        if (convertView == null) {
            convertView = LayoutInflater.from(getContext()).inflate(R.layout.item_photo, parent, false);
            holder = new ViewHolder(convertView);
            convertView.setTag(holder);
        } else {
            holder = (ViewHolder) convertView.getTag();
        }

        Photo photo = getItem(position);
        if (photo != null) {
            holder.title.setText(getContext().getString(R.string.photo_title_format, photo.getId(), photo.getTitle()));
            holder.url.setText(photo.getUrl());
            Glide.with(getContext())
                    .load(photo.getThumbnailUrl())
                    .placeholder(android.R.drawable.ic_menu_gallery)
                    .error(android.R.drawable.ic_menu_report_image)
                    .centerCrop()
                    .into(holder.thumbnail);
        }
        return convertView;
    }

    private static class ViewHolder {
        final ImageView thumbnail;
        final TextView title;
        final TextView url;

        ViewHolder(View view) {
            thumbnail = view.findViewById(R.id.photo_thumbnail);
            title = view.findViewById(R.id.photo_title);
            url = view.findViewById(R.id.photo_url);
        }
    }
}
