package com.grupo9.adocao.model;

/** Papel do responsável dentro do sistema. */
public enum PerfilUsuario {
    ADMINISTRADOR("Administrador"),
    VOLUNTARIO("Voluntário"),
    VETERINARIO("Veterinário");

    private final String rotulo;

    PerfilUsuario(String rotulo) { this.rotulo = rotulo; }

    public String getRotulo() { return rotulo; }
}
