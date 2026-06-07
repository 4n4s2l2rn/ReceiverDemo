package com.example.receiverdemo;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.widget.Toast;

/**
 * BootReceiver — Receiver STATIQUE
 *
 * Déclaré dans AndroidManifest.xml avec l'intent-filter BOOT_COMPLETED.
 * Activé automatiquement par Android au démarrage du téléphone,
 * même si l'application n'a jamais été lancée par l'utilisateur.
 *
 * Permission requise dans le Manifest : RECEIVE_BOOT_COMPLETED
 *
 * Restrictions Android modernes :
 * - Android 8+ : impossible de recevoir la plupart des broadcasts en statique,
 *   SAUF BOOT_COMPLETED qui reste autorisé (liste blanche système).
 * - Android 12+ : exported doit être explicitement spécifié.
 * - Android 14+ : l'app doit avoir été lancée AU MOINS UNE FOIS par l'utilisateur
 *   avant de pouvoir recevoir BOOT_COMPLETED.
 *
 * Cas d'usage réels : relancer un Service, replanifier des alarmes WorkManager,
 * réinitialiser un état persistant, etc.
 */
public class BootReceiver extends BroadcastReceiver {

    @Override
    public void onReceive(Context context, Intent intent) {

        if (Intent.ACTION_BOOT_COMPLETED.equals(intent.getAction())) {
            // En production : démarrer un Service ou WorkManager ici
            // Ex: WorkManager.getInstance(context).enqueue(new OneTimeWorkRequest...);

            Toast.makeText(
                    context,
                    "🚀 Téléphone démarré — Receiver statique activé !",
                    Toast.LENGTH_LONG
            ).show();
        }
    }
}
