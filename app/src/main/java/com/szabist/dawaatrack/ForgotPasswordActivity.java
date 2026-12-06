package com.szabist.dawaatrack;

import android.content.Intent;
import android.os.Bundle;
import android.util.Patterns;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

public class ForgotPasswordActivity extends AppCompatActivity {

    public static final String EXTRA_EMAIL = "com.szabist.dawaatrack.EXTRA_EMAIL";

    private TextInputLayout emailLayout;
    private TextInputEditText emailInput;
    private Session session;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Ui.enableEdgeToEdge(this);
        setContentView(R.layout.activity_forgot_password);
        Ui.applyInsets(findViewById(R.id.root), true, true);

        session = new Session(this);
        emailLayout = findViewById(R.id.layout_email);
        emailInput = findViewById(R.id.input_email);

        findViewById(R.id.btn_send_recovery).setOnClickListener(v -> sendRecovery());
        findViewById(R.id.btn_back_to_login).setOnClickListener(v -> finish());
    }

    private void sendRecovery() {
        emailLayout.setError(null);
        String email = Ui.text(emailInput);

        if (email.isEmpty()) {
            emailLayout.setError(getString(R.string.error_field_required));
            return;
        }
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            emailLayout.setError(getString(R.string.error_invalid_email));
            return;
        }
        if (!session.hasUser()) {
            emailLayout.setError(getString(R.string.error_no_account));
            return;
        }
        if (!email.equalsIgnoreCase(session.getEmail())) {
            emailLayout.setError(getString(R.string.error_email_not_registered));
            return;
        }

        // Local recovery simulation: no network call, just move on to the reset screen.
        Toast.makeText(this, getString(R.string.toast_recovery_sent, email), Toast.LENGTH_SHORT).show();
        Intent intent = new Intent(this, ResetPasswordActivity.class);
        intent.putExtra(EXTRA_EMAIL, email);
        startActivity(intent);
    }
}
