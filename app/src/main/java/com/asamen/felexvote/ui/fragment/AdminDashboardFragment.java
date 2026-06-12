package com.asamen.felexvote.ui.fragment;

import android.app.AlertDialog;
import android.os.Bundle;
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
import com.asamen.felexvote.data.model.Candidate;
import com.asamen.felexvote.data.model.Election;
import com.asamen.felexvote.data.model.PoliticalParty;
import com.asamen.felexvote.data.repository.Result;
import com.asamen.felexvote.databinding.FragmentAdminDashboardBinding;
import com.asamen.felexvote.ui.viewmodel.AdminViewModel;
import com.asamen.felexvote.ui.viewmodel.ElectionViewModel;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class AdminDashboardFragment extends Fragment {

    private FragmentAdminDashboardBinding binding;
    private AdminViewModel adminViewModel;
    private ElectionViewModel electionViewModel;

    // Data caches for dropdowns
    private List<PoliticalParty> partiesList  = new ArrayList<>();
    private List<Election>       electionsList = new ArrayList<>();
    private String[] regions;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentAdminDashboardBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        adminViewModel    = new ViewModelProvider(this).get(AdminViewModel.class);
        electionViewModel = new ViewModelProvider(this).get(ElectionViewModel.class);

        binding.btnBack.setOnClickListener(v -> Navigation.findNavController(view).navigateUp());

        setupDropdowns();
        setupClickListeners();
        loadElectionsForManagement();
    }

    // ─────────────────────── Dropdown setup ───────────────────────

    private void setupDropdowns() {
        regions = getResources().getStringArray(R.array.ethiopian_regions);
        ArrayAdapter<String> regionAdapter = new ArrayAdapter<>(requireContext(),
                R.layout.item_dropdown, regions);
        binding.spinnerCandidateRegion.setAdapter(regionAdapter);

        electionViewModel.getParties().observe(getViewLifecycleOwner(), result -> {
            if (result.getStatus() == Result.Status.SUCCESS && result.getData() != null) {
                partiesList = result.getData();
                List<String> partyNames = new ArrayList<>();
                for (PoliticalParty p : partiesList) partyNames.add(p.getPartyName());
                binding.spinnerCandidateParty.setAdapter(
                        new ArrayAdapter<>(requireContext(), R.layout.item_dropdown, partyNames));
            }
        });

        // Election dropdown for "Add Candidate" section
        adminViewModel.getAllElections().observe(getViewLifecycleOwner(), result -> {
            if (result.getStatus() == Result.Status.SUCCESS && result.getData() != null) {
                electionsList = result.getData();
                List<String> names = new ArrayList<>();
                for (Election e : electionsList) names.add(e.getElectionName());
                binding.spinnerCandidateElection.setAdapter(
                        new ArrayAdapter<>(requireContext(), R.layout.item_dropdown, names));
            }
        });
    }

    // ─────────────────────── Election management list ───────────────────────

    private void loadElectionsForManagement() {
        adminViewModel.getAllElections().observe(getViewLifecycleOwner(), result -> {
            if (!isAdded()) return;
            if (result.getStatus() == Result.Status.SUCCESS && result.getData() != null) {
                renderElectionManagementList(result.getData());
            }
        });
    }

    private void renderElectionManagementList(List<Election> elections) {
        binding.layoutElectionList.removeAllViews();

        if (elections.isEmpty()) {
            android.widget.TextView empty = new android.widget.TextView(requireContext());
            empty.setText("No elections created yet.");
            empty.setTextColor(getResources().getColor(R.color.text_secondary, null));
            empty.setPadding(0, 8, 0, 8);
            binding.layoutElectionList.addView(empty);
            return;
        }

        SimpleDateFormat sdf = new SimpleDateFormat("MMM dd yyyy", Locale.US);
        for (Election election : elections) {
            View row = LayoutInflater.from(requireContext())
                    .inflate(R.layout.item_election_manage, binding.layoutElectionList, false);

            android.widget.TextView txtName   = row.findViewById(R.id.txt_election_name);
            android.widget.TextView txtStatus = row.findViewById(R.id.txt_election_status);
            android.widget.TextView txtDates  = row.findViewById(R.id.txt_election_dates);
            android.widget.Button   btnToggle = row.findViewById(R.id.btn_toggle_status);

            txtName.setText(election.getElectionName());
            txtStatus.setText(election.getStatus());

            String start = election.getStartDate() != null ? sdf.format(election.getStartDate()) : "?";
            String end   = election.getEndDate()   != null ? sdf.format(election.getEndDate())   : "?";
            txtDates.setText(start + "  →  " + end);

            boolean isActive = Election.STATUS_ACTIVE.equals(election.getStatus());
            btnToggle.setText(isActive ? "Deactivate" : "Activate");
            btnToggle.setBackgroundTintList(android.content.res.ColorStateList.valueOf(
                    getResources().getColor(isActive ? R.color.text_error : R.color.accent_green, null)));

            btnToggle.setOnClickListener(v -> {
                String nextStatus = isActive ? Election.STATUS_UPCOMING : Election.STATUS_ACTIVE;
                String msg = isActive
                        ? "Deactivate \"" + election.getElectionName() + "\"?"
                        : "Activate \"" + election.getElectionName() + "\"? Only ONE election should be active at a time.";

                new AlertDialog.Builder(requireContext())
                        .setTitle("Confirm Election Action")
                        .setMessage(msg)
                        .setPositiveButton("Yes, Proceed", (d, w) -> {
                            setLoading(true);
                            adminViewModel.updateElectionStatus(election.getElectionId(), nextStatus)
                                    .observe(getViewLifecycleOwner(), res -> {
                                        setLoading(false);
                                        if (res.getStatus() == Result.Status.SUCCESS) {
                                            Toast.makeText(getContext(),
                                                    "Election status updated to " + nextStatus,
                                                    Toast.LENGTH_SHORT).show();
                                        } else {
                                            Toast.makeText(getContext(),
                                                    "Failed: " + res.getMessage(),
                                                    Toast.LENGTH_LONG).show();
                                        }
                                    });
                        })
                        .setNegativeButton("Cancel", null)
                        .show();
            });

            // Click row to edit or delete the election
            row.setOnClickListener(v -> {
                CharSequence[] options = {"📝 Edit Election Details", "🗑️ Delete Election (Permanent)"};
                new AlertDialog.Builder(requireContext())
                        .setTitle("Manage: " + election.getElectionName())
                        .setItems(options, (dialog, which) -> {
                            if (which == 0) {
                                showEditElectionDialog(election);
                            } else if (which == 1) {
                                confirmDeleteElection(election);
                            }
                        })
                        .show();
            });

            binding.layoutElectionList.addView(row);
        }
    }

    // ─────────────────────── Click listeners ───────────────────────

    private void setupClickListeners() {
        binding.btnCreateElection.setOnClickListener(v -> performCreateElection());
        binding.btnAddParty.setOnClickListener(v -> performAddParty());
        binding.btnAddCandidate.setOnClickListener(v -> performAddCandidate());
        binding.btnPromoteOfficer.setOnClickListener(v -> performPromoteOfficer());
    }

    // ─────────────────────── Create Election ───────────────────────

    private Date parseDate(String dateStr) throws ParseException {
        String[] formats = {"yyyy-MM-dd", "yyyy/MM/dd", "dd/MM/yyyy", "dd-MM-yyyy", "MM/dd/yyyy"};
        for (String format : formats) {
            try {
                SimpleDateFormat sdf = new SimpleDateFormat(format, Locale.US);
                sdf.setLenient(false);
                return sdf.parse(dateStr);
            } catch (ParseException ignored) {}
        }
        throw new ParseException("Invalid date: " + dateStr, 0);
    }

    private void performCreateElection() {
        String name     = binding.editElectionName.getText().toString().trim();
        String startStr = binding.editStartDate.getText().toString().trim();
        String endStr   = binding.editEndDate.getText().toString().trim();

        if (name.isEmpty() || startStr.isEmpty() || endStr.isEmpty()) {
            Toast.makeText(getContext(), "All election fields are required", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            Date startDate = parseDate(startStr);
            Date endDate   = parseDate(endStr);
            if (!endDate.after(startDate)) {
                Toast.makeText(getContext(), "End date must be after start date", Toast.LENGTH_SHORT).show();
                return;
            }

            Election election = new Election(name, "", startDate, endDate);
            setLoading(true);
            adminViewModel.createElection(election).observe(getViewLifecycleOwner(), result -> {
                setLoading(false);
                if (result.getStatus() == Result.Status.SUCCESS) {
                    Toast.makeText(getContext(),
                            "Election \"" + name + "\" created! Go to Election Management below to activate it.",
                            Toast.LENGTH_LONG).show();
                    binding.editElectionName.setText("");
                    binding.editStartDate.setText("");
                    binding.editEndDate.setText("");
                } else {
                    Toast.makeText(getContext(), "Failed: " + result.getMessage(), Toast.LENGTH_LONG).show();
                }
            });

        } catch (ParseException e) {
            Toast.makeText(getContext(), "Use date format: YYYY-MM-DD or DD/MM/YYYY", Toast.LENGTH_LONG).show();
        }
    }

    // ─────────────────────── Add Party ───────────────────────

    private void performAddParty() {
        String name    = binding.editPartyName.getText().toString().trim();
        String abbrev  = binding.editPartyAbbrev.getText().toString().trim();
        String logoUrl = binding.editPartyLogo.getText().toString().trim();

        if (name.isEmpty() || abbrev.isEmpty()) {
            Toast.makeText(getContext(), "Party name and abbreviation are required", Toast.LENGTH_SHORT).show();
            return;
        }

        PoliticalParty party = new PoliticalParty(name, abbrev, logoUrl, "");
        if (!logoUrl.isEmpty()) party.setSymbolUrl(logoUrl);

        setLoading(true);
        adminViewModel.addParty(party).observe(getViewLifecycleOwner(), result -> {
            setLoading(false);
            if (result.getStatus() == Result.Status.SUCCESS) {
                Toast.makeText(getContext(), "Party \"" + name + "\" added!", Toast.LENGTH_SHORT).show();
                binding.editPartyName.setText("");
                binding.editPartyAbbrev.setText("");
                binding.editPartyLogo.setText("");
            } else {
                Toast.makeText(getContext(), "Failed: " + result.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }

    // ─────────────────────── Add Candidate ───────────────────────

    private void performAddCandidate() {
        String name       = binding.editCandidateName.getText().toString().trim();
        String partyName  = binding.spinnerCandidateParty.getText().toString().trim();
        String regionName = binding.spinnerCandidateRegion.getText().toString().trim();
        String photoUrl   = binding.editCandidatePhoto.getText().toString().trim();
        String electionName = binding.spinnerCandidateElection.getText().toString().trim();

        if (name.isEmpty() || partyName.isEmpty() || regionName.isEmpty() || electionName.isEmpty()) {
            Toast.makeText(getContext(),
                    "All fields (name, party, region, election) are required", Toast.LENGTH_SHORT).show();
            return;
        }

        // Resolve party ID
        String partyId = "";
        for (PoliticalParty party : partiesList) {
            if (party.getPartyName().equals(partyName)) {
                partyId = party.getPartyId();
                break;
            }
        }

        // Resolve election ID
        String electionId = "";
        for (Election election : electionsList) {
            if (election.getElectionName().equals(electionName)) {
                electionId = election.getElectionId();
                break;
            }
        }

        if (electionId.isEmpty()) {
            Toast.makeText(getContext(), "Please select a valid election", Toast.LENGTH_SHORT).show();
            return;
        }

        String regionId = regionName.toLowerCase().replace(" ", "_").replace("-", "_");
        Candidate candidate = new Candidate(name, partyId, partyName, regionId, regionName, "");
        candidate.setElectionId(electionId);
        if (!photoUrl.isEmpty()) candidate.setPhotoUrl(photoUrl);

        final String finalPartyId = partyId;
        final String finalRegionId = regionId;
        final String finalElectionId = electionId;
        
        setLoading(true);
        
        // Query existing candidates for this election first to enforce strict parliamentary electoral rules
        com.google.firebase.firestore.FirebaseFirestore.getInstance().collection("candidates")
            .whereEqualTo("electionId", finalElectionId)
            .whereEqualTo("partyId", finalPartyId)
            .whereEqualTo("regionId", finalRegionId)
            .get()
            .addOnSuccessListener(queryDocumentSnapshots -> {
                if (queryDocumentSnapshots != null && !queryDocumentSnapshots.isEmpty()) {
                    setLoading(false);
                    new AlertDialog.Builder(requireContext(), android.R.style.Theme_DeviceDefault_Dialog_Alert)
                            .setTitle("Electoral Rule Restriction")
                            .setMessage("Under Ethiopian Electoral Law, a political party can only put forward exactly ONE candidate per constituency (region) in a single election.\n\n\"" + partyName + "\" already has a candidate registered for \"" + regionName + "\".")
                            .setPositiveButton("OK", null)
                            .show();
                } else {
                    // Validation passed, create the candidate
                    adminViewModel.addCandidate(candidate).observe(getViewLifecycleOwner(), result -> {
                        setLoading(false);
                        if (result.getStatus() == Result.Status.SUCCESS) {
                            Toast.makeText(getContext(),
                                    "Candidate \"" + name + "\" added to \"" + electionName + "\"!",
                                    Toast.LENGTH_SHORT).show();
                            binding.editCandidateName.setText("");
                            binding.spinnerCandidateParty.setText("");
                            binding.spinnerCandidateRegion.setText("");
                            binding.spinnerCandidateElection.setText("");
                            binding.editCandidatePhoto.setText("");
                        } else {
                            Toast.makeText(getContext(), "Failed: " + result.getMessage(), Toast.LENGTH_LONG).show();
                        }
                    });
                }
            })
            .addOnFailureListener(e -> {
                setLoading(false);
                Toast.makeText(getContext(), "Failed to verify election rules: " + e.getMessage(), Toast.LENGTH_LONG).show();
            });
    }

    private void showEditElectionDialog(Election election) {
        View dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_edit_election, null);
        com.google.android.material.textfield.TextInputEditText editName = dialogView.findViewById(R.id.edit_el_name);
        com.google.android.material.textfield.TextInputEditText editStart = dialogView.findViewById(R.id.edit_el_start);
        com.google.android.material.textfield.TextInputEditText editEnd = dialogView.findViewById(R.id.edit_el_end);

        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
        editName.setText(election.getElectionName());
        if (election.getStartDate() != null) editStart.setText(sdf.format(election.getStartDate()));
        if (election.getEndDate() != null) editEnd.setText(sdf.format(election.getEndDate()));

        AlertDialog.Builder builder = new AlertDialog.Builder(requireContext());
        builder.setView(dialogView)
                .setTitle("Edit Election Info")
                .setPositiveButton("Save Changes", null)
                .setNegativeButton("Cancel", null);

        AlertDialog alertDialog = builder.create();
        alertDialog.show();

        alertDialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            String name = editName.getText().toString().trim();
            String startStr = editStart.getText().toString().trim();
            String endStr = editEnd.getText().toString().trim();

            if (name.isEmpty() || startStr.isEmpty() || endStr.isEmpty()) {
                Toast.makeText(getContext(), "All fields are required!", Toast.LENGTH_SHORT).show();
                return;
            }

            try {
                Date startDate = parseDate(startStr);
                Date endDate = parseDate(endStr);

                if (!endDate.after(startDate)) {
                    Toast.makeText(getContext(), "End date must be after start date", Toast.LENGTH_SHORT).show();
                    return;
                }

                election.setElectionName(name);
                election.setStartDate(startDate);
                election.setEndDate(endDate);

                setLoading(true);
                adminViewModel.updateElection(election).observe(getViewLifecycleOwner(), result -> {
                    setLoading(false);
                    if (result.getStatus() == Result.Status.SUCCESS) {
                        Toast.makeText(getContext(), "Election updated successfully!", Toast.LENGTH_SHORT).show();
                        alertDialog.dismiss();
                        loadElectionsForManagement();
                    } else {
                        Toast.makeText(getContext(), "Failed: " + result.getMessage(), Toast.LENGTH_LONG).show();
                    }
                });

            } catch (ParseException e) {
                Toast.makeText(getContext(), "Invalid date format! Use YYYY-MM-DD", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void confirmDeleteElection(Election election) {
        new AlertDialog.Builder(requireContext(), android.R.style.Theme_DeviceDefault_Dialog_Alert)
                .setTitle("🚨 CRITICAL WARNING")
                .setMessage("Are you absolutely sure you want to permanently delete the election \"" + election.getElectionName() + "\"?\n\nThis will permanently delete this election, all its candidates, and all cast ballots! This action CANNOT be undone.")
                .setPositiveButton("Yes, Delete Everything", (dialog, which) -> {
                    setLoading(true);
                    adminViewModel.deleteElection(election.getElectionId()).observe(getViewLifecycleOwner(), result -> {
                        setLoading(false);
                        if (result.getStatus() == Result.Status.SUCCESS) {
                            Toast.makeText(getContext(), "Election deleted successfully!", Toast.LENGTH_SHORT).show();
                            loadElectionsForManagement();
                        } else {
                            Toast.makeText(getContext(), "Failed: " + result.getMessage(), Toast.LENGTH_LONG).show();
                        }
                    });
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void setLoading(boolean isLoading) {
        binding.progressLoading.setVisibility(isLoading ? View.VISIBLE : View.GONE);
    }

    private void performPromoteOfficer() {
        String identifier = binding.editPromoteIdentifier.getText().toString().trim();
        if (identifier.isEmpty()) {
            Toast.makeText(getContext(), "Please enter a National ID or Email", Toast.LENGTH_SHORT).show();
            return;
        }

        setLoading(true);
        adminViewModel.promoteToOfficer(identifier).observe(getViewLifecycleOwner(), result -> {
            setLoading(false);
            if (result.getStatus() == Result.Status.SUCCESS) {
                Toast.makeText(getContext(), "User successfully promoted to Election Officer!", Toast.LENGTH_SHORT).show();
                binding.editPromoteIdentifier.setText("");
            } else {
                Toast.makeText(getContext(), "Failed: " + result.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
