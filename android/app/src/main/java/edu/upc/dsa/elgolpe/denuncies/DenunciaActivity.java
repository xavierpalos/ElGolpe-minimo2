package edu.upc.dsa.elgolpe.denuncies;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

import edu.upc.dsa.elgolpe.R;
import edu.upc.dsa.elgolpe.SessionManager;
import edu.upc.dsa.elgolpe.api.ApiClient;
import edu.upc.dsa.elgolpe.models.Issue;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * Formulari per notificar un abús (segon mínim, T1): títol i missatge.
 * La data (avui) i qui l'envia (l'usuari de la sessió) es posen sols.
 * Envia POST /issue amb Retrofit.
 */
public class DenunciaActivity extends AppCompatActivity {

    private TextInputLayout layoutTitol, layoutMissatge;
    private TextInputEditText etTitol, etMissatge;
    private Button btnEnviar;
    private ProgressBar progress;
    private SessionManager sessio;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_denuncia);
        setTitle(R.string.denuncia_titol);
        if (getSupportActionBar() != null) getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        sessio = new SessionManager(this);
        layoutTitol = findViewById(R.id.layoutTitol);
        layoutMissatge = findViewById(R.id.layoutMissatge);
        etTitol = findViewById(R.id.etTitol);
        etMissatge = findViewById(R.id.etMissatge);
        btnEnviar = findViewById(R.id.btnEnviar);
        progress = findViewById(R.id.progress);

        TextView tvRemitent = findViewById(R.id.tvRemitent);
        tvRemitent.setText(getString(R.string.denuncia_remitent, sessio.getNombre(), avui()));

        btnEnviar.setOnClickListener(v -> enviar());
    }

    private void enviar() {
        String titol = text(etTitol);
        String missatge = text(etMissatge);

        // es comprova abans d'enviar: així no cal esperar el 400 del servidor
        layoutTitol.setError(titol.isEmpty() ? getString(R.string.error_camp_buit) : null);
        layoutMissatge.setError(missatge.isEmpty() ? getString(R.string.error_camp_buit) : null);
        if (titol.isEmpty() || missatge.isEmpty()) return;

        Issue denuncia = new Issue(avui(), titol, missatge, sessio.getNombre());
        progress.setVisibility(View.VISIBLE);
        btnEnviar.setEnabled(false);
        ApiClient.getApi().enviarDenuncia(denuncia).enqueue(new Callback<Issue>() {
            @Override
            public void onResponse(@NonNull Call<Issue> call, @NonNull Response<Issue> response) {
                progress.setVisibility(View.GONE);
                btnEnviar.setEnabled(true);
                if (response.code() == 201) {
                    Toast.makeText(DenunciaActivity.this, R.string.denuncia_enviada, Toast.LENGTH_LONG).show();
                    finish(); // torna a la pantalla d'abans
                } else if (response.code() == 400) {
                    avisar(getString(R.string.error_400));
                } else {
                    avisar(getString(R.string.error_servidor, response.code()));
                }
            }

            @Override
            public void onFailure(@NonNull Call<Issue> call, @NonNull Throwable t) {
                progress.setVisibility(View.GONE);
                btnEnviar.setEnabled(true);
                avisar(getString(R.string.error_connexio));
            }
        });
    }

    /** Data d'avui en el format que fa servir el servidor (2026-12-17). */
    private String avui() {
        return new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(new Date());
    }

    private String text(TextInputEditText et) {
        return et.getText() == null ? "" : et.getText().toString().trim();
    }

    private void avisar(String missatge) {
        Toast.makeText(this, missatge, Toast.LENGTH_LONG).show();
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
