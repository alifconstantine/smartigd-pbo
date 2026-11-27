package id.ac.unsil.pbo.smartigd.ui.dokter;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.card.MaterialCardView;

import id.ac.unsil.pbo.smartigd.R;
import id.ac.unsil.pbo.smartigd.databinding.ActivityDokterMainBinding;
import id.ac.unsil.pbo.smartigd.databinding.SheetCompleteHandlingBinding;
import id.ac.unsil.pbo.smartigd.model.AlokasiPenanganan;
import id.ac.unsil.pbo.smartigd.model.FasilitasPelayanan;
import id.ac.unsil.pbo.smartigd.model.TiketAntrean;
import id.ac.unsil.pbo.smartigd.model.enums.StatusAkhirPasien;
import id.ac.unsil.pbo.smartigd.model.enums.StatusDokter;
import id.ac.unsil.pbo.smartigd.ui.auth.WelcomeActivity;
import id.ac.unsil.pbo.smartigd.ui.common.FloatingPillNavBar;
import id.ac.unsil.pbo.smartigd.ui.common.TriageUiHelper;
import id.ac.unsil.pbo.smartigd.viewmodel.AuthViewModel;
import id.ac.unsil.pbo.smartigd.viewmodel.DokterViewModel;
import id.ac.unsil.pbo.smartigd.viewmodel.UiState;

import java.util.Arrays;
import java.util.List;

/**
 * Dashboard Role DOKTER dengan FloatingPillNavBar bouncy, Segmented Status Toggle,
 * dan Material 3 BottomSheetDialog penyelesaian penanganan.
 */
public class DokterMainActivity extends AppCompatActivity {
    private static final int TAB_ACTIVE = 1;
    private static final int TAB_HISTORY = 2;

    private ActivityDokterMainBinding binding;
    private DokterViewModel viewModel;
    private AuthViewModel authViewModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityDokterMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        viewModel = new ViewModelProvider(this).get(DokterViewModel.class);
        authViewModel = new ViewModelProvider(this).get(AuthViewModel.class);

        binding.toolbar.setOnMenuItemClickListener(item -> {
            if (item.getItemId() == R.id.action_logout) {
                authViewModel.logout();
                Intent i = new Intent(this, WelcomeActivity.class);
                i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(i);
                finish();
                return true;
            }
            return false;
        });

        binding.floatingNav.setTabs(Arrays.asList(
                new FloatingPillNavBar.TabItem(TAB_ACTIVE, "Pasien Aktif", R.drawable.ic_stethoscope),
                new FloatingPillNavBar.TabItem(TAB_HISTORY, "Riwayat", R.drawable.ic_triage)
        ), (tabId, index) -> {
            if (tabId == TAB_ACTIVE) {
                FloatingPillNavBar.animateTabSwitch(binding.sectionActive, binding.sectionHistory);
            } else {
                FloatingPillNavBar.animateTabSwitch(binding.sectionHistory, binding.sectionActive);
            }
            viewModel.refreshDataDokter();
        });

        binding.btnSetAvailable.setOnClickListener(v -> viewModel.ubahStatusJaga(StatusDokter.TERSEDIA));
        binding.btnSetBreak.setOnClickListener(v -> viewModel.ubahStatusJaga(StatusDokter.ISTIRAHAT));
        binding.btnCompleteHandling.setOnClickListener(v -> showCompleteBottomSheet());

