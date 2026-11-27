package id.ac.unsil.pbo.smartigd.ui.auth;

import android.os.Bundle;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import id.ac.unsil.pbo.smartigd.databinding.ActivityStaffLoginBinding;
import id.ac.unsil.pbo.smartigd.ui.common.TriageUiHelper;
import id.ac.unsil.pbo.smartigd.viewmodel.AuthViewModel;
import id.ac.unsil.pbo.smartigd.viewmodel.UiState;

/**
 * Halaman login khusus Staf Medis (ADMIN, TRIASE, DOKTER) menggunakan Firebase Auth Live.
 * Tidak menyediakan form pendaftaran mandiri karena akun staf dikelola langsung oleh Admin IGD.
 */
public class StaffLoginActivity extends AppCompatActivity {
    private ActivityStaffLoginBinding binding;
    private AuthViewModel authViewModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityStaffLoginBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        binding.toolbar.setNavigationOnClickListener(v -> finish());

        authViewModel = new ViewModelProvider(this).get(AuthViewModel.class);

        binding.btnLogin.setOnClickListener(v -> {
            String email = binding.etEmail.getText() == null ? "" : binding.etEmail.getText().toString().trim();
            String password = binding.etPassword.getText() == null ? "" : binding.etPassword.getText().toString();
            authViewModel.login(email, password);
        });

        authViewModel.getAuthState().observe(this, state -> {
            boolean loading = state.getStatus() == UiState.Status.LOADING;
            binding.progressBar.setVisibility(loading ? View.VISIBLE : View.GONE);
            binding.btnLogin.setEnabled(!loading);

            if (state.getStatus() == UiState.Status.ERROR) {
                binding.tvError.setVisibility(View.VISIBLE);
                binding.tvError.setText(state.getMessage());
            } else {
                binding.tvError.setVisibility(View.GONE);
            }

            if (state.getStatus() == UiState.Status.SUCCESS && state.getData() != null) {
                startActivity(TriageUiHelper.buildRoleDashboardIntent(this, state.getData()));
                finish();
            }
        });
    }
}
