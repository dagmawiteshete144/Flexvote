package com.asamen.felexvote.ui.fragment;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.Navigation;

import com.asamen.felexvote.R;
import com.asamen.felexvote.databinding.FragmentSplashBinding;
import com.asamen.felexvote.ui.viewmodel.AuthViewModel;

public class SplashFragment extends Fragment {

    private FragmentSplashBinding binding;
    private AuthViewModel authViewModel;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentSplashBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        authViewModel = new ViewModelProvider(this).get(AuthViewModel.class);

        // Allow 2 seconds for splash screen animation to display
        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            if (isAdded()) {
                checkAuthAndNavigate(view);
            }
        }, 2000);
    }

    private void checkAuthAndNavigate(View view) {
        if (authViewModel.isLoggedIn()) {
            Navigation.findNavController(view).navigate(R.id.action_splashFragment_to_homeFragment);
        } else {
            Navigation.findNavController(view).navigate(R.id.action_splashFragment_to_loginFragment);
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
