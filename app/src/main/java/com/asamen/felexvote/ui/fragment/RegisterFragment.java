package com.asamen.felexvote.ui.fragment;

import android.os.Bundle;
import android.util.Patterns;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.Navigation;

import com.asamen.felexvote.R;
import com.asamen.felexvote.data.model.User;
import com.asamen.felexvote.data.repository.Result;
import com.asamen.felexvote.databinding.FragmentRegisterBinding;
import com.asamen.felexvote.ui.viewmodel.AuthViewModel;

public class RegisterFragment extends Fragment {

    private FragmentRegisterBinding binding;
    private AuthViewModel authViewModel;
    private String[] regions;
    private final String[] roles = {"Voter", "Election Officer"};

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentRegisterBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        authViewModel = new ViewModelProvider(this).get(AuthViewModel.class);

        // Load regions string array
        regions = getResources().getStringArray(R.array.ethiopian_regions);

        // Setup dropdown adapters
        ArrayAdapter<String> regionAdapter = new ArrayAdapter<>(requireContext(),
                R.layout.item_dropdown, regions);
        binding.spinnerRegion.setAdapter(regionAdapter);

        ArrayAdapter<String> roleAdapter = new ArrayAdapter<>(requireContext(),
                R.layout.item_dropdown, roles);
        binding.spinnerRole.setAdapter(roleAdapter);

