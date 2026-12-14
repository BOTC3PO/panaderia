package com.net.quaso;

import android.nfc.NfcAdapter;
import android.nfc.Tag;
import android.nfc.tech.MifareClassic;
import android.os.Bundle;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

public class NfcActivity extends AppCompatActivity implements NfcAdapter.ReaderCallback {

    private NfcAdapter nfc;
    private EditText etNumero;
    private TextView tvEstado;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_nfc);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        etNumero = findViewById(R.id.etNumero);
        tvEstado = findViewById(R.id.tvEstadoNfc);
        findViewById(R.id.btnVolver).setOnClickListener(v -> finish());

        nfc = NfcAdapter.getDefaultAdapter(this);
        if (nfc == null) {
            tvEstado.setText(R.string.nfc_no_disponible);
        } else if (!nfc.isEnabled()) {
            tvEstado.setText(R.string.nfc_apagado);
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (nfc != null && nfc.isEnabled()) {
            nfc.enableReaderMode(this, this,
                    NfcAdapter.FLAG_READER_NFC_A | NfcAdapter.FLAG_READER_SKIP_NDEF_CHECK, null);
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (nfc != null) nfc.disableReaderMode(this);
    }

    // Se llama cuando se acerca una tarjeta
    @Override
    public void onTagDiscovered(Tag tag) {
        runOnUiThread(() -> grabar(tag));
    }

    private void grabar(Tag tag) {
        int numero;
        try {
            numero = Integer.parseInt(etNumero.getText().toString().trim());
            if (numero < 1 || numero > 9999) throw new NumberFormatException();
        } catch (NumberFormatException e) {
            tvEstado.setText(R.string.nfc_falta_numero);
            return;
        }

        MifareClassic mc = MifareClassic.get(tag);
        if (mc == null) {
            tvEstado.setText(R.string.nfc_no_compatible);
            return;
        }

        try {
            mc.connect();
            if (!mc.authenticateSectorWithKeyA(1, MifareClassic.KEY_DEFAULT)) {
                tvEstado.setText(R.string.nfc_sin_acceso);
                return;
            }
            // Bloque 4: "PAN" + número de pedido (4 bytes) + ceros
            byte[] datos = new byte[16];
            datos[0] = 'P';
            datos[1] = 'A';
            datos[2] = 'N';
            datos[3] = (byte) (numero >> 24);
            datos[4] = (byte) (numero >> 16);
            datos[5] = (byte) (numero >> 8);
            datos[6] = (byte) numero;
            mc.writeBlock(4, datos);

            tvEstado.setText(getString(R.string.nfc_grabado, numero));
            Toast.makeText(this, getString(R.string.nfc_grabado, numero), Toast.LENGTH_SHORT).show();
        } catch (Exception e) {
            tvEstado.setText(R.string.nfc_error);
        } finally {
            try {
                mc.close();
            } catch (Exception ignored) {
            }
        }
    }
}