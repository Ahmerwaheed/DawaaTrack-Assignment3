package com.szabist.dawaatrack;

import android.os.Bundle;
import android.util.Patterns;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

public class RegisterActivity extends AppCompatActivity {

    private static final int MIN_PASSWORD_LENGTH = 6;

    private TextInputLayout nameLayout;
    private TextInputLayout emailLayout;
    private TextInputLayout passwordLayout;
    private TextInputLayout confirmLayout;
    private TextInputEditText nameInput;
    private TextInputEditText emailInput;
    private TextInputEditText passwordInput;
    private TextInputEditText confirmInput;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Ui.enableEdgeToEdge(this);
        setContentView(R.layout.activity_register);
        Ui.applyInsets(findViewById(R.id.root), true, true);

        nameLayout = findViewById(R.id.layout_full_name);
        emailLayout = findViewById(R.id.layout_email);
        passwordLayout = findViewById(R.id.layout_password);
        confirmLayout = findViewById(R.id.layout_confirm_password);
        nameInput = findViewById(R.id.input_full_name);
        emailInput = findViewById(R.id.input_email);
        passwordInput = findViewById(R.id.input_password);
        confirmInput = findViewById(R.id.input_confirm_password);

        findViewById(R.id.btn_register).setOnClickListener(v -> attemptRegister());
        findViewById(R.id.btn_back_to_login).setOnClickListener(v -> finish());
    }

    private void attemptRegister() {
        nameLayout.setError(null);
        emailLayout.setError(null);
        passwordLayout.setError(null);
        confirmLayout.setError(null);

        String name = Ui.text(nameInput);
        String email = Ui.text(emailInput);
        String password = Ui.raw(passwordInput);
        String confirm = Ui.raw(confirmInput);

        boolean valid = true;
        if (name.isEmpty()) {
            nameLayout.setError(getString(R.string.error_field_required));
            valid = false;
        }
        if (email.isEmpty()) {
            emailLayout.setError(getString(R.string.error_field_required));
            valid = false;
        } else if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            emailLayout.setError(getString(R.string.error_invalid_email));
            valid = false;
        }
        if (password.isEmpty()) {
            passwordLayout.setError(getString(R.string.error_field_required));
            valid = false;
        } else if (password.length() < MIN_PASSWORD_LENGTH) {
            passwordLayout.setError(getString(R.string.error_password_length));
            valid = false;
        }
        if (confirm.isEmpty()) {
            confirmLayout.setError(getString(R.string.error_field_required));
            valid = false;
        } else if (!confirm.equals(password)) {
            confirmLayout.setError(getString(R.string.error_password_mismatch));
            valid = false;
        }
        if (!valid) {
            return;
        }

        new Session(this).saveUser(name, email, password);
        Toast.makeText(this, R.string.toast_registered, Toast.LENGTH_SHORT).show();
        finish();
    }
}
