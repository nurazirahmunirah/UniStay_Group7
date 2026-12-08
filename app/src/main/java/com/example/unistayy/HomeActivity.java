package com.example.unistayy;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.database.Cursor;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.Locale;

public class HomeActivity extends Activity {

    EditText etSearch;
    LinearLayout listingContainer;
    Button btnFilter, btnNotifications;

    ArrayList<Accommodation> allListings;
    ArrayList<Accommodation> filteredListings;

    String selectedRoomType = "All";

    int minimumPrice = 0;
    int maximumPrice = 10000;

    final int NAVY = Color.rgb(8, 45, 97);
    final int DARK_TEXT = Color.rgb(23, 43, 69);
    final int GREY_TEXT = Color.rgb(135, 147, 163);
    final int LIGHT_GREY = Color.rgb(232, 237, 243);

    // ==========================================
    // ON CREATE
    // ==========================================

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Check student login session
        if (!SessionManager.isLoggedIn(this)
                || !"Student".equals(SessionManager.getRole(this))) {

            Intent intent = new Intent(
                    HomeActivity.this,
                    RoleSelectionActivity.class
            );

            intent.setFlags(
                    Intent.FLAG_ACTIVITY_NEW_TASK |
                            Intent.FLAG_ACTIVITY_CLEAR_TASK
            );

            startActivity(intent);
            finish();
            return;
        }

        setContentView(R.layout.activity_home);

        NotificationHelper.requestPermissionIfNeeded(this);

        // Connect UI components
        etSearch = findViewById(R.id.etSearch);
        listingContainer = findViewById(R.id.listingContainer);
        btnFilter = findViewById(R.id.btnFilter);
        btnNotifications = findViewById(R.id.btnNotifications);

        if (btnNotifications != null) {
            btnNotifications.setOnClickListener(v -> {
                Intent intent = new Intent(HomeActivity.this, NotificationsActivity.class);
                startActivity(intent);
            });
        }

        // Initialize lists
        allListings = new ArrayList<>();
        filteredListings = new ArrayList<>();

        // Load approved properties
        loadApprovedListings();
        updateNotificationBadge();

        // Search functionality
        etSearch.addTextChangedListener(new android.text.TextWatcher() {

            @Override
            public void beforeTextChanged(
                    CharSequence s,
                    int start,
                    int count,
                    int after) {
            }

            @Override
            public void onTextChanged(
                    CharSequence s,
                    int start,
                    int before,
                    int count) {

                displayListings();
            }

            @Override
            public void afterTextChanged(android.text.Editable s) {
            }
        });

        // Filter button
        btnFilter.setOnClickListener(v -> showFilterDialog());

