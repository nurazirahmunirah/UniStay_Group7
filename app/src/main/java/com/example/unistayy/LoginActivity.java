package com.example.unistayy;

import android.app.Activity;
import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.text.InputType;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

public class LoginActivity extends Activity {

    TextView tvPortal, tvSubtitle, tvRegister;
    TextView tvForgotPassword, tvBack;

    EditText etEmail, etPassword;
    CheckBox cbShowPassword;
    Button btnContinue;

    String selectedRole;
    DatabaseHelper database;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        database = new DatabaseHelper(this);

        selectedRole = getIntent().getStringExtra("USER_ROLE");
        if (selectedRole == null || !"Landlord".equalsIgnoreCase(selectedRole)) {
            selectedRole = "Student";
        } else {
            selectedRole = "Landlord";
        }

        tvPortal = findViewById(R.id.tvPortal);
        tvSubtitle = findViewById(R.id.tvSubtitle);
        tvRegister = findViewById(R.id.tvRegister);
        tvForgotPassword = findViewById(R.id.tvForgotPassword);
        tvBack = findViewById(R.id.tvBack);

        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);

        cbShowPassword = findViewById(R.id.cbShowPassword);
        btnContinue = findViewById(R.id.btnContinue);

        tvPortal.setText(selectedRole.toUpperCase() + " PORTAL");
        tvRegister.setVisibility(View.VISIBLE);

        if ("Student".equals(selectedRole)) {
            tvSubtitle.setText("Find your perfect place to stay");
        } else {
            tvSubtitle.setText("Manage your rental listings");
        }

        tvBack.setOnClickListener(v -> finish());

        cbShowPassword.setOnCheckedChangeListener((buttonView, checked) -> {
            if (checked) {
                etPassword.setInputType(
                        InputType.TYPE_CLASS_TEXT |
                                InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD
                );
            } else {
                etPassword.setInputType(
                        InputType.TYPE_CLASS_TEXT |
                                InputType.TYPE_TEXT_VARIATION_PASSWORD
                );
            }
            etPassword.setSelection(etPassword.getText().length());
        });

        tvForgotPassword.setOnClickListener(v ->
                Toast.makeText(this,
                        "Please check your registered email or create a new account.",
                        Toast.LENGTH_LONG).show()
        );

        tvRegister.setOnClickListener(v -> {
            Intent intent = new Intent(this, RegisterActivity.class);
            intent.putExtra("USER_ROLE", selectedRole);
            startActivity(intent);
        });

        btnContinue.setOnClickListener(v -> loginUser());
    }

    private void loginUser() {
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString();

        if (email.isEmpty()) {
            etEmail.setError("Enter your email");
            etEmail.requestFocus();
            return;
        }

        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            etEmail.setError("Invalid email");
            etEmail.requestFocus();
            return;
        }

        if (password.isEmpty()) {
            etPassword.setError("Enter your password");
            etPassword.requestFocus();
            return;
        }

        boolean valid = database.authenticateUser(email, password, selectedRole);

        if (!valid) {
            Toast.makeText(this,
                    "Incorrect email, password or account role",
                    Toast.LENGTH_LONG).show();
            return;
        }

        Cursor cursor = database.getUser(email);
        int userID = -1;
        String name = "";

        if (cursor != null) {
            if (cursor.moveToFirst()) {
                userID = cursor.getInt(cursor.getColumnIndexOrThrow("id"));
                name = cursor.getString(cursor.getColumnIndexOrThrow("name"));
            }
            cursor.close();
        }

        if (userID == -1) {
            Toast.makeText(this,
                    "Unable to load user profile",
                    Toast.LENGTH_LONG).show();
            return;
        }

        SessionManager.saveSession(this, userID, name, email.toLowerCase(), selectedRole);

        Intent intent;
        if ("Student".equals(selectedRole)) {
            intent = new Intent(this, HomeActivity.class);
        } else {
            intent = new Intent(this, LandlordDashboardActivity.class);
        }

        startActivity(intent);
        finish();
    }
}