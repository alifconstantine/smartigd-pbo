package id.ac.unsil.pbo.smartigd.ui.triase;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.google.android.material.bottomsheet.BottomSheetDialog;

import id.ac.unsil.pbo.smartigd.R;
import id.ac.unsil.pbo.smartigd.databinding.ActivityTriaseMainBinding;
import id.ac.unsil.pbo.smartigd.databinding.SheetEscalateBinding;
import id.ac.unsil.pbo.smartigd.model.TandaVital;
import id.ac.unsil.pbo.smartigd.model.TiketAntrean;
import id.ac.unsil.pbo.smartigd.model.enums.PrioritasTriase;
import id.ac.unsil.pbo.smartigd.model.enums.TingkatKesadaran;
import id.ac.unsil.pbo.smartigd.ui.auth.WelcomeActivity;
import id.ac.unsil.pbo.smartigd.ui.common.FloatingPillNavBar;
import id.ac.unsil.pbo.smartigd.viewmodel.AuthViewModel;
import id.ac.unsil.pbo.smartigd.viewmodel.TriaseViewModel;
import id.ac.unsil.pbo.smartigd.viewmodel.UiState;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Dashboard Role TRIASE dengan FloatingPillNavBar bouncy, Material 3 Segmented Buttons,
 * ExposedDropdownMenu, dan BottomSheetDialog eskalasi.
 */
public class TriaseMainActivity extends AppCompatActivity {
    private static final int TAB_QUEUE = 1;
    private static final int TAB_REGISTER = 2;

    private ActivityTriaseMainBinding binding;
    private TriaseViewModel viewModel;
    private AuthViewModel authViewModel;
    private TicketQueueAdapter adapter;
    private List<TiketAntrean> allQueueItems = new ArrayList<>();
    private PrioritasTriase activeFilter = null;
    private int selectedConsciousnessIndex = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityTriaseMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        viewModel = new ViewModelProvider(this).get(TriaseViewModel.class);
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

        adapter = new TicketQueueAdapter(this::showEscalationSheet);
        binding.rvQueue.setLayoutManager(new LinearLayoutManager(this));
        binding.rvQueue.setAdapter(adapter);

        setupConsciousnessDropdown();
        setupNavigationAndFilters();
        setupActions();
        observeViewModel();

