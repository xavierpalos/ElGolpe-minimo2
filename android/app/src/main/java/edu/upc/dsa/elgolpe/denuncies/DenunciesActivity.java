package edu.upc.dsa.elgolpe.denuncies;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.DividerItemDecoration;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

import edu.upc.dsa.elgolpe.R;
import edu.upc.dsa.elgolpe.api.ApiClient;
import edu.upc.dsa.elgolpe.models.Issue;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * Llista de totes les denúncies (segon mínim, T1): GET /issue amb Retrofit.
 * Des d'aquí també es pot obrir el formulari per enviar-ne una de nova.
 */
public class DenunciesActivity extends AppCompatActivity {

    private DenunciaAdapter adapter;
    private ProgressBar progress;
    private TextView tvMissatge;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_denuncies);
        setTitle(R.string.denuncies_titol);
        if (getSupportActionBar() != null) getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        progress = findViewById(R.id.progress);
        tvMissatge = findViewById(R.id.tvMissatge);
        RecyclerView recycler = findViewById(R.id.recycler);
        recycler.setLayoutManager(new LinearLayoutManager(this));
        recycler.addItemDecoration(new DividerItemDecoration(this, DividerItemDecoration.VERTICAL));
        adapter = new DenunciaAdapter();
        recycler.setAdapter(adapter);

        Button btnNova = findViewById(R.id.btnNova);
        btnNova.setOnClickListener(v -> startActivity(new Intent(this, DenunciaActivity.class)));
        tvMissatge.setOnClickListener(v -> carregar()); // tocar el missatge d'error torna a provar
    }

    @Override
    protected void onResume() {
        super.onResume();
        // es recarrega cada cop: així surt la denúncia que s'acaba d'enviar des del formulari
        carregar();
    }

    private void carregar() {
        progress.setVisibility(View.VISIBLE);
        tvMissatge.setVisibility(View.GONE);
        ApiClient.getApi().getDenuncies().enqueue(new Callback<List<Issue>>() {
            @Override
            public void onResponse(@NonNull Call<List<Issue>> call, @NonNull Response<List<Issue>> response) {
                progress.setVisibility(View.GONE);
                if (response.code() == 200 && response.body() != null) {
                    adapter.setDenuncies(response.body());
                    if (response.body().isEmpty()) mostrarMissatge(getString(R.string.denuncies_buit));
                } else {
                    mostrarMissatge(getString(R.string.error_servidor, response.code()));
                }
            }

            @Override
            public void onFailure(@NonNull Call<List<Issue>> call, @NonNull Throwable t) {
                progress.setVisibility(View.GONE);
                mostrarMissatge(getString(R.string.error_connexio));
            }
        });
    }

    private void mostrarMissatge(String missatge) {
        tvMissatge.setText(missatge);
        tvMissatge.setVisibility(View.VISIBLE);
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
