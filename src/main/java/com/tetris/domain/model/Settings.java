package com.tetris.domain.model;

public class Settings {
    private int id;
    private double musicVolume;
    private double sfxVolume;
    private boolean darkMode;

    public Settings() {
    }

    public Settings(double musicVolume, double sfxVolume, boolean darkMode) {
        this.musicVolume = musicVolume;
        this.sfxVolume = sfxVolume;
        this.darkMode = darkMode;
    }

    // Getters e Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public double getMusicVolume() {
        return musicVolume;
    }

    public void setMusicVolume(double musicVolume) {
        this.musicVolume = musicVolume;
    }

    public double getSfxVolume() {
        return sfxVolume;
    }

    public void setSfxVolume(double sfxVolume) {
        this.sfxVolume = sfxVolume;
    }

    public boolean isDarkMode() {
        return darkMode;
    }

    public void setDarkMode(boolean darkMode) {
        this.darkMode = darkMode;
    }

    @Override
    public String toString() {
        return "Settings{id=" + id + ", music=" + musicVolume + ", sfx=" + sfxVolume + ", dark=" + darkMode + "}";
    }
}
