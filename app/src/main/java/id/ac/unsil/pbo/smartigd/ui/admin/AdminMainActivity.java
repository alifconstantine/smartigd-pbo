package id.ac.unsil.pbo.smartigd.ui.admin;

import android.content.Intent;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;

import id.ac.unsil.pbo.smartigd.R;
import id.ac.unsil.pbo.smartigd.databinding.ActivityAdminMainBinding;
import id.ac.unsil.pbo.smartigd.model.FasilitasPelayanan;
import id.ac.unsil.pbo.smartigd.model.HasilSimulasi;
import id.ac.unsil.pbo.smartigd.model.StatistikIGD;
import id.ac.unsil.pbo.smartigd.model.enums.StatusFasilitas;
import id.ac.unsil.pbo.smartigd.model.enums.StatusRuang;
import id.ac.unsil.pbo.smartigd.model.room.RuangPemeriksaan;
import id.ac.unsil.pbo.smartigd.model.user.User;
import id.ac.unsil.pbo.smartigd.ui.auth.WelcomeActivity;
import id.ac.unsil.pbo.smartigd.ui.common.FloatingPillNavBar;
import id.ac.unsil.pbo.smartigd.ui.common.TriageUiHelper;
import id.ac.unsil.pbo.smartigd.viewmodel.AdminViewModel;
import id.ac.unsil.pbo.smartigd.viewmodel.AuthViewModel;
import id.ac.unsil.pbo.smartigd.viewmodel.UiState;

import java.util.Arrays;
import java.util.List;
import java.util.Locale;

/**
 * Dashboard Role ADMIN dengan FloatingPillNavBar bouncy & palet monokrom Cal.com.
 */
public class AdminMainActivity extends AppCompatActivity {
    private static final int TAB_OVERVIEW = 1;
    private static final int TAB_RESOURCES = 2;
    private static final int TAB_STAFF = 3;
    private static final int TAB_SIM = 4;