        observeViewModel();
        viewModel.refreshDataDokter();
    }

    private void observeViewModel() {
        viewModel.getDokterProfile().observe(this, dokter -> {
            if (dokter == null) return;
            binding.tvDoctorName.setText(dokter.getNamaLengkap());
            binding.tvDoctorSpec.setText(dokter.getSpesialisasi() + "  ·  " + dokter.getStatusDokter().getLabel());
            boolean handling = dokter.getStatusDokter() == StatusDokter.MENANGANI;
            binding.btnSetAvailable.setEnabled(!handling);
            binding.btnSetBreak.setEnabled(!handling);
            if (dokter.getStatusDokter() == StatusDokter.TERSEDIA) {
                binding.toggleDuty.check(R.id.btnSetAvailable);
            } else if (dokter.getStatusDokter() == StatusDokter.ISTIRAHAT) {
                binding.toggleDuty.check(R.id.btnSetBreak);
            }
        });

        viewModel.getActiveHandlingState().observe(this, state -> {
            if (state.getStatus() == UiState.Status.SUCCESS && state.getData() != null) {
                binding.tvEmptyActive.setVisibility(View.GONE);
                renderActivePatient(state.getData());
            } else {
                binding.cardActivePatient.setVisibility(View.GONE);
                binding.tvEmptyActive.setVisibility(View.VISIBLE);
                binding.tvEmptyActive.setText(state.getMessage());
            }
        });

        viewModel.getRiwayatPasien().observe(this, this::renderHistory);

        viewModel.getActionFeedback().observe(this, state -> {
            if (state.getMessage() != null) {
                Toast.makeText(this, state.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }

    private void renderActivePatient(AlokasiPenanganan alokasi) {
        binding.cardActivePatient.setVisibility(View.VISIBLE);
        TiketAntrean t = alokasi.getTiket();
        binding.tvActiveTicket.setText(t.getNomorTiket());
        binding.tvActivePatientName.setText(t.getPasien().getNamaLengkap() + " (" + t.getPasien().getUsia() + " th)");
        binding.tvActiveComplaint.setText(t.getKeluhanUtama());
        binding.tvActiveVitals.setText(t.getTandaVital().getRingkasanVital());

        StringBuilder resInfo = new StringBuilder("Ruang: ").append(alokasi.getRuang().getNamaRuang());
        if (!alokasi.getDaftarFasilitas().isEmpty()) {
            resInfo.append("\nAlat medis: ");
            for (int i = 0; i < alokasi.getDaftarFasilitas().size(); i++) {
                FasilitasPelayanan f = alokasi.getDaftarFasilitas().get(i);
                if (i > 0) resInfo.append(", ");
                resInfo.append(f.getNamaAlat());
            }
        }
        binding.tvActiveResources.setText(resInfo.toString());

        TriageUiHelper.applyTriageDotAndBadge(
                this, t.getPrioritas(), binding.viewActiveDot, binding.tvActiveBadge);
    }

    private void renderHistory(List<TiketAntrean> riwayat) {
        binding.containerHistory.removeAllViews();
        if (riwayat == null || riwayat.isEmpty()) {
            TextView tv = new TextView(this);
            tv.setText("Belum ada riwayat pasien yang selesai ditangani.");
            tv.setTextColor(getColor(R.color.color_text_secondary));
            tv.setPadding(8, 32, 8, 16);
            binding.containerHistory.addView(tv);
            return;
        }
        float d = getResources().getDisplayMetrics().density;
        for (TiketAntrean t : riwayat) {
            MaterialCardView card = new MaterialCardView(this);
            card.setCardBackgroundColor(getColor(R.color.color_surface_card));
            card.setRadius(14 * d);
            card.setCardElevation(0f);
            card.setStrokeWidth(0);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            lp.bottomMargin = (int) (10 * d);
            card.setLayoutParams(lp);

            TextView item = new TextView(this);
            String akhir = t.getCatatanTindakan() == null ? "-" : t.getCatatanTindakan().getStatusAkhir().getLabel();
            String diag = t.getCatatanTindakan() == null ? "-" : t.getCatatanTindakan().getDiagnosisAwal();
            item.setText(t.getNomorTiket() + " — " + t.getPasien().getNamaLengkap()
                    + "\nDiagnosis: " + diag + "\nKeputusan: " + akhir);
            item.setTextColor(getColor(R.color.color_text_primary));
            item.setPadding((int) (16 * d), (int) (14 * d), (int) (16 * d), (int) (14 * d));
            card.addView(item);
            binding.containerHistory.addView(card);
        }
    }

    private void showCompleteBottomSheet() {
        BottomSheetDialog dialog = new BottomSheetDialog(this);
        SheetCompleteHandlingBinding sheet = SheetCompleteHandlingBinding.inflate(getLayoutInflater());
        dialog.setContentView(sheet.getRoot());

        String[] outcomes = new String[StatusAkhirPasien.values().length];
        for (int i = 0; i < StatusAkhirPasien.values().length; i++) {
            outcomes[i] = StatusAkhirPasien.values()[i].getLabel();
        }
        final int[] selectedOutcome = {0};
        sheet.actOutcome.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, outcomes));
        sheet.actOutcome.setText(outcomes[0], false);
        sheet.actOutcome.setOnItemClickListener((p, v, pos, id) -> selectedOutcome[0] = pos);

        sheet.btnConfirmComplete.setOnClickListener(v -> {
            String diag = sheet.etDiagnosis.getText() == null ? "" : sheet.etDiagnosis.getText().toString();
            String notes = sheet.etActionNotes.getText() == null ? "" : sheet.etActionNotes.getText().toString();
            viewModel.selesaikanPenangananAktif(diag, notes, StatusAkhirPasien.values()[selectedOutcome[0]]);
            dialog.dismiss();
        });
        dialog.show();
    }
}
