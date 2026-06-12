package com.asamen.felexvote.ui.fragment;

import android.app.AlertDialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.GridLayoutManager;

import com.asamen.felexvote.R;
import com.asamen.felexvote.data.model.Candidate;
import com.asamen.felexvote.data.model.Election;
import com.asamen.felexvote.data.model.PoliticalParty;
import com.asamen.felexvote.data.model.User;
import com.asamen.felexvote.data.repository.Result;
import com.asamen.felexvote.databinding.FragmentCandidateListBinding;
import com.asamen.felexvote.ui.adapter.CandidateAdapter;
import com.asamen.felexvote.ui.viewmodel.AdminViewModel;
import com.asamen.felexvote.ui.viewmodel.AuthViewModel;
import com.asamen.felexvote.ui.viewmodel.ElectionViewModel;
import com.google.android.material.textfield.TextInputEditText;

import java.util.ArrayList;
import java.util.List;

public class CandidateListFragment extends Fragment {

    private FragmentCandidateListBinding binding;
    private ElectionViewModel electionViewModel;
    private AuthViewModel authViewModel;
    private AdminViewModel adminViewModel;
    private CandidateAdapter adapter;
    
    private User currentUser;
    private List<PoliticalParty> partiesList = new ArrayList<>();
    private List<Election> electionsList = new ArrayList<>();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentCandidateListBinding.inflate(inflater, container, false);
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
        loadUserAndData();