    private ActivityAdminMainBinding binding;
    private AdminViewModel viewModel;
    private AuthViewModel authViewModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityAdminMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        viewModel = new ViewModelProvider(this).get(AdminViewModel.class);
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
                new FloatingPillNavBar.TabItem(TAB_OVERVIEW, "Ringkas", R.drawable.ic_simulation),
                new FloatingPillNavBar.TabItem(TAB_RESOURCES, "Ruang", R.drawable.ic_room_bed),
                new FloatingPillNavBar.TabItem(TAB_STAFF, "Staf", R.drawable.ic_stethoscope),
                new FloatingPillNavBar.TabItem(TAB_SIM, "Simulasi", R.drawable.ic_triage)
        ), (tabId, index) -> {
            View target = binding.sectionOverview;
            if (tabId == TAB_RESOURCES) target = binding.sectionResources;
            else if (tabId == TAB_STAFF) target = binding.sectionStaff;
            else if (tabId == TAB_SIM) target = binding.sectionSim;

            FloatingPillNavBar.animateTabSwitch(
                    target,
                    binding.sectionOverview,
                    binding.sectionResources,
                    binding.sectionStaff,
                    binding.sectionSim
            );
            viewModel.refreshDashboard();
        });

        binding.btnAddRoom.setOnClickListener(v -> showAddRoomSheet());
        binding.btnAddFacility.setOnClickListener(v -> showAddFacilitySheet());

        binding.btnRunSimulation.setOnClickListener(v -> {
            String raw = binding.etSimCount.getText() == null ? "10" : binding.etSimCount.getText().toString().trim();
            int count = raw.isEmpty() ? 10 : Integer.parseInt(raw);
            viewModel.jalankanSimulasi(count, System.currentTimeMillis());
        });

        observeViewModel();
        viewModel.refreshDashboard();
    }

    private void observeViewModel() {
        viewModel.getStatistikLiveData().observe(this, this::renderStats);
        viewModel.getDaftarRuang().observe(this, this::renderRooms);
        viewModel.getDaftarFasilitas().observe(this, this::renderFacilities);
        viewModel.getDaftarStaf().observe(this, this::renderStaff);

        viewModel.getSimulationState().observe(this, state -> {
            if (state.getStatus() == UiState.Status.SUCCESS && state.getData() != null) {
                renderSimulationResult(state.getData());
            } else if (state.getStatus() == UiState.Status.ERROR) {
                Toast.makeText(this, state.getMessage(), Toast.LENGTH_LONG).show();
            }
        });

        viewModel.getActionFeedback().observe(this, state -> {
            if (state.getMessage() != null) {
                Toast.makeText(this, state.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void renderStats(StatistikIGD stat) {
        if (stat == null) return;
        binding.tvOccupancyHero.setText(String.format(Locale.ROOT, "%.0f%%", stat.getPersentaseOkupansiRuang()));
        binding.tvCountMerah.setText(String.valueOf(stat.getJumlahMenungguMerah()));
        binding.tvCountKuning.setText(String.valueOf(stat.getJumlahMenungguKuning()));
        binding.tvCountHijau.setText(String.valueOf(stat.getJumlahMenungguHijau()));

        String summary = String.format(
                Locale.ROOT,
                "Menunggu: %d  ·  Ditangani: %d  ·  Selesai: %d\n"
                        + "Dokter tersedia: %d / %d\n"
                        + "Ruang kosong: %d  ·  Terisi: %d  ·  Sterilisasi: %d\n"
                        + "Alat tersedia: %d / %d  ·  Rata-rata tunggu: %d mnt",
                stat.getTotalMenunggu(), stat.getTotalDitangani(), stat.getTotalSelesai(),
                stat.getDokterTersedia(), stat.getTotalDokter(),
                stat.getRuangKosong(), stat.getRuangTerisi(), stat.getRuangSterilisasi(),
                stat.getFasilitasTersedia(), stat.getTotalFasilitas(),
                stat.getRataRataWaktuTungguMenit()
        );
        binding.tvOverviewSummary.setText(summary);
    }

    private void renderRooms(List<RuangPemeriksaan> rooms) {
        binding.containerRooms.removeAllViews();
        float d = getResources().getDisplayMetrics().density;
        for (RuangPemeriksaan ruang : rooms) {
            MaterialCardView card = buildTonalCard();
            LinearLayout box = new LinearLayout(this);
            box.setOrientation(LinearLayout.VERTICAL);
            box.setPadding((int) (16 * d), (int) (14 * d), (int) (16 * d), (int) (14 * d));

            TextView title = new TextView(this);
            title.setText(ruang.getKodeRuang() + " — " + ruang.getNamaRuang());
            title.setTextColor(getColor(R.color.color_text_primary));
            title.setTextSize(15f);
            title.setTypeface(null, android.graphics.Typeface.BOLD);
            box.addView(title);

            TextView badge = new TextView(this);
            badge.setPadding((int) (10 * d), (int) (4 * d), (int) (10 * d), (int) (4 * d));
            badge.setTextSize(11.5f);
            badge.setTypeface(null, android.graphics.Typeface.BOLD);
            TriageUiHelper.applyRoomStatusBadge(this, ruang.getStatusRuang(), badge);
            LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            blp.topMargin = (int) (8 * d);
            badge.setLayoutParams(blp);
            box.addView(badge);

            if (ruang.getStatusRuang() == StatusRuang.STERILISASI) {
                MaterialButton btnSteril = new MaterialButton(this);
                btnSteril.setText(R.string.action_finish_sterilization);
                btnSteril.setAllCaps(false);
                btnSteril.setCornerRadius((int) (10 * d));
                LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
                slp.topMargin = (int) (10 * d);
                btnSteril.setLayoutParams(slp);
                btnSteril.setOnClickListener(v -> viewModel.selesaikanSterilisasiRuang(ruang.getIdRuang()));
                box.addView(btnSteril);
            }

            card.addView(box);
            binding.containerRooms.addView(card);
        }
    }

    private void renderFacilities(List<FasilitasPelayanan> facilities) {
        binding.containerFacilities.removeAllViews();
        float d = getResources().getDisplayMetrics().density;
        for (FasilitasPelayanan alat : facilities) {
            MaterialCardView card = buildTonalCard();
            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setPadding((int) (16 * d), (int) (14 * d), (int) (16 * d), (int) (14 * d));

            TextView info = new TextView(this);
            info.setText(alat.getKodeAlat() + " · " + alat.getNamaAlat() + "\n" + alat.getStatus().getLabel());
            info.setTextColor(getColor(R.color.color_text_primary));
            info.setTextSize(13.5f);
            info.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
            row.addView(info);

            if (alat.getStatus() != StatusFasilitas.DIGUNAKAN) {
                boolean sedangPerawatan = alat.getStatus() == StatusFasilitas.PERAWATAN;
                MaterialButton btnToggle = new MaterialButton(this, null, com.google.android.material.R.attr.materialButtonOutlinedStyle);
                btnToggle.setText(sedangPerawatan ? "Aktifkan" : "Perawatan");
                btnToggle.setAllCaps(false);
                btnToggle.setCornerRadius((int) (10 * d));
                btnToggle.setOnClickListener(v -> viewModel.togglePerawatanFasilitas(alat.getIdFasilitas(), !sedangPerawatan));
                row.addView(btnToggle);
            }

            card.addView(row);
            binding.containerFacilities.addView(card);
        }
    }

    private void renderStaff(List<User> staff) {
        binding.containerStaff.removeAllViews();
        float d = getResources().getDisplayMetrics().density;
        for (User u : staff) {
            MaterialCardView card = buildTonalCard();
            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setPadding((int) (14 * d), (int) (14 * d), (int) (14 * d), (int) (14 * d));

            TextView avatar = new TextView(this);
            avatar.setText(TriageUiHelper.getInitials(u.getNamaLengkap()));
            avatar.setGravity(Gravity.CENTER);
            avatar.setBackgroundResource(R.drawable.bg_monogram_circle);
            avatar.setTextColor(getColor(R.color.color_text_primary));
            avatar.setTypeface(null, android.graphics.Typeface.BOLD);
            int size = (int) (40 * d);
            LinearLayout.LayoutParams alp = new LinearLayout.LayoutParams(size, size);
            alp.rightMargin = (int) (14 * d);
            avatar.setLayoutParams(alp);
            row.addView(avatar);

            TextView info = new TextView(this);
            info.setText(u.getInfoRingkas() + "\n" + u.getEmail() + (u.isAktif() ? "" : " · Nonaktif"));
            info.setTextColor(getColor(R.color.color_text_primary));
            info.setTextSize(13f);
            info.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
            row.addView(info);

            if (u.getRole() != id.ac.unsil.pbo.smartigd.model.enums.UserRole.ADMIN) {
                MaterialButton btnToggle = new MaterialButton(this, null, com.google.android.material.R.attr.materialButtonOutlinedStyle);
                btnToggle.setText(u.isAktif() ? "Nonaktifkan" : "Aktifkan");
                btnToggle.setAllCaps(false);
                btnToggle.setCornerRadius((int) (10 * d));
                btnToggle.setOnClickListener(v -> viewModel.toggleStatusAktifStaf(u.getUid(), !u.isAktif()));
                row.addView(btnToggle);
            }

            card.addView(row);
            binding.containerStaff.addView(card);
        }
    }

    private void showAddRoomSheet() {
        com.google.android.material.bottomsheet.BottomSheetDialog dialog =
                new com.google.android.material.bottomsheet.BottomSheetDialog(this);
        id.ac.unsil.pbo.smartigd.databinding.SheetAddRoomBinding sheet =
                id.ac.unsil.pbo.smartigd.databinding.SheetAddRoomBinding.inflate(getLayoutInflater());
        dialog.setContentView(sheet.getRoot());

        String[] types = {"RESUSITASI", "TINDAKAN", "OBSERVASI"};
        final int[] selected = {0};
        sheet.actRoomType.setAdapter(new android.widget.ArrayAdapter<>(this, android.R.layout.simple_list_item_1, types));
        sheet.actRoomType.setText(types[0], false);
        sheet.actRoomType.setOnItemClickListener((p, v, pos, id) -> selected[0] = pos);

        sheet.btnConfirmAddRoom.setOnClickListener(v -> {
            String kode = sheet.etRoomCode.getText() == null ? "" : sheet.etRoomCode.getText().toString().trim().toUpperCase();
            String nama = sheet.etRoomName.getText() == null ? "" : sheet.etRoomName.getText().toString().trim();
            if (kode.isEmpty() || nama.isEmpty()) {
                Toast.makeText(this, "Kode dan nama ruang wajib diisi.", Toast.LENGTH_SHORT).show();
                return;
            }
            String idRuang = "R-" + kode;
            RuangPemeriksaan ruang;
            if (selected[0] == 0) {
                ruang = new id.ac.unsil.pbo.smartigd.model.room.RuangResusitasi(idRuang, kode, nama, 4);
            } else if (selected[0] == 1) {
                ruang = new id.ac.unsil.pbo.smartigd.model.room.RuangTindakan(idRuang, kode, nama, true);
            } else {
                ruang = new id.ac.unsil.pbo.smartigd.model.room.RuangObservasi(idRuang, kode, nama, 3);
            }
            viewModel.simpanRuang(ruang);
            dialog.dismiss();
        });
        dialog.show();
    }

    private void showAddFacilitySheet() {
        com.google.android.material.bottomsheet.BottomSheetDialog dialog =
                new com.google.android.material.bottomsheet.BottomSheetDialog(this);
        id.ac.unsil.pbo.smartigd.databinding.SheetAddFacilityBinding sheet =
                id.ac.unsil.pbo.smartigd.databinding.SheetAddFacilityBinding.inflate(getLayoutInflater());
        dialog.setContentView(sheet.getRoot());

        id.ac.unsil.pbo.smartigd.model.enums.JenisFasilitas[] jenisList =
                id.ac.unsil.pbo.smartigd.model.enums.JenisFasilitas.values();
        String[] labels = new String[jenisList.length];
        for (int i = 0; i < jenisList.length; i++) {
            labels[i] = jenisList[i].getLabel();
        }
        final int[] selected = {0};
        sheet.actFacilityType.setAdapter(new android.widget.ArrayAdapter<>(this, android.R.layout.simple_list_item_1, labels));
        sheet.actFacilityType.setText(labels[0], false);
        sheet.actFacilityType.setOnItemClickListener((p, v, pos, id) -> selected[0] = pos);

        sheet.btnConfirmAddFacility.setOnClickListener(v -> {
            String kode = sheet.etFacilityCode.getText() == null ? "" : sheet.etFacilityCode.getText().toString().trim().toUpperCase();
            String nama = sheet.etFacilityName.getText() == null ? "" : sheet.etFacilityName.getText().toString().trim();
            if (kode.isEmpty() || nama.isEmpty()) {
                Toast.makeText(this, "Kode dan nama alat wajib diisi.", Toast.LENGTH_SHORT).show();
                return;
            }
            FasilitasPelayanan alat = new FasilitasPelayanan("F-" + kode, kode, nama, jenisList[selected[0]]);
            viewModel.simpanFasilitas(alat);
            dialog.dismiss();
        });
        dialog.show();
    }

    private void renderSimulationResult(HasilSimulasi hasil) {
        binding.tvSimResult.setVisibility(View.VISIBLE);
        StringBuilder sb = new StringBuilder();
        sb.append("Ringkasan Simulasi Lonjakan\n")
                .append("• Pasien dibangkitkan: ").append(hasil.getTotalPasienDibangkitkan()).append("\n")
                .append("• Berhasil dialokasikan: ").append(hasil.getTotalBerhasilDialokasikan()).append("\n")
                .append("• Masih menunggu di antrean: ").append(hasil.getTotalMasihMenunggu()).append("\n");
        if (!hasil.getBottleneckTerdeteksi().isEmpty()) {
            sb.append("\nBottleneck terdeteksi:\n");
            for (String b : hasil.getBottleneckTerdeteksi()) {
                sb.append("• ").append(b).append("\n");
            }
        }
        sb.append("\nLog kejadian (terbaru):\n");
        List<String> logs = hasil.getLogKejadian();
        int limit = Math.min(logs.size(), 12);
        for (int i = 0; i < limit; i++) {
            sb.append("- ").append(logs.get(i)).append("\n");
        }
        binding.tvSimResult.setText(sb.toString());
    }

    private MaterialCardView buildTonalCard() {
        float d = getResources().getDisplayMetrics().density;
        MaterialCardView card = new MaterialCardView(this);
        card.setCardBackgroundColor(getColor(R.color.color_surface_card));
        card.setStrokeWidth(0);
        card.setRadius(14 * d);
        card.setCardElevation(0f);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.bottomMargin = (int) (10 * d);
        card.setLayoutParams(lp);
        return card;
    }
}