        viewModel.loadQueue();
    }

    private void setupConsciousnessDropdown() {
        String[] labels = new String[TingkatKesadaran.values().length];
        for (int i = 0; i < TingkatKesadaran.values().length; i++) {
            labels[i] = TingkatKesadaran.values()[i].getLabel();
        }
        ArrayAdapter<String> spAdapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, labels);
        binding.actConsciousness.setAdapter(spAdapter);
        binding.actConsciousness.setText(labels[0], false);
        binding.actConsciousness.setOnItemClickListener((parent, view, position, id) ->
                selectedConsciousnessIndex = position);

        String[] genders = {"Laki-laki", "Perempuan"};
        binding.actGender.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, genders));
        binding.actGender.setText(genders[0], false);
    }

    private void setupNavigationAndFilters() {
        binding.floatingNav.setTabs(Arrays.asList(
                new FloatingPillNavBar.TabItem(TAB_QUEUE, "Antrean", R.drawable.ic_triage),
                new FloatingPillNavBar.TabItem(TAB_REGISTER, "Registrasi", R.drawable.ic_add)
        ), (tabId, index) -> {
            if (tabId == TAB_QUEUE) {
                FloatingPillNavBar.animateTabSwitch(binding.sectionQueue, binding.sectionRegister);
                viewModel.loadQueue();
            } else {
                FloatingPillNavBar.animateTabSwitch(binding.sectionRegister, binding.sectionQueue);
            }
        });

        binding.chipGroupFilter.setOnCheckedStateChangeListener((group, checkedIds) -> {
            if (checkedIds.contains(R.id.chipMerah)) {
                activeFilter = PrioritasTriase.MERAH;
            } else if (checkedIds.contains(R.id.chipKuning)) {
                activeFilter = PrioritasTriase.KUNING;
            } else if (checkedIds.contains(R.id.chipHijau)) {
                activeFilter = PrioritasTriase.HIJAU;
            } else {
                activeFilter = null;
            }
            applyFilter();
        });
    }

    private void setupActions() {
        binding.btnAllocateTop.setOnClickListener(v -> viewModel.alokasikanPasienTeratas());

        binding.btnEvaluateTriage.setOnClickListener(v -> {
            try {
                viewModel.evaluasiRekomendasi(buildVitalFromForm());
            } catch (Exception e) {
                Toast.makeText(this, e.getMessage(), Toast.LENGTH_LONG).show();
            }
        });

        binding.btnSaveTriage.setOnClickListener(v -> {
            try {
                String nama = textOf(binding.etPatientName);
                int usia = Integer.parseInt(textOf(binding.etAge).isEmpty() ? "0" : textOf(binding.etAge));
                String gender = binding.actGender.getText() == null ? "Laki-laki" : binding.actGender.getText().toString();
                String rm = textOf(binding.etMedicalRecord);
                String kontak = textOf(binding.etEmergencyContact);
                String keluhan = textOf(binding.etComplaint);
                TandaVital vital = buildVitalFromForm();
                PrioritasTriase dipilih = getSelectedPriority();

                viewModel.daftarkanPasien(nama, usia, gender, rm, kontak, keluhan, vital, dipilih);
                clearForm();
                binding.floatingNav.selectTabById(TAB_QUEUE, true);
            } catch (Exception e) {
                Toast.makeText(this, e.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }

    private void observeViewModel() {
        viewModel.getQueueState().observe(this, state -> {
            if (state.getStatus() == UiState.Status.SUCCESS && state.getData() != null) {
                allQueueItems = state.getData();
                applyFilter();
            } else if (state.getStatus() == UiState.Status.EMPTY) {
                allQueueItems = new ArrayList<>();
                applyFilter();
            }
        });

        viewModel.getRecommendedPriority().observe(this, rekomendasi -> {
            if (rekomendasi == null) return;
            binding.tvRecommendation.setText("Rekomendasi sistem: " + rekomendasi.name() + " (" + rekomendasi.getLabelMedis() + ")");
            if (rekomendasi == PrioritasTriase.MERAH) {
                binding.togglePriority.check(R.id.btnPrioMerah);
            } else if (rekomendasi == PrioritasTriase.KUNING) {
                binding.togglePriority.check(R.id.btnPrioKuning);
            } else {
                binding.togglePriority.check(R.id.btnPrioHijau);
            }
        });

        viewModel.getAllocationState().observe(this, state -> {
            if (state.getMessage() != null) {
                Toast.makeText(this, state.getMessage(), Toast.LENGTH_LONG).show();
            }
        });

        viewModel.getActionFeedback().observe(this, state -> {
            if (state.getMessage() != null) {
                Toast.makeText(this, state.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }

    private void applyFilter() {
        List<TiketAntrean> filtered = new ArrayList<>();
        for (TiketAntrean t : allQueueItems) {
            if (activeFilter == null || t.getPrioritas() == activeFilter) {
                filtered.add(t);
            }
        }
        adapter.submitList(filtered);
        binding.tvEmptyQueue.setVisibility(filtered.isEmpty() ? View.VISIBLE : View.GONE);
    }

    private void showEscalationSheet(TiketAntrean tiket) {
        PrioritasTriase target = tiket.getPrioritas() == PrioritasTriase.HIJAU
                ? PrioritasTriase.KUNING
                : PrioritasTriase.MERAH;

        BottomSheetDialog dialog = new BottomSheetDialog(this);
        SheetEscalateBinding sheet = SheetEscalateBinding.inflate(getLayoutInflater());
        dialog.setContentView(sheet.getRoot());

        sheet.tvSheetTitle.setText("Eskalasi " + tiket.getNomorTiket() + " ke " + target.getLabelMedis());
        sheet.btnConfirmEscalate.setOnClickListener(v -> {
            String alasan = sheet.etEscalationReason.getText() == null ? "" : sheet.etEscalationReason.getText().toString();
            viewModel.eskalasiPasien(tiket.getNomorTiket(), target, alasan);
            dialog.dismiss();
        });
        dialog.show();
    }

    private TandaVital buildVitalFromForm() throws Exception {
        int hr = Integer.parseInt(textOf(binding.etHr));
        int spo2 = Integer.parseInt(textOf(binding.etSpo2));
        int sys = Integer.parseInt(textOf(binding.etSystolic));
        int dia = Integer.parseInt(textOf(binding.etDiastolic));
        double temp = Double.parseDouble(textOf(binding.etTemp));
        TingkatKesadaran avpu = TingkatKesadaran.values()[selectedConsciousnessIndex];
        return new TandaVital(hr, spo2, sys, dia, temp, avpu);
    }

    private PrioritasTriase getSelectedPriority() {
        int checked = binding.togglePriority.getCheckedButtonId();
        if (checked == R.id.btnPrioMerah) return PrioritasTriase.MERAH;
        if (checked == R.id.btnPrioKuning) return PrioritasTriase.KUNING;
        return PrioritasTriase.HIJAU;
    }

    private void clearForm() {
        binding.etPatientName.setText("");
        binding.etAge.setText("");
        binding.etMedicalRecord.setText("");
        binding.etComplaint.setText("");
    }

    private static String textOf(EditText editText) {
        return editText.getText() == null ? "" : editText.getText().toString().trim();
    }
}
