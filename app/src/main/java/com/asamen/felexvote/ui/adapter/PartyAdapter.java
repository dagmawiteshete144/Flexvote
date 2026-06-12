package com.asamen.felexvote.ui.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.asamen.felexvote.R;
import com.asamen.felexvote.data.model.PoliticalParty;
import com.asamen.felexvote.databinding.ItemPartyBinding;
import com.bumptech.glide.Glide;

import java.util.ArrayList;
import java.util.List;

public class PartyAdapter extends RecyclerView.Adapter<PartyAdapter.ViewHolder> {

    private final List<PoliticalParty> parties = new ArrayList<>();
    private final OnPartyClickListener listener;

    public interface OnPartyClickListener {
        void onPartyClick(PoliticalParty party);
    }

    public PartyAdapter(OnPartyClickListener listener) {
        this.listener = listener;
    }

    public void setParties(List<PoliticalParty> newParties) {
        this.parties.clear();
        if (newParties != null) {
            this.parties.addAll(newParties);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemPartyBinding binding = ItemPartyBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new ViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        holder.bind(parties.get(position));
    }

    @Override
    public int getItemCount() {
        return parties.size();
    }

    class ViewHolder extends RecyclerView.ViewHolder {
        private final ItemPartyBinding binding;

        ViewHolder(ItemPartyBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(PoliticalParty party) {
            binding.txtPartyName.setText(party.getPartyName());
            binding.txtPartyAbbreviation.setText(party.getAbbreviation());

            if (party.getSymbolUrl() != null && !party.getSymbolUrl().isEmpty()) {
                Glide.with(itemView.getContext())
                        .load(party.getSymbolUrl())
                        .placeholder(R.drawable.ic_parties)
                        .error(R.drawable.ic_parties)
                        .into(binding.imgPartyLogo);
            } else {
                binding.imgPartyLogo.setImageResource(R.drawable.ic_parties);
            }

            itemView.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onPartyClick(party);
                }
            });
        }
    }
}
