package com.example.appchistesdeldia.model;

/**
 * Clase base para representar un chiste de la API
 */
public class Joke {
    private String category;
    private String type;
    private String joke;
    private String setup;
    private String delivery;
    private boolean error;
    private String lang;

    // Getters y setters
    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getJoke() {
        return joke;
    }

    public void setJoke(String joke) {
        this.joke = joke;
    }

    public String getSetup() {
        return setup;
    }

    public void setSetup(String setup) {
        this.setup = setup;
    }

    public String getDelivery() {
        return delivery;
    }

    public void setDelivery(String delivery) {
        this.delivery = delivery;
    }

    public boolean isError() {
        return error;
    }

    public void setError(boolean error) {
        this.error = error;
    }

    public String getLang() {
        return lang;
    }

    public void setLang(String lang) {
        this.lang = lang;
    }

    /**
     * Determina si el chiste es de tipo único (solo tiene texto joke) o es de tipo setup-delivery
     * @return true si el chiste es de tipo único, false si es de tipo setup-delivery
     */
    public boolean isSingleJoke() {
        return joke != null && !joke.isEmpty();
    }

    /**
     * Obtiene el texto completo del chiste, independientemente de su formato
     * @return El texto del chiste formateado para mostrar
     */
    public String getFormattedJoke() {
        if (isSingleJoke()) {
            return joke;
        } else {
            return setup + "\n\n" + delivery;
        }
    }

    @Override
    public String toString() {
        return getFormattedJoke();
    }
}
