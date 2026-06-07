package com.example.receiverdemo;

import android.content.Intent;
import android.content.IntentFilter;
import android.os.Build;
import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.receiverdemo.databinding.ActivityMainBinding;

/**
 * MainActivity — Activité principale de ReceiverDemo
 *
 * Gère :
 * 1. L'enregistrement/désenregistrement DYNAMIQUE de AirplaneModeReceiver
 * 2. L'envoi d'un Custom Broadcast vers CustomEventReceiver
 * 3. L'affichage du statut en temps réel dans l'UI
 *
 * Points clés Android 12+ / 14+ :
 * - registerReceiver() avec flag RECEIVER_NOT_EXPORTED pour les receivers dynamiques
 *   qui ne doivent PAS recevoir de broadcasts d'autres apps.
 * - Toujours unregisterReceiver() dans onDestroy() pour éviter les memory leaks.
 */
public class MainActivity extends AppCompatActivity {

    // ViewBinding généré automatiquement depuis activity_main.xml
    private ActivityMainBinding binding;

    // Instance du receiver dynamique
    private AirplaneModeReceiver airplaneReceiver;

    // Booléen pour tracker l'état d'enregistrement (évite double unregister → crash)
    private boolean isAirplaneReceiverRegistered = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Inflation du layout via ViewBinding
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        // Initialisation du receiver (pas encore enregistré ici)
        airplaneReceiver = new AirplaneModeReceiver();

        // État initial de l'UI
        updateStatus("Receiver Mode Avion : INACTIF", false);

        // Bouton 1 : activer/désactiver le receiver dynamique
        binding.btnToggleAirplane.setOnClickListener(v -> toggleAirplaneReceiver());

        // Bouton 2 : envoyer un custom broadcast
        binding.btnSendCustom.setOnClickListener(v -> sendCustomBroadcast());

        // Bouton 3 : envoyer un custom broadcast via LocalBroadcastManager (bonus)
        binding.btnSendLocal.setOnClickListener(v -> sendLocalBroadcast());
    }

    /**
     * Enregistre ou désenregistre AirplaneModeReceiver dynamiquement.
     *
     * registerReceiver() : appelé ici → le receiver est actif tant que l'Activity vit.
     * Pour un receiver actif en background : enregistrer dans un Service.
     *
     * RECEIVER_NOT_EXPORTED (API 33+) : indique qu'aucune app externe ne peut
     * envoyer de broadcasts à ce receiver → sécurité renforcée.
     */
    private void toggleAirplaneReceiver() {
        if (!isAirplaneReceiverRegistered) {

            // Définition du filtre : quels broadcasts doit-on écouter ?
            IntentFilter filter = new IntentFilter();
            filter.addAction(Intent.ACTION_AIRPLANE_MODE_CHANGED);

            // Enregistrement avec flag de sécurité (Android 13+ / API 33+)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                registerReceiver(airplaneReceiver, filter, RECEIVER_NOT_EXPORTED);
            } else {
                // Fallback pour Android < 13
                registerReceiver(airplaneReceiver, filter);
            }

            isAirplaneReceiverRegistered = true;
            updateStatus("Receiver Mode Avion : ACTIF ✅\n(Dynamique — changez le mode avion dans les paramètres)", true);

        } else {
            // Désenregistrement propre
            unregisterReceiver(airplaneReceiver);
            isAirplaneReceiverRegistered = false;
            updateStatus("Receiver Mode Avion : INACTIF ⛔\n(Dynamique — plus d'écoute)", false);
        }
    }

    /**
     * Envoie un broadcast IMPLICITE intra-application.
     *
     * sendBroadcast() avec action personnalisée → reçu par CustomEventReceiver
     * (déclaré dans le Manifest avec exported="false").
     *
     * Note : depuis Android 8+ les broadcasts implicites vers des apps externes
     * sont bloqués, mais dans notre propre app avec exported="false" c'est OK.
     */
    private void sendCustomBroadcast() {
        Intent intent = new Intent(CustomEventReceiver.ACTION_CUSTOM_EVENT);
        intent.setPackage(getPackageName()); // Bonne pratique : cibler notre propre package
        intent.putExtra(CustomEventReceiver.EXTRA_MESSAGE, "Bonjour depuis MainActivity ! (broadcast standard)");

        sendBroadcast(intent);

        binding.tvLog.append("\n→ Custom Broadcast envoyé [" + timestamp() + "]");
        scrollLogToBottom();
    }

    /**
     * BONUS : Envoie un broadcast via LocalBroadcastManager.
     *
     * LocalBroadcastManager : reste strictement DANS le processus de l'app.
     * Avantages :
     * - Plus sécurisé (pas de risque d'interception externe)
     * - Plus performant (pas de passage par le système)
     * Inconvénient : ne fonctionne pas avec les receivers statiques du Manifest.
     *
     * Déprécié par Google en 2022 au profit de LiveData/Flow, mais encore présent
     * dans de nombreuses codebases legacy.
     */
    private void sendLocalBroadcast() {
        Intent intent = new Intent(CustomEventReceiver.ACTION_CUSTOM_EVENT);
        intent.putExtra(CustomEventReceiver.EXTRA_MESSAGE, "Message LOCAL (intra-processus uniquement)");

        // androidx.localbroadcastmanager.content.LocalBroadcastManager
        androidx.localbroadcastmanager.content.LocalBroadcastManager
                .getInstance(this)
                .sendBroadcast(intent);

        binding.tvLog.append("\n→ Local Broadcast envoyé [" + timestamp() + "]");
        scrollLogToBottom();

        Toast.makeText(this, "LocalBroadcast envoyé !", Toast.LENGTH_SHORT).show();
    }

    /**
     * Met à jour l'UI de statut et adapte le texte du bouton toggle.
     */
    private void updateStatus(String status, boolean isActive) {
        binding.tvStatus.setText(status);
        binding.btnToggleAirplane.setText(
                isActive ? "🔴 Désactiver Receiver Avion" : "🟢 Activer Receiver Avion"
        );

        // Log dans la zone de texte scrollable
        binding.tvLog.append("\n[" + timestamp() + "] " + (isActive ? "REGISTER" : "UNREGISTER") + " AirplaneModeReceiver");
        scrollLogToBottom();
    }

    private void scrollLogToBottom() {
        binding.scrollLog.post(() -> binding.scrollLog.fullScroll(android.view.View.FOCUS_DOWN));
    }

    private String timestamp() {
        return new java.text.SimpleDateFormat("HH:mm:ss", java.util.Locale.getDefault())
                .format(new java.util.Date());
    }

    /**
     * CRITIQUE : toujours désenregistrer les receivers dynamiques pour éviter
     * les memory leaks. Si l'Activity est détruite sans unregister → fuite mémoire
     * + risque de crash sur un Context détruit.
     */
    @Override
    protected void onDestroy() {
        if (isAirplaneReceiverRegistered) {
            unregisterReceiver(airplaneReceiver);
            isAirplaneReceiverRegistered = false;
        }
        super.onDestroy();
    }
}
