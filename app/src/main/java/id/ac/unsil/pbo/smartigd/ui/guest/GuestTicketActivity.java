package id.ac.unsil.pbo.smartigd.ui.guest;

import android.os.Bundle;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import id.ac.unsil.pbo.smartigd.databinding.ActivityGuestTicketBinding;
import id.ac.unsil.pbo.smartigd.model.PublicTicketStatus;
import id.ac.unsil.pbo.smartigd.model.enums.StatusAntrean;
import id.ac.unsil.pbo.smartigd.ui.common.TriageUiHelper;
import id.ac.unsil.pbo.smartigd.viewmodel.GuestTicketViewModel;
import id.ac.unsil.pbo.smartigd.viewmodel.UiState;

/**
 * Layar pemantauan tiket khusus Pasien & Keluarga (Opsi A: Nomor Tiket + Kode Verifikasi 4 digit).
 */
public class GuestTicketActivity extends AppCompatActivity {
    private ActivityGuestTicketBinding binding;
    private GuestTicketViewModel viewModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityGuestTicketBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        binding.toolbar.setNavigationOnClickListener(v -> finish());

        viewModel = new ViewModelProvider(this).get(GuestTicketViewModel.class);

        binding.btnCheckTicket.setOnClickListener(v -> {
            String nomor = binding.etTicketNumber.getText() == null ? "" : binding.etTicketNumber.getText().toString();
            String kode = binding.etVerificationCode.getText() == null ? "" : binding.etVerificationCode.getText().toString();
            viewModel.cariTiket(nomor, kode);
        });

        viewModel.getTicketState().observe(this, state -> {
            boolean loading = state.getStatus() == UiState.Status.LOADING;
            binding.progressBar.setVisibility(loading ? View.VISIBLE : View.GONE);
            binding.btnCheckTicket.setEnabled(!loading);

            if (state.getStatus() == UiState.Status.ERROR || state.getStatus() == UiState.Status.EMPTY) {
                binding.cardResult.setVisibility(View.GONE);
                binding.tvFeedback.setVisibility(View.VISIBLE);
                binding.tvFeedback.setText(state.getMessage());
            } else if (state.getStatus() == UiState.Status.SUCCESS && state.getData() != null) {
                binding.tvFeedback.setVisibility(View.GONE);
                renderTicket(state.getData());
            } else {
                binding.tvFeedback.setVisibility(View.GONE);
                binding.cardResult.setVisibility(View.GONE);
            }
        });
    }

    private void renderTicket(PublicTicketStatus status) {
        binding.cardResult.setVisibility(View.VISIBLE);
        binding.tvTicketHero.setText(status.getNomorTiket());
        binding.tvMaskedPatient.setText("Pasien: " + status.getInisialPasien());
        binding.tvTicketStatus.setText("Status: " + status.getStatus().getLabel());

        TriageUiHelper.applyTriageDotAndBadge(
                this, status.getPrioritas(), binding.viewTriageDot, binding.tvPriorityBadge);

        if (status.getStatus() == StatusAntrean.MENUNGGU) {
            binding.layoutQueueInfo.setVisibility(View.VISIBLE);
            binding.tvQueuePosition.setText("#" + status.getPosisiAntrean());
            binding.tvEstimatedWait.setText("~" + status.getEstimasiTungguMenit() + " mnt");
        } else {
            binding.layoutQueueInfo.setVisibility(View.GONE);
        }

        if (!status.getNamaDokter().isEmpty() || !status.getNamaRuang().isEmpty()) {
            binding.layoutAssignedInfo.setVisibility(View.VISIBLE);
            binding.tvAssignedDoctor.setText("Dokter: " + status.getNamaDokter());
            binding.tvAssignedRoom.setText("Ruang: " + status.getNamaRuang());
        } else {
            binding.layoutAssignedInfo.setVisibility(View.GONE);
        }
    }
}
