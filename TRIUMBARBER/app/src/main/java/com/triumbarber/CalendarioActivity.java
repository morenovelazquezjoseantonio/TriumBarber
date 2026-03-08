package com.triumbarber;

import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.CalendarView;
import android.widget.GridView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Actividad que gestiona la selección de fecha, hora y barbero para una cita.
 */
public class CalendarioActivity extends AppCompatActivity {

    private CalendarView calendarView;
    private GridView gridHoras;
    private Spinner spinnerBarberos;
    private TextView tvTituloBarbero;
    private String barberoSeleccionado, citaIdExistente;
    private String fechaSeleccionada = "", horaSeleccionada = "";
    private int diaSemanaSeleccionado;
    private FirebaseFirestore db;
    private FirebaseAuth mAuth;
    private final List<String> horasOcupadas = new ArrayList<>();
    private final Set<String> festivos2026 = new HashSet<>();

    /**
     * Inicializa la actividad, configura el calendario, el selector de barberos y recupera datos del intent.
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_calendario);

        db = FirebaseFirestore.getInstance();
        mAuth = FirebaseAuth.getInstance();
        calendarView = findViewById(R.id.calendarView);
        gridHoras = findViewById(R.id.gridHoras);
        spinnerBarberos = findViewById(R.id.spinnerBarberos);
        tvTituloBarbero = findViewById(R.id.tvTituloBarbero);

        barberoSeleccionado = getIntent().getStringExtra("BARBERO_SELECCIONADO");
        citaIdExistente = getIntent().getStringExtra("CITA_ID");

        configurarSelectorBarberos();

        calendarView.setMinDate(System.currentTimeMillis() - 1000);
        cargarFestivos2026();

        calendarView.setOnDateChangeListener((v, year, month, dayOfMonth) -> {
            fechaSeleccionada = String.format("%04d/%02d/%02d", year, (month + 1), dayOfMonth);
            validarDiaSeleccionado(year, month, dayOfMonth);
        });

        findViewById(R.id.btnConfirmarCita).setOnClickListener(v -> validarYGuardarCita());
    }

    /**
     * Configura el Spinner con los barberos disponibles y maneja el cambio de selección.
     */
    private void configurarSelectorBarberos() {
        List<String> barberos = new ArrayList<>();
        barberos.add("Fermín");
        barberos.add("Josemaría");

        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, barberos);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerBarberos.setAdapter(adapter);

        // Si venimos de una cita existente, seleccionamos el barbero actual
        if (barberoSeleccionado != null) {
            int pos = barberos.indexOf(barberoSeleccionado);
            if (pos != -1) spinnerBarberos.setSelection(pos);
            tvTituloBarbero.setText("Cita con: " + barberoSeleccionado);
        }

