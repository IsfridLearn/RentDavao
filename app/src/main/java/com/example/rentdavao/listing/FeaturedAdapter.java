package com.example.rentdavao.listing;

import android.annotation.SuppressLint;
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
import java.util.function.Consumer;

/** The swipeable carousel on Home. Each page comes from item_featured_card.xml. */
public class FeaturedAdapter extends RecyclerView.Adapter<FeaturedAdapter.ViewHolder> {

    private final List<Listing> listings = new ArrayList<>();
    private final Consumer<Listing> onListingClick;

    public FeaturedAdapter(Consumer<Listing> onListingClick) {
        this.onListingClick = onListingClick;
    }

    @SuppressLint("NotifyDataSetChanged")
    public void setListings(List<Listing> newListings) {
        List<Listing> copy = new ArrayList<>(newListings);
        listings.clear();
        listings.addAll(copy);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new ViewHolder(LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_featured_card, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Listing listing = listings.get(position);
        holder.photo.setImageBitmap(ImageCompressor.decode(listing.imageData));
        holder.title.setText(listing.title);
        holder.location.setText(listing.location);
        holder.price.setText(PriceText.format(holder.itemView.getContext(), listing.price,
                listing.rentalPeriod));
        holder.itemView.setOnClickListener(v -> onListingClick.accept(listing));
    }

    @Override
    public int getItemCount() {
        return listings.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        final ImageView photo;
        final TextView title;
        final TextView location;
        final TextView price;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            photo = itemView.findViewById(R.id.photo);
            title = itemView.findViewById(R.id.title);
            location = itemView.findViewById(R.id.location);
            price = itemView.findViewById(R.id.price);
        }
    }
}
