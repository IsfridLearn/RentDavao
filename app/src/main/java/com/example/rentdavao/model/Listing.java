package com.example.rentdavao.model;

import com.google.firebase.database.Exclude;

/** One rental listing, matching what is stored under listings/{id} in the database. */
public class Listing {

    /** The database key. It is the name of the entry, so it isn't stored inside it. */
    @Exclude
    public String id;

    public String ownerUID;
    public String title;
    public String description;
    public String category;
    public double price;
    public String rentalPeriod;
    public String location;
    public String contactNumber;
    /** The compressed photo, stored as text because Firebase Storage needs a paid plan. */
    public String imageData;
    public boolean availability;
    public long createdAt;
    public long updatedAt;

    /** Firebase needs an empty constructor to rebuild a Listing from the database. */
    public Listing() {
    }
}