        spinnerBarberos.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                barberoSeleccionado = barberos.get(position);
                tvTituloBarbero.setText("Cita con: " + barberoSeleccionado);
                // Si ya hay una fecha seleccionada, recargar disponibilidad al cambiar de barbero
                if (!fechaSeleccionada.isEmpty()) {
                    consultarDisponibilidadBarbero(fechaSeleccionada);
                }
            }
            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });
    }

    /**
     * Carga una lista de días festivos para el año 2026.
     */
    private void cargarFestivos2026() {
        festivos2026.add("2026/01/01");
        festivos2026.add("2026/01/06");
        festivos2026.add("2026/05/01");
        festivos2026.add("2026/10/12");
        festivos2026.add("2026/12/25");
    }

    /**
     * Verifica si el día seleccionado es apto para reservas (no es domingo ni festivo).
     */
    private void validarDiaSeleccionado(int y, int m, int d) {
        Calendar cal = Calendar.getInstance();
        cal.set(y, m, d);
        diaSemanaSeleccionado = cal.get(Calendar.DAY_OF_WEEK);

        if (diaSemanaSeleccionado == Calendar.SUNDAY) {
            bloquearDia("Cerrado los domingos.");
        } else if (festivos2026.contains(fechaSeleccionada)) {
            bloquearDia("Día festivo nacional.");
        } else {
            consultarDisponibilidadBarbero(fechaSeleccionada);
        }
    }

    /**
     * Consulta en Firestore las horas ya ocupadas para el barbero y fecha seleccionados.
     */
    private void consultarDisponibilidadBarbero(String fecha) {
        db.collection("citas")
                .whereEqualTo("barbero", barberoSeleccionado)
                .whereEqualTo("fecha", fecha)
                .get().addOnCompleteListener(task -> {
                    horasOcupadas.clear();
                    if (task.isSuccessful() && task.getResult() != null) {
                        for (QueryDocumentSnapshot doc : task.getResult()) {
                            if (citaIdExistente != null && doc.getId().equals(citaIdExistente)) continue;
                            horasOcupadas.add(doc.getString("hora"));
                        }
                    }
                    generarHorarioComercial();
                });
    }

    /**
     * Genera la lista de horas disponibles según el horario comercial y la disponibilidad real.
     */
    private void generarHorarioComercial() {
        List<String> horasBase = new ArrayList<>();
        for (int h = 10; h <= 13; h++) {
            horasBase.add(h + ":00");
            horasBase.add(h + ":30");
        }
        if (diaSemanaSeleccionado != Calendar.SATURDAY) {
            for (int h = 16; h <= 19; h++) {
                horasBase.add(h + ":00");
                horasBase.add(h + ":30");
            }
        }

        List<String> horasMostrables = new ArrayList<>();
        for (String h : horasBase) {
            if (!horasOcupadas.contains(h)) horasMostrables.add(h);
        }

        if (horasMostrables.isEmpty()) {
            bloquearDia("No hay horas disponibles.");
        } else {
            ArrayAdapter<String> adapter = new ArrayAdapter<>(this, R.layout.item_hora, R.id.tvHoraItem, horasMostrables);
            gridHoras.setAdapter(adapter);
            gridHoras.setOnItemClickListener((p, v, pos, id) -> {
                horaSeleccionada = horasMostrables.get(pos);
                Toast.makeText(this, "Seleccionado: " + horaSeleccionada, Toast.LENGTH_SHORT).show();
            });
        }
    }

    /**
     * Valida que la hora seleccionada siga libre antes de proceder al guardado.
     */
    private void validarYGuardarCita() {
        if (fechaSeleccionada.isEmpty()) {
            Toast.makeText(this, "Selecciona una fecha en el calendario", Toast.LENGTH_SHORT).show();
            return;
        }
        if (horaSeleccionada.isEmpty()) {
            Toast.makeText(this, "Selecciona una hora", Toast.LENGTH_SHORT).show();
            return;
        }

        db.collection("citas")
                .whereEqualTo("barbero", barberoSeleccionado)
                .whereEqualTo("fecha", fechaSeleccionada)
                .whereEqualTo("hora", horaSeleccionada)
                .get().addOnCompleteListener(task -> {
                    if (task.isSuccessful() && task.getResult() != null) {
                        boolean ocupada = false;
                        for (QueryDocumentSnapshot doc : task.getResult()) {
                            if (citaIdExistente == null || !doc.getId().equals(citaIdExistente)) {
                                ocupada = true;
                                break;
                            }
                        }
                        if (ocupada) {
                            Toast.makeText(this, "¡Error! Esta hora se acaba de ocupar con este barbero.", Toast.LENGTH_LONG).show();
                            consultarDisponibilidadBarbero(fechaSeleccionada);
                        } else {
                            ejecutarGuardado();
                        }
                    }
                });
    }

    /**
     * Guarda o actualiza la cita en la colección de Firestore.
     */
    private void ejecutarGuardado() {
        db.collection("usuarios").document(mAuth.getUid()).get().addOnSuccessListener(doc -> {
            Map<String, Object> c = new HashMap<>();
            c.put("barbero", barberoSeleccionado);
            c.put("fecha", fechaSeleccionada);
            c.put("hora", horaSeleccionada);
            c.put("clienteId", mAuth.getUid());
            c.put("clienteNombre", doc.getString("nombre"));
            c.put("clienteEmail", mAuth.getCurrentUser().getEmail());
            c.put("estado", "Pendiente");

            if (citaIdExistente != null) {
                db.collection("citas").document(citaIdExistente).update(c).addOnSuccessListener(a -> {
                    Toast.makeText(this, "Cita modificada con éxito", Toast.LENGTH_SHORT).show();
                    finish();
                });
            } else {
                db.collection("citas").add(c).addOnSuccessListener(a -> {
                    Toast.makeText(this, "Cita reservada con éxito", Toast.LENGTH_SHORT).show();
                    finish();
                });
            }
        });
    }

    /**
     * Deshabilita la selección de horas y muestra un mensaje informativo.
     */
    private void bloquearDia(String mensaje) {
        gridHoras.setAdapter(null);
        horaSeleccionada = "";
        Toast.makeText(this, mensaje, Toast.LENGTH_SHORT).show();
    }
}