        binding.btnRegister.setOnClickListener(v -> performRegistration(view));
        binding.btnGotoLogin.setOnClickListener(v -> 
            Navigation.findNavController(view).navigate(R.id.action_registerFragment_to_loginFragment)
        );
    }

    private void performRegistration(View view) {
        String name = binding.editName.getText().toString().trim();
        String nationalId = binding.editNationalId.getText().toString().trim();
        String phone = binding.editPhone.getText().toString().trim();
        String regionName = binding.spinnerRegion.getText().toString().trim();
        String roleSelection = binding.spinnerRole.getText().toString().trim();
        String email = binding.editRegisterEmail.getText().toString().trim();
        String password = binding.editRegisterPassword.getText().toString().trim();

        // Validations
        if (name.isEmpty() || name.length() < 3 || !name.matches("^[a-zA-Z\\s]+$")) {
            binding.layoutName.setError("Full name must be at least 3 letters (A-Z only)");
            return;
        } else {
            binding.layoutName.setError(null);
        }

        // National ID must be exactly 12 digits
        if (!nationalId.matches("^\\d{12}$")) {
            binding.layoutNationalId.setError("National ID must be exactly 12 digits");
            return;
        } else {
            binding.layoutNationalId.setError(null);
        }

        // Phone must be Ethiopian format (+2519..., +2517..., 09..., 07...)
        if (!phone.matches("^(\\+251|0)[97]\\d{8}$")) {
            binding.layoutPhone.setError("Phone must be Ethiopian format (e.g. 09xxxxxxxx or +2519xxxxxxxx)");
            return;
        } else {
            binding.layoutPhone.setError(null);
        }

        if (regionName.isEmpty()) {
            binding.layoutRegion.setError("Please select a region");
            return;
        } else {
            binding.layoutRegion.setError(null);
        }

        if (roleSelection.isEmpty()) {
            binding.layoutRole.setError("Please select a registration role");
            return;
        } else {
            binding.layoutRole.setError(null);
        }

        if (email.isEmpty()) {
            binding.layoutRegisterEmail.setError("Email is required");
            return;
        } else {
            binding.layoutRegisterEmail.setError(null);
        }

        // Email must end with @gmail.com
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches() || !email.endsWith("@gmail.com")) {
            binding.layoutRegisterEmail.setError("Email must be a valid @gmail.com address");
            return;
        } else {
            binding.layoutRegisterEmail.setError(null);
        }

        // Password complexity check
        boolean hasUppercase = password.matches(".*[A-Z].*");
        boolean hasLowercase = password.matches(".*[a-z].*");
        boolean hasDigit = password.matches(".*\\d.*");
        boolean hasSpecial = password.matches(".*[@#$%^&+=!].*");

        if (password.length() < 8 || !hasUppercase || !hasLowercase || !hasDigit || !hasSpecial) {
            binding.layoutRegisterPassword.setError("Password must be at least 8 characters, contain Uppercase, Lowercase, Number, and Special character (@#$%^&+=!)");
            return;
        } else {
            binding.layoutRegisterPassword.setError(null);
        }

        // Map selections
        String regionId = regionName.toLowerCase().replace(" ", "_").replace("-", "_");
        String role = User.ROLE_VOTER;
        if ("Election Officer".equals(roleSelection)) {
            role = User.ROLE_OFFICER;
        }

        User profile = new User(name, nationalId, phone, email, regionId, regionName, role);

        setLoading(true);
        
        // Ensure no duplicate registrations exist with the same National ID or Phone Number
        com.google.firebase.firestore.FirebaseFirestore.getInstance().collection("users")
            .whereEqualTo("nationalId", nationalId)
            .get()
            .addOnSuccessListener(idDocs -> {
                if (idDocs != null && !idDocs.isEmpty()) {
                    setLoading(false);
                    new android.app.AlertDialog.Builder(requireContext(), android.R.style.Theme_DeviceDefault_Dialog_Alert)
                            .setTitle("Duplicate Registration Blocked")
                            .setMessage("A user with this National ID is already registered in Flex-Vote.\n\nTo ensure democratic fairness and prevent double-voting, multiple accounts under the same identity are strictly prohibited.")
                            .setPositiveButton("OK", null)
                            .show();
                } else {
                    com.google.firebase.firestore.FirebaseFirestore.getInstance().collection("users")
                        .whereEqualTo("phone", phone)
                        .get()
                        .addOnSuccessListener(phoneDocs -> {
                            if (phoneDocs != null && !phoneDocs.isEmpty()) {
                                setLoading(false);
                                new android.app.AlertDialog.Builder(requireContext(), android.R.style.Theme_DeviceDefault_Dialog_Alert)
                                        .setTitle("Duplicate Registration Blocked")
                                        .setMessage("A user with this Phone Number is already registered in Flex-Vote.\n\nTo ensure democratic fairness and prevent double-voting, multiple accounts under the same identity are strictly prohibited.")
                                        .setPositiveButton("OK", null)
                                        .show();
                            } else {
                                // No duplicates found, proceed to register
                                authViewModel.register(email, password, profile).observe(getViewLifecycleOwner(), result -> {
                                    setLoading(false);
                                    if (result.getStatus() == Result.Status.SUCCESS) {
                                        Toast.makeText(getContext(), "Registration successful! Verification pending.", Toast.LENGTH_LONG).show();
                                        try {
                                            Navigation.findNavController(view).navigate(R.id.action_registerFragment_to_loginFragment);
                                        } catch (Exception e) {
                                            e.printStackTrace();
                                        }
                                    } else {
                                        Toast.makeText(getContext(), result.getMessage(), Toast.LENGTH_LONG).show();
                                    }
                                });
                            }
                        })
                        .addOnFailureListener(e -> {
                            setLoading(false);
                            Toast.makeText(getContext(), "Verification failed: " + e.getMessage(), Toast.LENGTH_LONG).show();
                        });
                }
            })
            .addOnFailureListener(e -> {
                setLoading(false);
                Toast.makeText(getContext(), "Verification failed: " + e.getMessage(), Toast.LENGTH_LONG).show();
            });
    }

    private void setLoading(boolean isLoading) {
        binding.progressLoading.setVisibility(isLoading ? View.VISIBLE : View.GONE);
        binding.btnRegister.setEnabled(!isLoading);
        binding.btnGotoLogin.setEnabled(!isLoading);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
