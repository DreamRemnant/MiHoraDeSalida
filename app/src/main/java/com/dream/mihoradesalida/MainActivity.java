package com.dream.mihoradesalida;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Build;
import android.os.Bundle;
import android.provider.AlarmClock;
import android.view.View;
import android.widget.Button;
import android.widget.TimePicker;

import java.util.Locale;

public class MainActivity extends Activity {

    // Offset que se suma a la hora elegida
    private static final int OFFSET_HORAS = 8;
    private static final int OFFSET_MINUTOS = 48;

    private static final String PREFS = "alarma_prefs";
    private static final String KEY_HORA = "hora_alarma";
    private static final String KEY_MINUTO = "minuto_alarma";

    private View panel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        panel = findViewById(R.id.panel);
        final TimePicker picker = findViewById(R.id.timePicker);
        picker.setIs24HourView(false); // muestra AM/PM

        Button btnOk = findViewById(R.id.btnOk);
        Button btnCancel = findViewById(R.id.btnCancel);

        btnOk.setOnClickListener(v -> {
            int hora;
            int minuto;
            if (Build.VERSION.SDK_INT >= 23) {
                hora = picker.getHour();
                minuto = picker.getMinute();
            } else {
                hora = picker.getCurrentHour();
                minuto = picker.getCurrentMinute();
            }

            // Sumamos todo en minutos para que el cruce de medianoche se resuelva solo
            int total = (hora * 60) + minuto + (OFFSET_HORAS * 60) + OFFSET_MINUTOS;
            int horaAlarma = (total / 60) % 24;
            int minutoAlarma = total % 60;

            SharedPreferences prefs = getSharedPreferences(PREFS, MODE_PRIVATE);
            boolean existeAlarma = prefs.contains(KEY_HORA);
            int horaAnterior = prefs.getInt(KEY_HORA, 0);
            int minutoAnterior = prefs.getInt(KEY_MINUTO, 0);

            Intent intent = new Intent(AlarmClock.ACTION_SET_ALARM);
            intent.putExtra(AlarmClock.EXTRA_HOUR, horaAlarma);
            intent.putExtra(AlarmClock.EXTRA_MINUTES, minutoAlarma);
            intent.putExtra(AlarmClock.EXTRA_MESSAGE, "Salida del Trabajo");
            intent.putExtra(AlarmClock.EXTRA_SKIP_UI, true);
            startActivity(intent);

            prefs.edit()
                .putInt(KEY_HORA, horaAlarma)
                .putInt(KEY_MINUTO, minutoAlarma)
                .apply();

            mostrarAviso(horaAlarma, minutoAlarma, existeAlarma ? horaAnterior : -1, existeAlarma ? minutoAnterior : -1);
        });

        btnCancel.setOnClickListener(v -> finishAndRemoveTask());
    }

    private void mostrarAviso(int hora, int minuto, int horaAnterior, int minutoAnterior) {
        panel.setVisibility(View.GONE);

        int hora12 = hora % 12 == 0 ? 12 : hora % 12;
        String franja = hora < 12 ? "a.m." : "p.m.";
        String mensaje = "Hora de salida: " + formatearHora(hora, minuto) + "\nSe configuró una alarma automática con la hora de salida.";

        if (horaAnterior >= 0) {
            mensaje += "\n\nYa existía una alarma creada con hora "+formatearHora(horaAnterior, minutoAnterior) + " Bórrala en tu app de reloj si ya no la necesitas.";
        }

        new AlertDialog.Builder(this, android.R.style.Theme_DeviceDefault_Dialog_Alert)
            .setMessage(mensaje)
            .setCancelable(false)
            .setPositiveButton("ENTENDIDO", (dialog, which) -> finishAndRemoveTask())
            .show();
    }

    private String formatearHora(int hora, int minuto) {
        int hora12 = hora % 12 == 0 ? 12 : hora % 12;
        String franja = hora < 12 ? "a.m." : "p.m.";
        return String.format(Locale.US, "%02d:%02d %s", hora12, minuto, franja);
    }
}