        // Initialize bottom navigation
        setupBottomNavigation();
    }

    private void updateNotificationBadge() {
        if (btnNotifications == null) {
            return;
        }
        int studentId = SessionManager.getUserID(this);
        if (studentId == -1) {
            btnNotifications.setText("NOTIFICATIONS");
            return;
        }
        DatabaseHelper database = new DatabaseHelper(this);
        int unread = database.getUnreadNotificationCount(studentId)
                + database.getUnreadMessageCount(studentId);
        btnNotifications.setText(unread > 0 ? "NOTIFICATIONS (" + unread + ")" : "NOTIFICATIONS");
    }

    // ==========================================
    // BOTTOM NAVIGATION
    // ==========================================

    private void setupBottomNavigation() {

        // HOME
        findViewById(R.id.btnHome).setOnClickListener(v -> {
            // Already on HomeActivity
        });

        // FAVOURITES
        findViewById(R.id.btnFavourites).setOnClickListener(v -> {

            Intent intent = new Intent(
                    HomeActivity.this,
                    FavouritesActivity.class
            );

            startActivity(intent);
        });

        // COMPARE
        findViewById(R.id.btnCompare).setOnClickListener(v -> {

            Intent intent = new Intent(
                    HomeActivity.this,
                    CompareActivity.class
            );

            startActivity(intent);
        });

        // PROFILE
        findViewById(R.id.btnProfile).setOnClickListener(v -> {

            Intent intent = new Intent(
                    HomeActivity.this,
                    StudentProfileActivity.class
            );

            startActivity(intent);
        });
    }

    // ==========================================
    // REFRESH LISTINGS WHEN RETURNING
    // ==========================================

    @Override
    protected void onResume() {
        super.onResume();

        if (allListings != null
                && listingContainer != null
                && etSearch != null) {

            loadApprovedListings();
        }
        updateNotificationBadge();
    }

    // ==========================================
    // DISPLAY ACCOMMODATION LISTINGS
    // ==========================================

    private void displayListings() {

        if (listingContainer == null
                || allListings == null
                || filteredListings == null) {
            return;
        }

        listingContainer.removeAllViews();
        filteredListings.clear();

        String keyword = etSearch.getText().toString()
                .trim()
                .toLowerCase(Locale.ROOT);

        for (Accommodation item : allListings) {

            boolean matchesSearch =
                    item.name.toLowerCase(Locale.ROOT).contains(keyword)
                            || item.location.toLowerCase(Locale.ROOT).contains(keyword)
                            || item.roomType.toLowerCase(Locale.ROOT).contains(keyword);

            boolean matchesPrice =
                    item.price >= minimumPrice
                            && item.price <= maximumPrice;

            boolean matchesRoomType =
                    selectedRoomType.equals("All")
                            || item.roomType.equalsIgnoreCase(selectedRoomType);

            if (matchesSearch && matchesPrice && matchesRoomType) {
                filteredListings.add(item);
            }
        }

        // Result count
        TextView resultCount = new TextView(this);

        resultCount.setText(
                filteredListings.size() + " accommodation(s) found"
        );

        resultCount.setTextColor(GREY_TEXT);
        resultCount.setTextSize(13);
        resultCount.setPadding(0, 0, 0, 12);

        listingContainer.addView(resultCount);

        // Empty result message
        if (filteredListings.isEmpty()) {

            TextView empty = new TextView(this);

            empty.setText(
                    "No accommodation found. Try changing your search or filters."
            );

            empty.setTextColor(GREY_TEXT);
            empty.setTextSize(14);
            empty.setPadding(10, 25, 10, 25);

            listingContainer.addView(empty);

            return;
        }

        // Display property cards
        for (Accommodation item : filteredListings) {

            listingContainer.addView(
                    createPropertyCard(item)
            );
        }
    }

    // ==========================================
    // CREATE PROPERTY CARD
    // ==========================================

    private View createPropertyCard(Accommodation item) {

        LinearLayout card = new LinearLayout(this);

        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(16, 16, 16, 16);

        GradientDrawable background = new GradientDrawable();

        background.setColor(Color.WHITE);
        background.setCornerRadius(20);
        background.setStroke(1, LIGHT_GREY);

        card.setBackground(background);
        card.setElevation(3);

        LinearLayout.LayoutParams cardParams =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                );

        cardParams.setMargins(0, 0, 0, 16);

        card.setLayoutParams(cardParams);

        // Property name
        TextView name = new TextView(this);

        name.setText(item.name);
        name.setTextSize(17);
        name.setTypeface(null, Typeface.BOLD);
        name.setTextColor(DARK_TEXT);

        // Location
        TextView location = new TextView(this);

        location.setText("Location: " + item.location);
        location.setTextSize(13);
        location.setTextColor(GREY_TEXT);
        location.setPadding(0, 8, 0, 8);

        // Room type
        TextView type = new TextView(this);

        type.setText("Room type: " + item.roomType);
        type.setTextSize(13);
        type.setTextColor(DARK_TEXT);

        // Availability
        TextView availability = new TextView(this);

        availability.setText("Status: " + item.availability);
        availability.setTextSize(12);
        availability.setTextColor(Color.rgb(35, 130, 75));
        availability.setPadding(0, 8, 0, 0);

        // Price
        TextView price = new TextView(this);

        price.setText("RM " + item.price + " / month");
        price.setTextSize(17);
        price.setTypeface(null, Typeface.BOLD);
        price.setTextColor(NAVY);
        price.setPadding(0, 12, 0, 12);

        // View details button
        Button details = new Button(this);

        details.setText("VIEW DETAILS");
        details.setTextColor(Color.WHITE);
        details.setTextSize(12);

        details.setBackgroundTintList(
                android.content.res.ColorStateList.valueOf(NAVY)
        );

        details.setOnClickListener(v -> openDetails(item));

        // Add views to card
        card.addView(name);
        card.addView(location);
        card.addView(type);
        card.addView(availability);
        card.addView(price);
        card.addView(details);

        return card;
    }

    // ==========================================
    // FILTER ACCOMMODATION
    // ==========================================

    private void showFilterDialog() {

        LinearLayout layout = new LinearLayout(this);

        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(25, 15, 25, 10);

        // Minimum price
        TextView minLabel = new TextView(this);

        minLabel.setText("Minimum monthly rental (RM)");
        minLabel.setTextColor(DARK_TEXT);

        EditText minInput = new EditText(this);

        minInput.setInputType(
                android.text.InputType.TYPE_CLASS_NUMBER
        );

        minInput.setHint("Example: 300");
        minInput.setText(String.valueOf(minimumPrice));

        // Maximum price
        TextView maxLabel = new TextView(this);

        maxLabel.setText("Maximum monthly rental (RM)");
        maxLabel.setTextColor(DARK_TEXT);
        maxLabel.setPadding(0, 12, 0, 0);

        EditText maxInput = new EditText(this);

        maxInput.setInputType(
                android.text.InputType.TYPE_CLASS_NUMBER
        );

        maxInput.setHint("Example: 700");
        maxInput.setText(String.valueOf(maximumPrice));

        // Room type
        TextView roomLabel = new TextView(this);

        roomLabel.setText("Room type");
        roomLabel.setTextColor(DARK_TEXT);
        roomLabel.setPadding(0, 12, 0, 0);

        Spinner roomSpinner = new Spinner(this);

        String[] roomTypes = {
                "All",
                "Single Room",
                "Shared Room",
                "Private Room",
                "Studio"
        };

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                roomTypes
        );

        adapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        roomSpinner.setAdapter(adapter);

        int selectedPosition = 0;

        for (int i = 0; i < roomTypes.length; i++) {

            if (roomTypes[i].equals(selectedRoomType)) {

                selectedPosition = i;
                break;
            }
        }

        roomSpinner.setSelection(selectedPosition);

        // Add components
        layout.addView(minLabel);
        layout.addView(minInput);
        layout.addView(maxLabel);
        layout.addView(maxInput);
        layout.addView(roomLabel);
        layout.addView(roomSpinner);

        // Filter dialog
        new AlertDialog.Builder(this)

                .setTitle("Filter Accommodation")

                .setView(layout)

                .setPositiveButton("Apply", (dialog, which) -> {

                    try {

                        int min = Integer.parseInt(
                                minInput.getText().toString().trim()
                        );

                        int max = Integer.parseInt(
                                maxInput.getText().toString().trim()
                        );

                        if (min < 0 || max < min) {

                            Toast.makeText(
                                    this,
                                    "Please enter a valid price range",
                                    Toast.LENGTH_SHORT
                            ).show();

                            return;
                        }

                        minimumPrice = min;
                        maximumPrice = max;

                        selectedRoomType =
                                roomSpinner.getSelectedItem().toString();

                        displayListings();

                    } catch (NumberFormatException e) {

                        Toast.makeText(
                                this,
                                "Please enter both price values",
                                Toast.LENGTH_SHORT
                        ).show();
                    }
                })

                .setNegativeButton("Cancel", null)

                .setNeutralButton("Reset", (dialog, which) -> {

                    minimumPrice = 0;
                    maximumPrice = 10000;
                    selectedRoomType = "All";

                    displayListings();
                })

                .show();
    }

    // ==========================================
    // OPEN ACCOMMODATION DETAILS
    // ==========================================

    private void openDetails(Accommodation item) {

        Intent intent = new Intent(
                HomeActivity.this,
                AccommodationDetailsActivity.class
        );

        intent.putExtra("accommodation", item);

        startActivity(intent);
    }

    // ==========================================
    // LOAD APPROVED LISTINGS FROM DATABASE
    // ==========================================

    private void loadApprovedListings() {

        if (allListings == null) {
            return;
        }

        allListings.clear();

        DatabaseHelper database = new DatabaseHelper(this);

        Cursor cursor = database.getApprovedListings();

        try {

            while (cursor.moveToNext()) {

                Accommodation item = new Accommodation(

                        cursor.getInt(
                                cursor.getColumnIndexOrThrow("id")
                        ),

                        cursor.getString(
                                cursor.getColumnIndexOrThrow("name")
                        ),

                        cursor.getString(
                                cursor.getColumnIndexOrThrow("location")
                        ),

                        cursor.getString(
                                cursor.getColumnIndexOrThrow("room_type")
                        ),

                        cursor.getInt(
                                cursor.getColumnIndexOrThrow("price")
                        ),

                        cursor.getString(
                                cursor.getColumnIndexOrThrow("description")
                        ),

                        cursor.getString(
                                cursor.getColumnIndexOrThrow("facilities")
                        ),

                        cursor.getString(
                                cursor.getColumnIndexOrThrow("availability")
                        ),

                        "Landlord",

                        cursor.getString(
                                cursor.getColumnIndexOrThrow("phone")
                        )
                );

                allListings.add(item);
            }

        } finally {
            cursor.close();
        }

        displayListings();
    }
}