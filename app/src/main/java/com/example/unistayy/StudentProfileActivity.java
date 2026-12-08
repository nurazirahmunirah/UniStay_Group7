
package com.example.unistayy;

import android.app.Activity;
import android.os.Bundle;
import android.content.Intent;
import android.widget.TextView;
import android.widget.Toast;

public class StudentProfileActivity extends Activity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_student_profile);

        // Connect profile information
        TextView tvName = findViewById(R.id.tvProfileName);
        TextView tvEmail = findViewById(R.id.tvProfileEmail);

        // Get student information from login session
        String name = getSharedPreferences(
                "UniStaySession", MODE_PRIVATE
        ).getString("name", "Student");

        String email = getSharedPreferences(
                "UniStaySession", MODE_PRIVATE
        ).getString("email", "Not available");

        // Display student information
        tvName.setText(name);
        tvEmail.setText(email);

        // Notifications
        findViewById(R.id.btnNotifications).setOnClickListener(v -> {
            startActivity(new Intent(
                    StudentProfileActivity.this,
                    NotificationsActivity.class
            ));
        });

        // Report a Listing
        findViewById(R.id.btnReport).setOnClickListener(v -> {
            startActivity(new Intent(
                    StudentProfileActivity.this,
                    ReportActivity.class
            ));
        });

        // Logout
        findViewById(R.id.btnLogout).setOnClickListener(v -> {

            new android.app.AlertDialog.Builder(this)
                    .setTitle("Log Out")
                    .setMessage("Are you sure you want to log out?")
                    .setNegativeButton("Cancel", null)
                    .setPositiveButton("Log Out", (dialog, which) -> {

                        getSharedPreferences(
                                "UniStaySession", MODE_PRIVATE
                        ).edit().clear().apply();

                        Intent intent = new Intent(
                                StudentProfileActivity.this,
                                RoleSelectionActivity.class
                        );

                        intent.setFlags(
                                Intent.FLAG_ACTIVITY_NEW_TASK |
                                        Intent.FLAG_ACTIVITY_CLEAR_TASK
                        );

                        startActivity(intent);
                        finish();
                    })
                    .show();
        });

        // Back button
        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
    }
}

