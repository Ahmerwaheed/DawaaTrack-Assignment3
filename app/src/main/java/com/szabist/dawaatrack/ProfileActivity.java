package com.szabist.dawaatrack;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class ProfileActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Ui.enableEdgeToEdge(this);
        setContentView(R.layout.activity_profile);
        Ui.applyInsets(findViewById(R.id.root), true, true);

        final Session session = new Session(this);
        TextView name = findViewById(R.id.text_name);
        TextView email = findViewById(R.id.text_email);
        name.setText(session.getName());
        email.setText(session.getEmail());

        findViewById(R.id.btn_logout).setOnClickListener(v -> {
            // Only the flag changes; saved credentials stay so the user can log in again.
            session.setLoggedIn(false);
            Toast.makeText(this, R.string.toast_logged_out, Toast.LENGTH_SHORT).show();
            Intent intent = new Intent(this, LoginActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        });
    }
}
