package com.example.receiverdemo;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.widget.Toast;

/**
 * CustomEventReceiver — Receiver pour Broadcast personnalisé intra-application
 *
 * Action écoutée : "com.example.receiverdemo.CUSTOM_EVENT"
 * Cette action est définie par NOUS, pas par Android.
 *
 * Ce receiver est déclaré en statique dans le Manifest ET peut également
 * être enregistré dynamiquement (les deux approches sont illustrées dans le lab).
 *
 * Sécurité : exported="false" dans le Manifest → seule notre propre app peut
 * envoyer ce broadcast. Aucune autre application ne peut le déclencher.
 *
 * Alternative encore plus sécurisée : LocalBroadcastManager (limité à l'intérieur
 * du processus de l'app, pas d'IPC du tout).
 */
public class CustomEventReceiver extends BroadcastReceiver {

    // Action constante pour éviter les typos et centraliser la définition
    public static final String ACTION_CUSTOM_EVENT = "com.example.receiverdemo.CUSTOM_EVENT";
    public static final String EXTRA_MESSAGE = "message";

    @Override
    public void onReceive(Context context, Intent intent) {

        if (ACTION_CUSTOM_EVENT.equals(intent.getAction())) {

            // Récupération de l'extra "message" envoyé depuis MainActivity
            String message = intent.getStringExtra(EXTRA_MESSAGE);

            if (message == null) {
                message = "(aucun message dans l'intent)";
            }

            Toast.makeText(
                    context,
                    "📨 Custom reçu : " + message,
                    Toast.LENGTH_LONG
            ).show();
        }
    }
}
