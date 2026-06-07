package com.example.receiverdemo;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.widget.Toast;

/**
 * AirplaneModeReceiver — Receiver DYNAMIQUE
 *
 * Ce receiver est enregistré/désenregistré manuellement depuis MainActivity.
 * Il n'est PAS déclaré dans le Manifest.
 *
 * Écoute : Intent.ACTION_AIRPLANE_MODE_CHANGED
 * Depuis Android 8 (API 26), ce broadcast ne peut plus être reçu en statique.
 * → L'enregistrement dynamique est OBLIGATOIRE pour cette action.
 */
public class AirplaneModeReceiver extends BroadcastReceiver {

    /**
     * onReceive() — Point d'entrée unique du receiver.
     *
     * IMPORTANT : cette méthode s'exécute sur le MAIN THREAD.
     * → Pas d'opérations réseau, pas de DB lourde ici.
     * → Durée max recommandée : < 10 secondes (sinon ANR).
     * → Pour du travail long : démarrer un Service ou WorkManager.
     *
     * @param context Le contexte d'application (ne jamais l'utiliser pour accéder à l'UI directement).
     * @param intent  L'intent du broadcast, contient l'action et les extras.
     */
    @Override
    public void onReceive(Context context, Intent intent) {

        // Vérification défensive : on s'assure que c'est bien le bon broadcast
        if (Intent.ACTION_AIRPLANE_MODE_CHANGED.equals(intent.getAction())) {

            // L'extra "state" est défini par Android lui-même :
            // true  = mode avion vient d'être ACTIVÉ
            // false = mode avion vient d'être DÉSACTIVÉ
            boolean isAirplaneOn = intent.getBooleanExtra("state", false);

            String message = isAirplaneOn
                    ? "✈️ Mode Avion ACTIVÉ — Plus de connexion !"
                    : "📶 Mode Avion DÉSACTIVÉ — Connexions rétablies";

            // Toast : affiché même si l'app est en arrière-plan
            // (tant que le receiver est encore enregistré)
            Toast.makeText(context, message, Toast.LENGTH_LONG).show();
        }
    }
}
