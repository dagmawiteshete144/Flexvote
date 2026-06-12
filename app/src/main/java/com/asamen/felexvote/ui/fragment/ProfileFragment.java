package com.asamen.felexvote.ui.fragment;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.Navigation;

import com.asamen.felexvote.R;
import com.asamen.felexvote.data.model.User;
import com.asamen.felexvote.data.repository.Result;
import com.asamen.felexvote.databinding.FragmentProfileBinding;
import com.asamen.felexvote.ui.viewmodel.AuthViewModel;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.core.os.LocaleListCompat;
import android.widget.AutoCompleteTextView;
import android.widget.ArrayAdapter;
import androidx.appcompat.app.AlertDialog;

public class ProfileFragment extends Fragment {

    private FragmentProfileBinding binding;
    private AuthViewModel authViewModel;
    private User currentUser;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentProfileBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        authViewModel = new ViewModelProvider(this).get(AuthViewModel.class);

        binding.btnBack.setOnClickListener(v -> {
            try {
                if (isAdded()) {
                    Navigation.findNavController(view).navigateUp();
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        });
        
        binding.btnLogout.setOnClickListener(v -> performLogout(view));
        
        binding.btnEditProfile.setOnClickListener(v -> {
            if (currentUser != null) {
                showEditProfileDialog(currentUser);
            } else {
                Toast.makeText(getContext(), "Profile details still loading...", Toast.LENGTH_SHORT).show();
            }
        });

        setupSystemSettings();
        loadProfileDetails();
    }

    private void setupSystemSettings() {
        try {
            // Dark Mode Initialization
            int currentNightMode = getResources().getConfiguration().uiMode & android.content.res.Configuration.UI_MODE_NIGHT_MASK;
            boolean isDarkMode = currentNightMode == android.content.res.Configuration.UI_MODE_NIGHT_YES;
            binding.switchDarkMode.setChecked(isDarkMode);

            binding.switchDarkMode.setOnCheckedChangeListener((buttonView, isChecked) -> {
                if (isChecked) {
                    AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES);
                } else {
                    AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
                }
            });

            // Language Initialization
            android.content.SharedPreferences prefs = requireContext().getSharedPreferences("Settings", android.content.Context.MODE_PRIVATE);
            String currentLang = prefs.getString("My_Lang", "en");

            if ("am".equalsIgnoreCase(currentLang)) {
                binding.toggleLanguage.check(R.id.btn_lang_am);
            } else {
                binding.toggleLanguage.check(R.id.btn_lang_en);
            }

            binding.toggleLanguage.addOnButtonCheckedListener((group, checkedId, isChecked) -> {
                if (isChecked) {
                    String selectedLang = (checkedId == R.id.btn_lang_am) ? "am" : "en";
                    String activeLang = requireContext().getSharedPreferences("Settings", android.content.Context.MODE_PRIVATE)
                            .getString("My_Lang", "en");
                    
                    if (!selectedLang.equals(activeLang)) {
                        // Update persistent preference
                        requireContext().getSharedPreferences("Settings", android.content.Context.MODE_PRIVATE)
                                .edit()
                                .putString("My_Lang", selectedLang)
                                .apply();
                        
                        // Apply immediately to the current configuration
                        java.util.Locale locale = new java.util.Locale(selectedLang);
                        java.util.Locale.setDefault(locale);
                        android.content.res.Resources resources = requireContext().getResources();
                        android.content.res.Configuration configuration = resources.getConfiguration();
                        configuration.setLocale(locale);
                        resources.updateConfiguration(configuration, resources.getDisplayMetrics());
                        
                        // Recreate activity to apply resource changes instantly
                        if (getActivity() != null) {
                            getActivity().recreate();
                        }
                    }
                }
            });
        } catch (Exception e) {
            e.printStackTrace();
        }
    }


