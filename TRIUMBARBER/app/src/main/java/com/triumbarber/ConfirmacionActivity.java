package com.triumbarber;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

public class ConfirmacionActivity extends AppCompatActivity {

    private TextView tvResumen;
    private EditText etNotas;
    private Button btnConfirmar;

    private String barbero, fecha, hora;
    private FirebaseFirestore db;
    private FirebaseAuth mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_confirmacion);

        db = FirebaseFirestore.getInstance();
        mAuth = FirebaseAuth.getInstance();

        // 1. Recuperar datos del Intent anterior
        barbero = getIntent().getStringExtra("BARBERO");
        fecha = getIntent().getStringExtra("FECHA");
        hora = getIntent().getStringExtra("HORA");

        // 2. Vincular vistas
        tvResumen = findViewById(R.id.tvResumenCita);
        etNotas = findViewById(R.id.etNotas);
        btnConfirmar = findViewById(R.id.btnConfirmarFinal);

        // 3. Mostrar resumen
        String resumen = "Barbero: " + barbero + "\n" +
                "Fecha: " + fecha + "\n" +
                "Hora: " + hora;
        tvResumen.setText(resumen);

        // 4. Botón confirmar
        btnConfirmar.setOnClickListener(v -> guardarCitaEnFirebase());
    }

    private void guardarCitaEnFirebase() {
        String uidUsuario = mAuth.getCurrentUser().getUid();
        String notas = etNotas.getText().toString().trim();

        // Crear el objeto de la cita
        Map<String, Object> cita = new HashMap<>();
        cita.put("id_usuario", uidUsuario);
        cita.put("barbero", barbero);
        cita.put("fecha", fecha);
        cita.put("hora", hora);
        cita.put("notas", notas);
        cita.put("estado", "pendiente"); // Estado inicial

        // Guardar en Firestore
        db.collection("citas")
                .add(cita)
                .addOnSuccessListener(documentReference -> {
                    Toast.makeText(ConfirmacionActivity.this, "¡Cita reservada con éxito!", Toast.LENGTH_LONG).show();

                    // Volver a la pantalla principal o histórico
                    Intent intent = new Intent(ConfirmacionActivity.this, SeleccionBarberoActivity.class);
                    intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP); // Limpiar el historial de pantallas
                    startActivity(intent);
                    finish();
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(ConfirmacionActivity.this, "Error al reservar: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }
}