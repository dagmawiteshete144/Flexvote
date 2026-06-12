package com.asamen.felexvote.ui.fragment;

import android.os.Bundle;
import android.util.Patterns;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.Navigation;

import com.asamen.felexvote.R;
import com.asamen.felexvote.data.repository.Result;
import com.asamen.felexvote.databinding.FragmentLoginBinding;
import com.asamen.felexvote.ui.viewmodel.AuthViewModel;

public class LoginFragment extends Fragment {

    private FragmentLoginBinding binding;
    private AuthViewModel authViewModel;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentLoginBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        authViewModel = new ViewModelProvider(this).get(AuthViewModel.class);

        binding.btnLogin.setOnClickListener(v -> performLogin(view));
        binding.btnGotoRegister.setOnClickListener(v -> 
            Navigation.findNavController(view).navigate(R.id.action_loginFragment_to_registerFragment)
        );
    }

    private void performLogin(View view) {
        String email = binding.editEmail.getText().toString().trim();
        String password = binding.editPassword.getText().toString().trim();

        if (email.isEmpty()) {
            binding.layoutEmail.setError("Email is required");
            return;
        } else {
            binding.layoutEmail.setError(null);
        }

        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            binding.layoutEmail.setError("Invalid email address");
            return;
        } else {
            binding.layoutEmail.setError(null);
        }

        if (password.isEmpty()) {
            binding.layoutPassword.setError("Password is required");
            return;
        } else {
            binding.layoutPassword.setError(null);
        }

        setLoading(true);
        authViewModel.login(email, password).observe(getViewLifecycleOwner(), result -> {
            if (!isAdded()) return;
            setLoading(false);
            if (result.getStatus() == Result.Status.SUCCESS) {
                Toast.makeText(getContext(), "Welcome back, " + result.getData().getFullName(), Toast.LENGTH_SHORT).show();
                try {
                    Navigation.findNavController(view).navigate(R.id.action_loginFragment_to_homeFragment);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            } else {
                Toast.makeText(getContext(), result.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }

    private void setLoading(boolean isLoading) {
        binding.progressLoading.setVisibility(isLoading ? View.VISIBLE : View.GONE);
        binding.btnLogin.setEnabled(!isLoading);
        binding.btnGotoRegister.setEnabled(!isLoading);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
