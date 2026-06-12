package com.asamen.felexvote.ui.fragment;

import android.app.AlertDialog;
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

import com.asamen.felexvote.R;
import com.asamen.felexvote.data.model.PoliticalParty;
import com.asamen.felexvote.data.model.User;
import com.asamen.felexvote.data.repository.Result;
import com.asamen.felexvote.databinding.FragmentPartyListBinding;
import com.asamen.felexvote.ui.adapter.PartyAdapter;
import com.asamen.felexvote.ui.viewmodel.AdminViewModel;
import com.asamen.felexvote.ui.viewmodel.AuthViewModel;
import com.asamen.felexvote.ui.viewmodel.ElectionViewModel;
import com.google.android.material.textfield.TextInputEditText;

public class PartyListFragment extends Fragment {

    private FragmentPartyListBinding binding;
    private ElectionViewModel electionViewModel;
    private AuthViewModel authViewModel;
    private AdminViewModel adminViewModel;
    private PartyAdapter adapter;

    private User currentUser;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentPartyListBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        electionViewModel = new ViewModelProvider(this).get(ElectionViewModel.class);
        authViewModel = new ViewModelProvider(this).get(AuthViewModel.class);
        adminViewModel = new ViewModelProvider(this).get(AdminViewModel.class);

        binding.btnBack.setOnClickListener(v -> Navigation.findNavController(view).navigateUp());

        setupRecyclerView();
        loadUserAndParties();

        binding.swipeRefresh.setOnRefreshListener(this::loadParties);
    }

    private void setupRecyclerView() {
        adapter = new PartyAdapter(party -> {
            if (currentUser != null && currentUser.isAdmin()) {
                showAdminPartyOptions(party);
            }
        });
        binding.recyclerParties.setLayoutManager(new LinearLayoutManager(getContext()));
        binding.recyclerParties.setAdapter(adapter);
    }

    private void loadUserAndParties() {
        setLoading(true);
        authViewModel.fetchCurrentUser().observe(getViewLifecycleOwner(), userResult -> {
            if (userResult.getStatus() == Result.Status.SUCCESS && userResult.getData() != null) {
                currentUser = userResult.getData();
                loadParties();
            } else {
                setLoading(false);
                Toast.makeText(getContext(), "Failed to fetch user permissions", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void loadParties() {
        setLoading(true);
        electionViewModel.getParties().observe(getViewLifecycleOwner(), result -> {
            setLoading(false);
            binding.swipeRefresh.setRefreshing(false);
            if (result.getStatus() == Result.Status.SUCCESS) {
                if (result.getData() == null || result.getData().isEmpty()) {
                    binding.txtNoData.setVisibility(View.VISIBLE);
                    adapter.setParties(null);
                } else {
                    binding.txtNoData.setVisibility(View.GONE);
                    adapter.setParties(result.getData());
                }
            } else {
                binding.txtNoData.setVisibility(View.VISIBLE);
                binding.txtNoData.setText("Failed to load: " + result.getMessage());
            }
        });
    }

    private void showAdminPartyOptions(PoliticalParty party) {
        CharSequence[] options = {"📝 Edit Party Info", "🗑️ Delete Party (Permanent)"};
        new AlertDialog.Builder(requireContext())
                .setTitle("Admin Actions: " + party.getPartyName())
                .setItems(options, (dialog, which) -> {
                    if (which == 0) {
                        showEditPartyDialog(party);
                    } else if (which == 1) {
                        confirmDeleteParty(party);
                    }
                })
                .show();
    }

    private void showEditPartyDialog(PoliticalParty party) {
        View dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_edit_party, null);
        TextInputEditText editName = dialogView.findViewById(R.id.edit_party_name);
        TextInputEditText editAbbrev = dialogView.findViewById(R.id.edit_party_abbrev);
        TextInputEditText editLogo = dialogView.findViewById(R.id.edit_party_logo);

        // Prepopulate current fields
        editName.setText(party.getPartyName());
        editAbbrev.setText(party.getAbbreviation());
        editLogo.setText(party.getSymbolUrl());

        AlertDialog.Builder builder = new AlertDialog.Builder(requireContext());
        builder.setView(dialogView)
                .setTitle("Edit Political Party")
                .setPositiveButton("Save Changes", null)
                .setNegativeButton("Cancel", null);

        AlertDialog alertDialog = builder.create();
        alertDialog.show();

        alertDialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            String name = editName.getText().toString().trim();
            String abbrev = editAbbrev.getText().toString().trim();
            String logo = editLogo.getText().toString().trim();

            if (name.isEmpty() || abbrev.isEmpty()) {
                Toast.makeText(getContext(), "Name and Abbreviation are required!", Toast.LENGTH_SHORT).show();
                return;
            }

            party.setPartyName(name);
            party.setAbbreviation(abbrev);
            party.setSymbolUrl(logo);

            setLoading(true);
            adminViewModel.updateParty(party).observe(getViewLifecycleOwner(), result -> {
                setLoading(false);
                if (result.getStatus() == Result.Status.SUCCESS) {
                    Toast.makeText(getContext(), "Party updated successfully!", Toast.LENGTH_SHORT).show();
                    alertDialog.dismiss();
                    loadParties();
                } else {
                    Toast.makeText(getContext(), "Update failed: " + result.getMessage(), Toast.LENGTH_LONG).show();
                }
            });
        });
    }

    private void confirmDeleteParty(PoliticalParty party) {
        new AlertDialog.Builder(requireContext(), android.R.style.Theme_DeviceDefault_Dialog_Alert)
                .setTitle("🚨 CRITICAL WARNING")
                .setMessage("Are you absolutely sure you want to permanently delete the party \"" + party.getPartyName() + "\"?\n\nThis will remove it from all candidate association and delete the party forever.")
                .setPositiveButton("Yes, Delete Permanently", (dialog, which) -> {
                    setLoading(true);
                    adminViewModel.deleteParty(party.getPartyId()).observe(getViewLifecycleOwner(), result -> {
                        setLoading(false);
                        if (result.getStatus() == Result.Status.SUCCESS) {
                            Toast.makeText(getContext(), "Party deleted successfully!", Toast.LENGTH_SHORT).show();
                            loadParties();
                        } else {
                            Toast.makeText(getContext(), "Failed to delete: " + result.getMessage(), Toast.LENGTH_LONG).show();
                        }
                    });
                })
                .setNegativeButton("Cancel", null)
                .show();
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