    private void loadProfileDetails() {
        authViewModel.fetchCurrentUser().observe(getViewLifecycleOwner(), result -> {
            if (result.getStatus() == Result.Status.SUCCESS && result.getData() != null) {
                currentUser = result.getData();
                binding.txtProfileName.setText(currentUser.getFullName());
                binding.txtProfileEmail.setText(currentUser.getEmail());
                binding.txtDetailRole.setText(currentUser.getRole());
                binding.txtDetailNationalId.setText(currentUser.getNationalId());
                binding.txtDetailPhone.setText(currentUser.getPhone());
                binding.txtDetailRegion.setText(currentUser.getRegionName());

                // Setup Status Badge
                binding.txtProfileStatus.setText(currentUser.getStatus());
                if (User.STATUS_APPROVED.equals(currentUser.getStatus())) {
                    binding.txtProfileStatus.setTextColor(ContextCompat.getColor(requireContext(), R.color.status_approved));
                } else if (User.STATUS_REJECTED.equals(currentUser.getStatus())) {
                    binding.txtProfileStatus.setTextColor(ContextCompat.getColor(requireContext(), R.color.status_rejected));
                } else {
                    binding.txtProfileStatus.setTextColor(ContextCompat.getColor(requireContext(), R.color.status_pending));
                }
            } else {
                Toast.makeText(getContext(), "Error loading profile details", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void showEditProfileDialog(User user) {
        View dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_edit_profile, null);
        com.google.android.material.textfield.TextInputEditText editName = dialogView.findViewById(R.id.edit_prof_name);
        com.google.android.material.textfield.TextInputEditText editPhone = dialogView.findViewById(R.id.edit_prof_phone);
        AutoCompleteTextView spinnerRegion = dialogView.findViewById(R.id.spinner_prof_region);

        // Prepopulate current details
        editName.setText(user.getFullName());
        editPhone.setText(user.getPhone());

        // Setup Region Dropdown
        String[] regions = getResources().getStringArray(R.array.ethiopian_regions);
        spinnerRegion.setAdapter(new ArrayAdapter<>(requireContext(), R.layout.item_dropdown, regions));
        spinnerRegion.setText(user.getRegionName(), false);

        AlertDialog.Builder builder = new AlertDialog.Builder(requireContext());
        builder.setView(dialogView)
                .setTitle("Edit Profile Details")
                .setPositiveButton("Save Profile", null)
                .setNegativeButton("Cancel", null);

        AlertDialog alertDialog = builder.create();
        alertDialog.show();

        alertDialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            String name = editName.getText().toString().trim();
            String phone = editPhone.getText().toString().trim();
            String regionName = spinnerRegion.getText().toString().trim();

            if (name.isEmpty() || phone.isEmpty() || regionName.isEmpty()) {
                Toast.makeText(getContext(), "All profile fields are required!", Toast.LENGTH_SHORT).show();
                return;
            }

            // Ask for secondary confirmation to be professional
            new AlertDialog.Builder(requireContext(), android.R.style.Theme_DeviceDefault_Dialog_Alert)
                    .setTitle("Confirm Profile Update")
                    .setMessage("Are you sure you want to update your profile details?\n\nThis will instantly sync across the Flex-Vote system.")
                    .setPositiveButton("Confirm Save", (dialog, which) -> {
                        String regionId = regionName.toLowerCase().replace(" ", "_").replace("-", "_");

                        user.setFullName(name);
                        user.setPhone(phone);
                        user.setRegionId(regionId);
                        user.setRegionName(regionName);

                        authViewModel.updateUserProfile(user).observe(getViewLifecycleOwner(), result -> {
                            if (result.getStatus() == Result.Status.SUCCESS) {
                                Toast.makeText(getContext(), "Profile updated successfully!", Toast.LENGTH_SHORT).show();
                                alertDialog.dismiss();
                                loadProfileDetails();
                            } else {
                                Toast.makeText(getContext(), "Failed to update profile: " + result.getMessage(), Toast.LENGTH_LONG).show();
                            }
                        });
                    })
                    .setNegativeButton("Cancel", null)
                    .show();
        });
    }

    private void performLogout(View view) {
        authViewModel.logout();
        Toast.makeText(getContext(), "Logged out successfully", Toast.LENGTH_SHORT).show();
        Navigation.findNavController(view).navigate(R.id.action_profileFragment_to_loginFragment);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
