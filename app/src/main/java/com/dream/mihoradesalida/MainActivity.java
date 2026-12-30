package com.dream.mihoradesalida;

import android.app.Activity;
import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.provider.AlarmClock;
import android.widget.Button;
import android.widget.TimePicker;

public class MainActivity extends Activity {

    // Offset que se suma a la hora elegida
    private static final int OFFSET_HORAS = 8;
    private static final int OFFSET_MINUTOS = 48;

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

            Intent intent = new Intent(AlarmClock.ACTION_SET_ALARM);
            intent.putExtra(AlarmClock.EXTRA_HOUR, horaAlarma);
            intent.putExtra(AlarmClock.EXTRA_MINUTES, minutoAlarma);
            intent.putExtra(AlarmClock.EXTRA_MESSAGE, "Salida del Trabajo");
            intent.putExtra(AlarmClock.EXTRA_SKIP_UI, true);
            startActivity(intent);
            finish();

            mostrarAviso(horaAlarma, minutoAlarma);
        });

        btnCancel.setOnClickListener(v -> finishAndRemoveTask());
    }

    private void mostrarAviso(int hora, int minuto) {
        panel.setVisibility(View.GONE);

        int hora12 = hora % 12 == 0 ? 12 : hora % 12;
        String franja = hora < 12 ? "a.m." : "p.m.";
        String mensaje = String.format(
            "Hora de salida: %02d:%02d %s\nSe configuró una alarma automática con la hora de salida.",
            hora12, minuto, franja);

        new AlertDialog.Builde(this, android.R.style.Theme_DeviceDefault_Dialog_Alert)
            .setMessage(mensaje)
            .setCancelable(false)
            .setPositiveButton("ENTENDIDO", (dialog, which) -> finishAndRemoveTask())
            .show();
    }
}
