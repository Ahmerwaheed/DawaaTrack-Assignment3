package com.szabist.dawaatrack;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

public class LoginActivity extends AppCompatActivity {

    private TextInputLayout identifierLayout;
    private TextInputLayout passwordLayout;
    private TextInputEditText identifierInput;
    private TextInputEditText passwordInput;
    private Session session;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Ui.enableEdgeToEdge(this);
        setContentView(R.layout.activity_login);
        Ui.applyInsets(findViewById(R.id.root), true, true);

        session = new Session(this);
        identifierLayout = findViewById(R.id.layout_identifier);
        passwordLayout = findViewById(R.id.layout_password);
        identifierInput = findViewById(R.id.input_identifier);
        passwordInput = findViewById(R.id.input_password);

        findViewById(R.id.btn_login).setOnClickListener(v -> attemptLogin());
        findViewById(R.id.btn_register).setOnClickListener(
                v -> startActivity(new Intent(this, RegisterActivity.class)));
        findViewById(R.id.btn_forgot_password).setOnClickListener(
                v -> startActivity(new Intent(this, ForgotPasswordActivity.class)));
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Pre-fill the saved email so returning users only type the password.
        if (Ui.text(identifierInput).isEmpty()) {
            identifierInput.setText(session.getEmail());
        }
    }

    private void attemptLogin() {
        identifierLayout.setError(null);
        passwordLayout.setError(null);

        String identifier = Ui.text(identifierInput);
        String password = Ui.raw(passwordInput);

        boolean valid = true;
        if (identifier.isEmpty()) {
            identifierLayout.setError(getString(R.string.error_field_required));
            valid = false;
        }
        if (password.isEmpty()) {
            passwordLayout.setError(getString(R.string.error_field_required));
            valid = false;
        }
        if (!valid) {
            return;
        }

        if (!session.hasUser()) {
            Toast.makeText(this, R.string.error_no_account, Toast.LENGTH_LONG).show();
            return;
        }
        if (!session.matchesCredentials(identifier, password)) {
            passwordLayout.setError(getString(R.string.error_invalid_credentials));
            return;
        }

        session.setLoggedIn(true);
        Intent intent = new Intent(this, DashboardActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}
