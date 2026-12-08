package com.example.unistayy;

import android.app.Activity;
import android.content.Intent;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

public class AccommodationDetailsActivity extends Activity {

    TextView tvName, tvLocation, tvPrice;
    TextView tvRoomType, tvDescription, tvFacilities;
    TextView tvAvailability, tvLandlord;

    Button btnContact, btnMessage, btnBack, btnFavourite, btnCompare;

    Accommodation accommodation;
    DatabaseHelper database;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_accommodation_details);

        database = new DatabaseHelper(this);
        NotificationHelper.requestPermissionIfNeeded(this);

        accommodation = (Accommodation)
                getIntent().getSerializableExtra("accommodation");

        if (accommodation == null) {
            Toast.makeText(this,
                    "Accommodation information is unavailable",
                    Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        tvName = findViewById(R.id.tvName);
        tvLocation = findViewById(R.id.tvLocation);
        tvPrice = findViewById(R.id.tvPrice);
        tvRoomType = findViewById(R.id.tvRoomType);
        tvDescription = findViewById(R.id.tvDescription);
        tvFacilities = findViewById(R.id.tvFacilities);
        tvAvailability = findViewById(R.id.tvAvailability);
        tvLandlord = findViewById(R.id.tvLandlord);

        btnContact = findViewById(R.id.btnContact);
        btnMessage = findViewById(R.id.btnMessage);
        btnBack = findViewById(R.id.btnBack);
        btnFavourite = findViewById(R.id.btnFavourite);
        btnCompare = findViewById(R.id.btnCompare);

        displayDetails();
        updateFavouriteButton();

        if (btnFavourite != null) {
            btnFavourite.setOnClickListener(v -> {
                FavouriteManager.toggleFavourite(this, accommodation.id);
                updateFavouriteButton();
            });
        }

        if (btnCompare != null) {
            btnCompare.setOnClickListener(v -> {
                boolean added = CompareManager.addItem(this, accommodation.id);

                if (added) {
                    btnCompare.setText("UPDATE COMPARE LIST");
                    Toast.makeText(this,
                            "Comparison list updated",
                            Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(this,
                            "You can compare a maximum of 3 properties",
                            Toast.LENGTH_LONG).show();
                }
            });
        }

        View btnMap = findViewById(R.id.btnMap);
        if (btnMap != null) {
            btnMap.setOnClickListener(v -> openMap());
        }

        if (btnBack != null) {
            btnBack.setOnClickListener(v -> finish());
        }

        if (btnContact != null) {
            btnContact.setOnClickListener(v -> contactLandlord());
        }

        if (btnMessage != null) {
            btnMessage.setOnClickListener(v -> openChatWithLandlord());
        }
    }

    private void displayDetails() {
        tvName.setText(accommodation.name);
        tvLocation.setText(accommodation.location);
        tvPrice.setText("RM " + accommodation.price + " / month");
        tvRoomType.setText(accommodation.roomType);
        tvDescription.setText(accommodation.description);
        tvFacilities.setText(accommodation.facilities);
        tvAvailability.setText(accommodation.availability);
        tvLandlord.setText(accommodation.landlordName);
    }

    private void contactLandlord() {
        String phone = accommodation.landlordPhone;

        if (phone == null || phone.trim().isEmpty()) {
            Toast.makeText(this,
                    "Landlord contact number is unavailable",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        Intent intent = new Intent(
                Intent.ACTION_DIAL,
                Uri.parse("tel:" + phone.trim())
        );
        startActivity(intent);
    }

    private void openChatWithLandlord() {
        int studentId = SessionManager.getUserID(this);
        if (studentId == -1) {
            Toast.makeText(this,
                    "Please log in first to message the landlord.",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        int landlordId = resolveLandlordOwnerId();
        if (landlordId == -1) {
            Toast.makeText(this,
                    "Unable to locate this listing owner.",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        Intent chatIntent = new Intent(this, ChatActivity.class);
        chatIntent.putExtra("otherUserId", landlordId);
        chatIntent.putExtra("accommodationId", accommodation.id);
        chatIntent.putExtra("otherUserName", accommodation.landlordName);
        chatIntent.putExtra("propertyName", accommodation.name);
        chatIntent.putExtra("otherUserPhone", accommodation.landlordPhone);
        startActivity(chatIntent);
    }

    private int resolveLandlordOwnerId() {
        Cursor cursor = database.getAllListings();
        int ownerId = -1;
        if (cursor != null) {
            while (cursor.moveToNext()) {
                int id = cursor.getInt(cursor.getColumnIndexOrThrow("id"));
                if (id == accommodation.id) {
                    ownerId = cursor.getInt(cursor.getColumnIndexOrThrow("owner_id"));
                    break;
                }
            }
            cursor.close();
        }
        return ownerId;
    }

    private void openMap() {
        String location = accommodation.location;

        Uri uri = Uri.parse(
                "https://www.google.com/maps/search/?api=1&query="
                        + Uri.encode(location + ", Shah Alam, Selangor")
        );

        Intent intent = new Intent(Intent.ACTION_VIEW, uri);
        startActivity(intent);
    }

    private void updateFavouriteButton() {
        boolean saved = FavouriteManager.isFavourite(
                this, accommodation.id
        );

        btnFavourite.setText(
                saved ? "REMOVE FROM FAVOURITES"
                        : "SAVE TO FAVOURITES"
        );
    }
}