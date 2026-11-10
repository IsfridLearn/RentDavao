package com.example.rentdavao.listing;

import android.annotation.SuppressLint;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.rentdavao.R;
import com.example.rentdavao.model.Listing;
import com.example.rentdavao.util.ImageCompressor;
import com.example.rentdavao.util.PriceText;

import java.util.ArrayList;
import java.util.List;

/** Turns each of the user's listings into one row from item_my_listing.xml. */
public class MyListingAdapter extends RecyclerView.Adapter<MyListingAdapter.ViewHolder> {

    public interface Actions {
        void onEdit(Listing listing);

        void onDelete(Listing listing);
    }

    private final List<Listing> listings = new ArrayList<>();
    private final Actions actions;

    public MyListingAdapter(Actions actions) {
        this.actions = actions;
    }

    @SuppressLint("NotifyDataSetChanged")
    public void setListings(List<Listing> newListings) {
        listings.clear();
        listings.addAll(newListings);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_my_listing, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Listing listing = listings.get(position);
        Context context = holder.itemView.getContext();
        holder.photo.setImageBitmap(ImageCompressor.decode(listing.imageData));
        holder.title.setText(listing.title);
        holder.price.setText(PriceText.format(context, listing.price, listing.rentalPeriod));
        holder.status.setText(listing.availability
                ? R.string.status_available : R.string.status_rented);
        holder.editButton.setOnClickListener(v -> actions.onEdit(listing));
        holder.deleteButton.setOnClickListener(v -> actions.onDelete(listing));
    }

    @Override
    public int getItemCount() {
        return listings.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        final ImageView photo;
        final TextView title;
        final TextView price;
        final TextView status;
        final View editButton;
        final View deleteButton;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            photo = itemView.findViewById(R.id.photo);
            title = itemView.findViewById(R.id.title);
            price = itemView.findViewById(R.id.price);
            status = itemView.findViewById(R.id.status);
            editButton = itemView.findViewById(R.id.editButton);
            deleteButton = itemView.findViewById(R.id.deleteButton);
        }
    }
}
