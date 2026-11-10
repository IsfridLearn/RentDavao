package com.example.rentdavao.listing;

import android.annotation.SuppressLint;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.DecelerateInterpolator;
import android.view.animation.OvershootInterpolator;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.rentdavao.R;
import com.example.rentdavao.model.Listing;
import com.example.rentdavao.util.Favorites;
import com.example.rentdavao.util.ImageCompressor;
import com.example.rentdavao.util.PriceText;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/** Turns each Listing into one card from item_listing_card.xml. */
public class ListingAdapter extends RecyclerView.Adapter<ListingAdapter.ViewHolder> {

    private static final int ENTER_DURATION_MS = 320;
    private static final int ENTER_STAGGER_MS = 60;
    private static final int MAX_STAGGERED_ITEMS = 6;
    private static final float ENTER_OFFSET_DP = 18;

    private final List<Listing> listings = new ArrayList<>();
    private final Consumer<Listing> onListingClick;
    private int lastAnimatedPosition = -1;

    public ListingAdapter(Consumer<Listing> onListingClick) {
        this.onListingClick = onListingClick;
    }

    @SuppressLint("NotifyDataSetChanged")
    public void setListings(List<Listing> newListings) {
        listings.clear();
        listings.addAll(newListings);
        lastAnimatedPosition = -1;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_listing_card, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Listing listing = listings.get(position);
        Context context = holder.itemView.getContext();
        holder.photo.setImageBitmap(ImageCompressor.decode(listing.imageData));
        holder.title.setText(listing.title);
        holder.location.setText(listing.location);
        holder.price.setText(PriceText.format(context, listing.price, listing.rentalPeriod));
        holder.showFavorite(Favorites.contains(context, listing.id));
        holder.favorite.setOnClickListener(v -> {
            holder.showFavorite(Favorites.toggle(context, listing.id));
            holder.popHeart();
        });
        holder.itemView.setOnClickListener(v -> onListingClick.accept(listing));
        animateEntrance(holder, position);
    }

    /** Cards fade and slide up the first time they appear, one slightly after another. */
    private void animateEntrance(ViewHolder holder, int position) {
        holder.itemView.animate().cancel();
        holder.itemView.setAlpha(1f);
        holder.itemView.setTranslationY(0f);
        if (position <= lastAnimatedPosition) {
            return;
        }
        lastAnimatedPosition = position;
        float offset = ENTER_OFFSET_DP
                * holder.itemView.getResources().getDisplayMetrics().density;
        holder.itemView.setAlpha(0f);
        holder.itemView.setTranslationY(offset);
        holder.itemView.animate()
                .alpha(1f)
                .translationY(0f)
                .setStartDelay((long) Math.min(position, MAX_STAGGERED_ITEMS) * ENTER_STAGGER_MS)
                .setDuration(ENTER_DURATION_MS)
                .setInterpolator(new DecelerateInterpolator())
                .start();
    }

    @Override
    public int getItemCount() {
        return listings.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        final ImageView photo;
        final ImageButton favorite;
        final TextView title;
        final TextView location;
        final TextView price;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            photo = itemView.findViewById(R.id.photo);
            favorite = itemView.findViewById(R.id.favorite);
            title = itemView.findViewById(R.id.title);
            location = itemView.findViewById(R.id.location);
            price = itemView.findViewById(R.id.price);
        }

        void showFavorite(boolean isFavorite) {
            favorite.setImageResource(
                    isFavorite ? R.drawable.ic_favorite : R.drawable.ic_favorite_border);
            favorite.setContentDescription(itemView.getContext().getString(
                    isFavorite ? R.string.remove_favorite : R.string.add_favorite));
        }

        void popHeart() {
            favorite.setScaleX(0.7f);
            favorite.setScaleY(0.7f);
            favorite.animate().scaleX(1f).scaleY(1f).setDuration(260)
                    .setInterpolator(new OvershootInterpolator(3f)).start();
        }
    }
}
