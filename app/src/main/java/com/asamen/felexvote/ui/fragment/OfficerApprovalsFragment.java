package com.asamen.felexvote.ui.fragment;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.asamen.felexvote.data.model.User;
import com.asamen.felexvote.data.repository.Result;
import com.asamen.felexvote.databinding.FragmentOfficerApprovalsBinding;
import com.asamen.felexvote.ui.adapter.VoterAdapter;
import com.asamen.felexvote.ui.viewmodel.AuthViewModel;
import com.asamen.felexvote.ui.viewmodel.OfficerViewModel;

public class OfficerApprovalsFragment extends Fragment {

    private FragmentOfficerApprovalsBinding binding;
    private OfficerViewModel officerViewModel;
    private AuthViewModel authViewModel;
    private VoterAdapter adapter;
    private String currentUserRole = User.ROLE_OFFICER;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentOfficerApprovalsBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        officerViewModel = new ViewModelProvider(this).get(OfficerViewModel.class);
        authViewModel = new ViewModelProvider(this).get(AuthViewModel.class);

        binding.btnBack.setOnClickListener(v -> {
            try {
                if (isAdded()) Navigation.findNavController(view).navigateUp();
            } catch (Exception e) { e.printStackTrace(); }
        });

        setupRecyclerView();
        determineRoleAndLoadData();

        binding.swipeRefresh.setOnRefreshListener(this::determineRoleAndLoadData);
    }

    private void setupRecyclerView() {
        adapter = new VoterAdapter(new VoterAdapter.OnVoterActionListener() {
            @Override
            public void onApprove(User voter) {
                approveUser(voter);
            }

            @Override
            public void onReject(User voter) {
                rejectUser(voter);
            }
        });
        binding.recyclerVoters.setLayoutManager(new LinearLayoutManager(getContext()));
        binding.recyclerVoters.setAdapter(adapter);
    }

    private void determineRoleAndLoadData() {
        setLoading(true);
        authViewModel.fetchCurrentUser().observe(getViewLifecycleOwner(), result -> {
            if (!isAdded()) return;
            if (result.getStatus() == Result.Status.SUCCESS && result.getData() != null) {
                currentUserRole = result.getData().getRole();
                loadPendingUsers();
            } else if (result.getStatus() == Result.Status.ERROR) {
                setLoading(false);
                binding.swipeRefresh.setRefreshing(false);
                binding.layoutEmpty.setVisibility(View.VISIBLE);
                binding.txtNoData.setText("Failed to load user profile: " + result.getMessage());
            }
        });
    }

    private void loadPendingUsers() {
        setLoading(true);
        officerViewModel.getPendingUsers(currentUserRole).observe(getViewLifecycleOwner(), result -> {
            if (!isAdded()) return;
            setLoading(false);
            binding.swipeRefresh.setRefreshing(false);
            if (result.getStatus() == Result.Status.SUCCESS) {
                if (result.getData() == null || result.getData().isEmpty()) {
                    binding.layoutEmpty.setVisibility(View.VISIBLE);
                    binding.txtNoData.setText("No pending registrations at this time.");
                    adapter.setVoters(null);
                } else {
                    binding.layoutEmpty.setVisibility(View.GONE);
                    adapter.setVoters(result.getData());
                }
            } else {
                binding.layoutEmpty.setVisibility(View.VISIBLE);
                binding.txtNoData.setText("Failed to load: " + result.getMessage());
            }
        });
    }

    private void approveUser(User voter) {
        setLoading(true);
        officerViewModel.approveVoter(voter.getUserId()).observe(getViewLifecycleOwner(), result -> {
            if (!isAdded()) return;
            setLoading(false);
            if (result.getStatus() == Result.Status.SUCCESS) {
                Toast.makeText(getContext(), voter.getFullName() + " approved!", Toast.LENGTH_SHORT).show();
                determineRoleAndLoadData();
            } else {
                Toast.makeText(getContext(), "Approval failed: " + result.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }

    private void rejectUser(User voter) {
        setLoading(true);
        officerViewModel.rejectVoter(voter.getUserId()).observe(getViewLifecycleOwner(), result -> {
            if (!isAdded()) return;
            setLoading(false);
            if (result.getStatus() == Result.Status.SUCCESS) {
                Toast.makeText(getContext(), voter.getFullName() + " rejected!", Toast.LENGTH_SHORT).show();
                determineRoleAndLoadData();
            } else {
                Toast.makeText(getContext(), "Rejection failed: " + result.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }

    private void setLoading(boolean isLoading) {
        binding.progressLoading.setVisibility(isLoading ? View.VISIBLE : View.GONE);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