        binding.swipeRefresh.setOnRefreshListener(this::loadCandidates);
    }

    private void setupRecyclerView() {
        adapter = new CandidateAdapter(candidate -> {
            if (currentUser != null && currentUser.isAdmin()) {
                showAdminCandidateOptions(candidate);
            } else {
                showCandidateDetails(candidate);
            }
        }, false);
        binding.recyclerCandidates.setLayoutManager(new GridLayoutManager(getContext(), 2));
        binding.recyclerCandidates.setAdapter(adapter);
    }

    private void loadUserAndData() {
        setLoading(true);
        authViewModel.fetchCurrentUser().observe(getViewLifecycleOwner(), userResult -> {
            if (userResult.getStatus() == Result.Status.SUCCESS && userResult.getData() != null) {
                currentUser = userResult.getData();
                loadPartiesAndElections();
            } else {
                setLoading(false);
                Toast.makeText(getContext(), "Failed to fetch user permissions", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void loadPartiesAndElections() {
        // Fetch parties
        electionViewModel.getParties().observe(getViewLifecycleOwner(), partiesResult -> {
            if (partiesResult.getStatus() == Result.Status.SUCCESS && partiesResult.getData() != null) {
                partiesList = partiesResult.getData();
            }
            // Fetch elections
            adminViewModel.getAllElections().observe(getViewLifecycleOwner(), electionsResult -> {
                if (electionsResult.getStatus() == Result.Status.SUCCESS && electionsResult.getData() != null) {
                    electionsList = electionsResult.getData();
                }
                loadCandidates();
            });
        });
    }

    private void loadCandidates() {
        setLoading(true);
        // Admin sees all candidates across all elections, voters see active ones or can choose
        electionViewModel.getCandidates("").observe(getViewLifecycleOwner(), result -> {
            setLoading(false);
            binding.swipeRefresh.setRefreshing(false);
            if (result.getStatus() == Result.Status.SUCCESS) {
                if (result.getData() == null || result.getData().isEmpty()) {
                    binding.layoutEmpty.setVisibility(View.VISIBLE);
                    binding.txtNoData.setText(R.string.no_data);
                    adapter.setCandidates(null);
                } else {
                    binding.layoutEmpty.setVisibility(View.GONE);
                    // Filter or show all based on admin status
                    adapter.setCandidates(result.getData());
                }
            } else {
                binding.layoutEmpty.setVisibility(View.VISIBLE);
                binding.txtNoData.setText("Failed to load: " + result.getMessage());
            }
        });
    }

    private void showCandidateDetails(Candidate candidate) {
        new AlertDialog.Builder(requireContext(), android.R.style.Theme_DeviceDefault_Dialog_Alert)
                .setTitle(candidate.getCandidateName())
                .setMessage("Party: " + candidate.getPartyName() + "\n" +
                        "Region: " + candidate.getRegionName() + "\n\n" +
                        "Biography:\n" + (candidate.getBio() == null || candidate.getBio().isEmpty() ? "No biography details available." : candidate.getBio()))
                .setPositiveButton("Close", null)
                .show();
    }

    private void showAdminCandidateOptions(Candidate candidate) {
        CharSequence[] options = {"📝 Edit Candidate Info", "🗑️ Delete Candidate (Permanent)", "🔍 View Details"};
        new AlertDialog.Builder(requireContext())
                .setTitle("Admin Actions: " + candidate.getCandidateName())
                .setItems(options, (dialog, which) -> {
                    if (which == 0) {
                        showEditCandidateDialog(candidate);
                    } else if (which == 1) {
                        confirmDeleteCandidate(candidate);
                    } else {
                        showCandidateDetails(candidate);
                    }
                })
                .show();
    }

    private void showEditCandidateDialog(Candidate candidate) {
        View dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_edit_candidate, null);
        
        TextInputEditText editName = dialogView.findViewById(R.id.edit_cand_name);
        TextInputEditText editBio = dialogView.findViewById(R.id.edit_cand_bio);
        TextInputEditText editPhoto = dialogView.findViewById(R.id.edit_cand_photo);
        AutoCompleteTextView spinnerRegion = dialogView.findViewById(R.id.spinner_cand_region);
        AutoCompleteTextView spinnerParty = dialogView.findViewById(R.id.spinner_cand_party);
        AutoCompleteTextView spinnerElection = dialogView.findViewById(R.id.spinner_cand_election);

        // Prepopulate current fields
        editName.setText(candidate.getCandidateName());
        editBio.setText(candidate.getBio());
        editPhoto.setText(candidate.getPhotoUrl());

        // Setup Dropdowns
        String[] regions = getResources().getStringArray(R.array.ethiopian_regions);
        spinnerRegion.setAdapter(new ArrayAdapter<>(requireContext(), R.layout.item_dropdown, regions));
        spinnerRegion.setText(candidate.getRegionName(), false);

        List<String> partyNames = new ArrayList<>();
        for (PoliticalParty p : partiesList) partyNames.add(p.getPartyName());
        spinnerParty.setAdapter(new ArrayAdapter<>(requireContext(), R.layout.item_dropdown, partyNames));
        spinnerParty.setText(candidate.getPartyName(), false);

        List<String> electionNames = new ArrayList<>();
        for (Election e : electionsList) electionNames.add(e.getElectionName());
        spinnerElection.setAdapter(new ArrayAdapter<>(requireContext(), R.layout.item_dropdown, electionNames));
        
        // Find current election name
        String currentElectionName = "";
        for (Election e : electionsList) {
            if (e.getElectionId() != null && e.getElectionId().equals(candidate.getElectionId())) {
                currentElectionName = e.getElectionName();
                break;
            }
        }
        if (!currentElectionName.isEmpty()) {
            spinnerElection.setText(currentElectionName, false);
        }

        AlertDialog.Builder builder = new AlertDialog.Builder(requireContext());
        builder.setView(dialogView)
                .setTitle("Edit Candidate Info")
                .setPositiveButton("Save Changes", null) // Overridden below to prevent instant dismiss on validation failure
                .setNegativeButton("Cancel", null);

        AlertDialog alertDialog = builder.create();
        alertDialog.show();

        alertDialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            String name = editName.getText().toString().trim();
            String bio = editBio.getText().toString().trim();
            String photo = editPhoto.getText().toString().trim();
            String regionName = spinnerRegion.getText().toString().trim();
            String partyName = spinnerParty.getText().toString().trim();
            String electionName = spinnerElection.getText().toString().trim();

            if (name.isEmpty() || regionName.isEmpty() || partyName.isEmpty() || electionName.isEmpty()) {
                Toast.makeText(getContext(), "All main fields are required!", Toast.LENGTH_SHORT).show();
                return;
            }

            // Resolve ID references
            String partyId = "";
            for (PoliticalParty p : partiesList) {
                if (p.getPartyName().equals(partyName)) {
                    partyId = p.getPartyId();
                    break;
                }
            }

            String electionId = "";
            for (Election e : electionsList) {
                if (e.getElectionName().equals(electionName)) {
                    electionId = e.getElectionId();
                    break;
                }
            }

            String regionId = regionName.toLowerCase().replace(" ", "_").replace("-", "_");

            final String finalPartyId = partyId;
            final String finalRegionId = regionId;
            final String finalElectionId = electionId;
            
            setLoading(true);
            
            // Verify strict parliamentary electoral rules before saving candidate update
            com.google.firebase.firestore.FirebaseFirestore.getInstance().collection("candidates")
                .whereEqualTo("electionId", finalElectionId)
                .whereEqualTo("partyId", finalPartyId)
                .whereEqualTo("regionId", finalRegionId)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    if (queryDocumentSnapshots != null) {
                        for (com.google.firebase.firestore.DocumentSnapshot doc : queryDocumentSnapshots.getDocuments()) {
                            Candidate existingCand = doc.toObject(Candidate.class);
                            if (existingCand != null && existingCand.getCandidateId() != null &&
                                !existingCand.getCandidateId().equals(candidate.getCandidateId())) {
                                setLoading(false);
                                new AlertDialog.Builder(requireContext(), android.R.style.Theme_DeviceDefault_Dialog_Alert)
                                        .setTitle("Electoral Rule Restriction")
                                        .setMessage("Under Ethiopian Electoral Law, a political party can only put forward exactly ONE candidate per constituency (region) in a single election.\n\n\"" + partyName + "\" already has another candidate registered for \"" + regionName + "\".")
                                        .setPositiveButton("OK", null)
                                        .show();
                                return;
                            }
                        }
                    }

                    // Validation passed, update candidate
                    candidate.setCandidateName(name);
                    candidate.setBio(bio);
                    candidate.setPhotoUrl(photo);
                    candidate.setRegionId(finalRegionId);
                    candidate.setRegionName(regionName);
                    candidate.setPartyId(finalPartyId);
                    candidate.setPartyName(partyName);
                    candidate.setElectionId(finalElectionId);

                    adminViewModel.updateCandidate(candidate).observe(getViewLifecycleOwner(), result -> {
                        setLoading(false);
                        if (result.getStatus() == Result.Status.SUCCESS) {
                            Toast.makeText(getContext(), "Candidate updated successfully!", Toast.LENGTH_SHORT).show();
                            alertDialog.dismiss();
                            loadCandidates();
                        } else {
                            Toast.makeText(getContext(), "Update failed: " + result.getMessage(), Toast.LENGTH_LONG).show();
                        }
                    });
                })
                .addOnFailureListener(e -> {
                    setLoading(false);
                    Toast.makeText(getContext(), "Failed to verify election rules: " + e.getMessage(), Toast.LENGTH_LONG).show();
                });
        });
    }

    private void confirmDeleteCandidate(Candidate candidate) {
        new AlertDialog.Builder(requireContext(), android.R.style.Theme_DeviceDefault_Dialog_Alert)
                .setTitle("🚨 CRITICAL WARNING")
                .setMessage("Are you absolutely sure you want to permanently delete candidate \"" + candidate.getCandidateName() + "\"?\n\nThis action cannot be undone and will delete all references to this candidate.")
                .setPositiveButton("Yes, Delete Permanently", (dialog, which) -> {
                    setLoading(true);
                    adminViewModel.deleteCandidate(candidate.getCandidateId()).observe(getViewLifecycleOwner(), result -> {
                        setLoading(false);
                        if (result.getStatus() == Result.Status.SUCCESS) {
                            Toast.makeText(getContext(), "Candidate deleted successfully!", Toast.LENGTH_SHORT).show();
                            loadCandidates();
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
