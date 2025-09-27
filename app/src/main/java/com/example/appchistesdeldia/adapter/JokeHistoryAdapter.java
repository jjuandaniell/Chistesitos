package com.example.appchistesdeldia.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.appchistesdeldia.R;
import com.example.appchistesdeldia.model.Joke;

import java.util.List;

/**
 * Adaptador para mostrar el historial de chistes en un RecyclerView
 */
public class JokeHistoryAdapter extends RecyclerView.Adapter<JokeHistoryAdapter.JokeViewHolder> {

    private final List<Joke> jokeList;
    private OnItemClickListener listener;

    /**
     * Constructor del adaptador
     * @param jokeList Lista de chistes para mostrar en el historial
     */
    public JokeHistoryAdapter(List<Joke> jokeList) {
        this.jokeList = jokeList;
    }

    @NonNull
    @Override
    public JokeViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_joke_history, parent, false);
        return new JokeViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull JokeViewHolder holder, int position) {
        Joke joke = jokeList.get(position);
        holder.bind(joke);
    }

    @Override
    public int getItemCount() {
        return jokeList.size();
    }

    /**
     * Interfaz para manejar clics en los elementos del historial
     */
    public interface OnItemClickListener {
        void onItemClick(Joke joke);
    }

    /**
     * Establece el listener para los clics en los elementos
     * @param listener Listener a establecer
     */
    public void setOnItemClickListener(OnItemClickListener listener) {
        this.listener = listener;
    }

    /**
     * ViewHolder para los elementos de chiste
     */
    class JokeViewHolder extends RecyclerView.ViewHolder {
        private final TextView tvHistoryJoke;
        private final TextView tvHistoryCategory;

        public JokeViewHolder(@NonNull View itemView) {
            super(itemView);
            tvHistoryJoke = itemView.findViewById(R.id.tvHistoryJoke);
            tvHistoryCategory = itemView.findViewById(R.id.tvHistoryCategory);

            itemView.setOnClickListener(v -> {
                int position = getAdapterPosition();
                if (position != RecyclerView.NO_POSITION && listener != null) {
                    listener.onItemClick(jokeList.get(position));
                }
            });
        }

        public void bind(Joke joke) {
            tvHistoryJoke.setText(joke.getFormattedJoke());
            tvHistoryCategory.setText(joke.getCategory());
        }
    }
}
