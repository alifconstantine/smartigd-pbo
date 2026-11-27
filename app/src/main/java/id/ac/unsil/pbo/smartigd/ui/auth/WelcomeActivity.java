package id.ac.unsil.pbo.smartigd.ui.auth;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import id.ac.unsil.pbo.smartigd.databinding.ActivityWelcomeBinding;
import id.ac.unsil.pbo.smartigd.ui.common.TriageUiHelper;
import id.ac.unsil.pbo.smartigd.ui.guest.GuestTicketActivity;
import id.ac.unsil.pbo.smartigd.viewmodel.AuthViewModel;
import id.ac.unsil.pbo.smartigd.viewmodel.UiState;

/**
 * Layar pembuka SmartIGD: menyorot akses Pasien & Keluarga sebagai jalur utama,
 * serta menyediakan tombol sekunder khusus untuk masuk Staf Medis.
 */
public class WelcomeActivity extends AppCompatActivity {
    private ActivityWelcomeBinding binding;
    private AuthViewModel authViewModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityWelcomeBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        authViewModel = new ViewModelProvider(this).get(AuthViewModel.class);

        binding.tvConnectionStatus.setText(authViewModel.isFirebaseLiveMode()
                ? "Terhubung ke Cloud Firestore (pbo-project-5c905)"
                : "Mode Demo Lokal aktif");

        binding.btnPatientTrack.setOnClickListener(v ->
                startActivity(new Intent(this, GuestTicketActivity.class)));

        binding.btnStaffLogin.setOnClickListener(v ->
                startActivity(new Intent(this, StaffLoginActivity.class)));

        authViewModel.getAuthState().observe(this, state -> {
            if (state.getStatus() == UiState.Status.SUCCESS && state.getData() != null) {
                startActivity(TriageUiHelper.buildRoleDashboardIntent(this, state.getData()));
                finish();
            }
        });

        authViewModel.checkExistingSession();
    }
}
