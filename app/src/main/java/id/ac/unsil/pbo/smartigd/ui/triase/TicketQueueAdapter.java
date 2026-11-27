package id.ac.unsil.pbo.smartigd.ui.triase;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import id.ac.unsil.pbo.smartigd.databinding.ItemTicketQueueBinding;
import id.ac.unsil.pbo.smartigd.model.TiketAntrean;
import id.ac.unsil.pbo.smartigd.model.enums.PrioritasTriase;
import id.ac.unsil.pbo.smartigd.ui.common.TriageUiHelper;

import java.util.ArrayList;
import java.util.List;

/**
 * Adapter RecyclerView untuk kartu antrean prioritas IGD (Triage Ticket Card).
 */
public class TicketQueueAdapter extends RecyclerView.Adapter<TicketQueueAdapter.ViewHolder> {

    public interface OnEscalateClickListener {
        void onEscalate(TiketAntrean tiket);
    }

    private final List<TiketAntrean> items = new ArrayList<>();
    private final OnEscalateClickListener escalateListener;

    public TicketQueueAdapter(OnEscalateClickListener escalateListener) {
        this.escalateListener = escalateListener;
    }

    public void submitList(List<TiketAntrean> newItems) {
        items.clear();
        if (newItems != null) {
            items.addAll(newItems);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemTicketQueueBinding binding = ItemTicketQueueBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new ViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        TiketAntrean tiket = items.get(position);
        long now = System.currentTimeMillis();
        int skor = tiket.hitungSkorPrioritas(now);
        long tungguMnt = tiket.hitungMenitMenunggu(now);

        holder.binding.tvTicketNo.setText(tiket.getNomorTiket() + "  ·  PIN " + tiket.getKodeVerifikasi());
        holder.binding.tvPatientName.setText(tiket.getPasien().getNamaLengkap() + " (" + tiket.getPasien().getUsia() + " th)");
        holder.binding.tvComplaint.setText(tiket.getKeluhanUtama());
        holder.binding.tvMeta.setText("Skor " + skor + "  ·  Tunggu " + tungguMnt + " mnt  ·  SpO2 "
                + tiket.getTandaVital().getSaturasiOksigenPersen() + "%");

        TriageUiHelper.applyTriageDotAndBadge(
                holder.itemView.getContext(),
                tiket.getPrioritas(),
                holder.binding.viewDot,
                holder.binding.tvBadge
        );

        boolean canEscalate = tiket.getPrioritas() != PrioritasTriase.MERAH;
        holder.binding.btnEscalate.setVisibility(canEscalate ? View.VISIBLE : View.GONE);
        holder.binding.btnEscalate.setOnClickListener(v -> {
            if (escalateListener != null) {
                escalateListener.onEscalate(tiket);
            }
        });
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static final class ViewHolder extends RecyclerView.ViewHolder {
        final ItemTicketQueueBinding binding;

        ViewHolder(ItemTicketQueueBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}
