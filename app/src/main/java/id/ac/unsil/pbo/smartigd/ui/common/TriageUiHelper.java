package id.ac.unsil.pbo.smartigd.ui.common;

import android.content.Context;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.drawable.GradientDrawable;
import android.view.View;
import android.widget.TextView;

import androidx.core.content.ContextCompat;

import id.ac.unsil.pbo.smartigd.R;
import id.ac.unsil.pbo.smartigd.model.enums.PrioritasTriase;
import id.ac.unsil.pbo.smartigd.model.enums.StatusRuang;
import id.ac.unsil.pbo.smartigd.model.user.User;
import id.ac.unsil.pbo.smartigd.ui.admin.AdminMainActivity;
import id.ac.unsil.pbo.smartigd.ui.dokter.DokterMainActivity;
import id.ac.unsil.pbo.smartigd.ui.triase.TriaseMainActivity;

/**
 * Helper UI bersama untuk menerapkan token Cal.com Monochrome + Signal Triage Badges (pill)
 * dan routing polimorfik berdasarkan User.getRole().
 */
public final class TriageUiHelper {
    private TriageUiHelper() {
    }

    public static void applyTriageDotAndBadge(
            Context context,
            PrioritasTriase prioritas,
            View dotView,
            TextView badgeView
    ) {
        int solidRes;
        int textRes;
        int containerRes;
        if (prioritas == PrioritasTriase.MERAH) {
            solidRes = R.color.triage_merah_solid;
            textRes = R.color.triage_merah_text;
            containerRes = R.color.triage_merah_container;
        } else if (prioritas == PrioritasTriase.KUNING) {
            solidRes = R.color.triage_kuning_solid;
            textRes = R.color.triage_kuning_text;
            containerRes = R.color.triage_kuning_container;
        } else {
            solidRes = R.color.triage_hijau_solid;
            textRes = R.color.triage_hijau_text;
            containerRes = R.color.triage_hijau_container;
        }

        if (dotView != null) {
            dotView.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(context, solidRes)));
        }
        if (badgeView != null) {
            badgeView.setText(prioritas.getLabelMedis());
            badgeView.setTextColor(ContextCompat.getColor(context, textRes));
            GradientDrawable bg = new GradientDrawable();
            bg.setCornerRadius(999 * context.getResources().getDisplayMetrics().density);
            bg.setColor(ContextCompat.getColor(context, containerRes));
            badgeView.setBackground(bg);
        }
    }

    public static void applyRoomStatusBadge(Context context, StatusRuang status, TextView badgeView) {
        int textRes;
        int containerRes;
        if (status == StatusRuang.KOSONG) {
            textRes = R.color.triage_hijau_text;
            containerRes = R.color.triage_hijau_container;
        } else if (status == StatusRuang.STERILISASI) {
            textRes = R.color.status_sterilisasi_text;
            containerRes = R.color.status_sterilisasi_container;
        } else {
            textRes = R.color.triage_kuning_text;
            containerRes = R.color.triage_kuning_container;
        }
        badgeView.setText(status.getLabel());
        badgeView.setTextColor(ContextCompat.getColor(context, textRes));
        GradientDrawable bg = new GradientDrawable();
        bg.setCornerRadius(999 * context.getResources().getDisplayMetrics().density);
        bg.setColor(ContextCompat.getColor(context, containerRes));
        badgeView.setBackground(bg);
    }

    public static String getInitials(String fullName) {
        if (fullName == null || fullName.trim().isEmpty()) {
            return "ST";
        }
        String cleaned = fullName.replace("dr.", "").replace("Ns.", "").trim();
        String[] parts = cleaned.split("\\s+");
        if (parts.length == 1) {
            return parts[0].substring(0, Math.min(2, parts[0].length())).toUpperCase();
        }
        return ("" + parts[0].charAt(0) + parts[1].charAt(0)).toUpperCase();
    }

    public static Intent buildRoleDashboardIntent(Context context, User user) {
        Class<?> target;
        switch (user.getRole()) {
            case ADMIN:
                target = AdminMainActivity.class;
                break;
            case DOKTER:
                target = DokterMainActivity.class;
                break;
            case TRIASE:
            default:
                target = TriaseMainActivity.class;
                break;
        }
        Intent intent = new Intent(context, target);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        return intent;
    }
}
