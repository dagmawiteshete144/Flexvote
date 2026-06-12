package com.asamen.felexvote;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;

import com.asamen.felexvote.databinding.ActivityMainBinding;

import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private ActivityMainBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        // Load persistent language setting and apply it before super.onCreate
        String lang = getSharedPreferences("Settings", MODE_PRIVATE)
                .getString("My_Lang", "en");
        Locale locale = new Locale(lang);
        Locale.setDefault(locale);
        android.content.res.Resources resources = getResources();
        android.content.res.Configuration configuration = resources.getConfiguration();
        configuration.setLocale(locale);
        resources.updateConfiguration(configuration, resources.getDisplayMetrics());

        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
    }
}
