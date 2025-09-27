package com.example.appchistesdeldia;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.example.appchistesdeldia.adapter.JokeHistoryAdapter;
import com.example.appchistesdeldia.model.Joke;
import com.google.gson.Gson;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    // Constantes para la API
    private static final String BASE_URL = "https://v2.jokeapi.dev/joke/";

    // Componentes de la UI
    private TextView tvJoke;
    private Button btnGetJoke;
    private Button btnShare;
    private Spinner spinnerCategory;
    private Spinner spinnerType;
    private RecyclerView recyclerViewHistory;

    // Adaptador para el historial de chistes
    private JokeHistoryAdapter jokeHistoryAdapter;

    // Lista para almacenar el historial de chistes
    private final List<Joke> jokeHistoryList = new ArrayList<>();

    // Chiste actual
    private Joke currentJoke;

    // Cliente HTTP Volley
    private RequestQueue requestQueue;

    // Categorías de chistes disponibles en la API
    private final String[] apiCategories = {"Any", "Programming", "Misc", "Dark", "Pun", "Spooky", "Christmas"};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Inicializar la cola de peticiones de Volley
        requestQueue = Volley.newRequestQueue(this);

        // Inicializar componentes de la UI
        initUI();

        // Configurar los spinners
        setupSpinners();

        // Configurar el RecyclerView para el historial
        setupRecyclerView();

        // Configurar listeners para los botones
        setupButtonListeners();
    }

    /**
     * Inicializa las referencias a los componentes de la UI
     */
    private void initUI() {
        tvJoke = findViewById(R.id.tvJoke);
        btnGetJoke = findViewById(R.id.btnGetJoke);
        btnShare = findViewById(R.id.btnShare);
        spinnerCategory = findViewById(R.id.spinnerCategory);
        spinnerType = findViewById(R.id.spinnerType);
        recyclerViewHistory = findViewById(R.id.recyclerViewHistory);

        // El botón de compartir inicialmente deshabilitado (hasta que haya un chiste)
        btnShare.setEnabled(false);
    }

    /**
     * Configura los spinners para selección de categoría y tipo de chiste
     */
    private void setupSpinners() {
        // Spinner para las categorías
        ArrayAdapter<CharSequence> categoryAdapter = ArrayAdapter.createFromResource(this,
                R.array.joke_categories, android.R.layout.simple_spinner_item);
        categoryAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerCategory.setAdapter(categoryAdapter);

        // Spinner para el tipo de chiste (formato)
        ArrayAdapter<CharSequence> typeAdapter = ArrayAdapter.createFromResource(this,
                R.array.joke_types, android.R.layout.simple_spinner_item);
        typeAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerType.setAdapter(typeAdapter);
    }

    /**
     * Configura el RecyclerView para el historial de chistes
     */
    private void setupRecyclerView() {
        jokeHistoryAdapter = new JokeHistoryAdapter(jokeHistoryList);
        recyclerViewHistory.setLayoutManager(new LinearLayoutManager(this));
        recyclerViewHistory.setAdapter(jokeHistoryAdapter);

        // Configurar el listener para cuando se hace clic en un chiste del historial
        jokeHistoryAdapter.setOnItemClickListener(joke -> {
            currentJoke = joke;
            tvJoke.setText(joke.getFormattedJoke());
            btnShare.setEnabled(true);
        });
    }

    /**
     * Configura los listeners para los botones
     */
    private void setupButtonListeners() {
        // Botón para obtener un nuevo chiste
        btnGetJoke.setOnClickListener(v -> fetchJoke());

        // Botón para compartir el chiste actual
        btnShare.setOnClickListener(v -> shareJoke());
    }

    /**
     * Obtiene un chiste de la API según los filtros seleccionados
     */
    private void fetchJoke() {
        // Mostrar mensaje de carga
        tvJoke.setText(R.string.msg_loading);
        btnShare.setEnabled(false);

        // Construir la URL según las selecciones del usuario
        String url = buildJokeApiUrl();

        // Realizar la petición HTTP
        StringRequest stringRequest = new StringRequest(
                Request.Method.GET, url,
                response -> {
                    // Procesar la respuesta exitosa
                    processJokeResponse(response);
                },
                error -> {
                    // Manejar el error
                    handleApiError();
                });

        // Añadir la petición a la cola
        requestQueue.add(stringRequest);
    }

    /**
     * Construye la URL para la API de chistes según los filtros seleccionados
     * @return URL completa para la petición
     */
    private String buildJokeApiUrl() {
        StringBuilder urlBuilder = new StringBuilder(BASE_URL);

        // Añadir la categoría seleccionada
        int categoryPosition = spinnerCategory.getSelectedItemPosition();
        if (categoryPosition > 0) { // Si no es "Cualquiera"
            urlBuilder.append(apiCategories[categoryPosition]);
        } else {
            urlBuilder.append("Any");
        }

        // Añadir parámetros de formato
        urlBuilder.append("?format=json&lang=es");

        // Añadir filtro de tipo (si corresponde)
        int typePosition = spinnerType.getSelectedItemPosition();
        if (typePosition == 1) { // "Texto único"
            urlBuilder.append("&type=single");
        } else if (typePosition == 2) { // "Doble parte"
            urlBuilder.append("&type=twopart");
        }

        return urlBuilder.toString();
    }

    /**
     * Procesa la respuesta de la API y muestra el chiste
     * @param response Respuesta JSON de la API
     */
    private void processJokeResponse(String response) {
        Gson gson = new Gson();
        currentJoke = gson.fromJson(response, Joke.class);

        if (currentJoke != null && !currentJoke.isError()) {
            // Mostrar el chiste
            tvJoke.setText(currentJoke.getFormattedJoke());

            // Habilitar el botón de compartir
            btnShare.setEnabled(true);

            // Añadir el chiste al historial
            addJokeToHistory(currentJoke);
        } else {
            // Mostrar mensaje de error
            tvJoke.setText(R.string.msg_error_generic);
            btnShare.setEnabled(false);
        }
    }

    /**
     * Maneja los errores de la API
     */
    private void handleApiError() {
        tvJoke.setText(R.string.msg_error_network);
        btnShare.setEnabled(false);
        Toast.makeText(this, R.string.msg_error_network, Toast.LENGTH_SHORT).show();
    }

    /**
     * Añade un chiste al historial
     * @param joke Chiste a añadir
     */
    private void addJokeToHistory(Joke joke) {
        // Crear una copia del chiste para el historial
        Joke historicalJoke = new Joke();
        historicalJoke.setCategory(joke.getCategory());
        historicalJoke.setType(joke.getType());

        if (joke.isSingleJoke()) {
            historicalJoke.setJoke(joke.getJoke());
        } else {
            historicalJoke.setSetup(joke.getSetup());
            historicalJoke.setDelivery(joke.getDelivery());
        }

        // Añadir al inicio de la lista para mostrar los más recientes primero
        jokeHistoryList.add(0, historicalJoke);
        jokeHistoryAdapter.notifyItemInserted(0);

        // Hacer scroll hasta el inicio de la lista
        recyclerViewHistory.scrollToPosition(0);
    }

    /**
     * Comparte el chiste actual
     */
    private void shareJoke() {
        if (currentJoke != null) {
            String shareText = getString(R.string.share_message,
                    currentJoke.getFormattedJoke(),
                    currentJoke.getCategory());

            Intent shareIntent = new Intent(Intent.ACTION_SEND);
            shareIntent.setType("text/plain");
            shareIntent.putExtra(Intent.EXTRA_SUBJECT, getString(R.string.share_title));
            shareIntent.putExtra(Intent.EXTRA_TEXT, shareText);

            startActivity(Intent.createChooser(shareIntent, getString(R.string.share_title)));
        }
    }
}