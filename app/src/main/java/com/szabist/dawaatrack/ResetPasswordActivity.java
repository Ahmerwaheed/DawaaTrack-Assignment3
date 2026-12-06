package com.szabist.dawaatrack;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

public class ResetPasswordActivity extends AppCompatActivity {

    private static final int MIN_PASSWORD_LENGTH = 6;

    private TextInputLayout newLayout;
    private TextInputLayout confirmLayout;
    private TextInputEditText newInput;
    private TextInputEditText confirmInput;
    private Session session;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Ui.enableEdgeToEdge(this);
        setContentView(R.layout.activity_reset_password);
        Ui.applyInsets(findViewById(R.id.root), true, true);

        session = new Session(this);
        String email = getIntent().getStringExtra(ForgotPasswordActivity.EXTRA_EMAIL);
        if (email == null || email.isEmpty()) {
            email = session.getEmail();
        }
        TextView subtitle = findViewById(R.id.text_reset_subtitle);
        subtitle.setText(getString(R.string.reset_subtitle, email));

        newLayout = findViewById(R.id.layout_new_password);
        confirmLayout = findViewById(R.id.layout_confirm_new_password);
        newInput = findViewById(R.id.input_new_password);
        confirmInput = findViewById(R.id.input_confirm_new_password);

        findViewById(R.id.btn_reset_password).setOnClickListener(v -> resetPassword());
    }

    private void resetPassword() {
        newLayout.setError(null);
        confirmLayout.setError(null);

        String newPassword = Ui.raw(newInput);
        String confirm = Ui.raw(confirmInput);

        boolean valid = true;
        if (newPassword.isEmpty()) {
            newLayout.setError(getString(R.string.error_field_required));
            valid = false;
        } else if (newPassword.length() < MIN_PASSWORD_LENGTH) {
            newLayout.setError(getString(R.string.error_password_length));
            valid = false;
        }
        if (confirm.isEmpty()) {
            confirmLayout.setError(getString(R.string.error_field_required));
            valid = false;
        } else if (!confirm.equals(newPassword)) {
            confirmLayout.setError(getString(R.string.error_password_mismatch));
            valid = false;
        }
        if (!valid) {
            return;
        }

        session.updatePassword(newPassword);
        session.setLoggedIn(false);
        Toast.makeText(this, R.string.toast_password_updated, Toast.LENGTH_SHORT).show();

        Intent intent = new Intent(this, LoginActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}
