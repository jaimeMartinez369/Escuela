package com.jaime.escuela.utils;

import java.util.concurrent.atomic.AtomicInteger;

public class FuncionesH2 {

    private static final AtomicInteger CONTADOR =
            new AtomicInteger(0);

    public static String generarEmail(
            String nombre,
            String paterno,
            String materno) {

        return StringCustomUtils.normalizarTexto(
                nombre.trim() + "." +
                        paterno.trim() + "." +
                        materno.trim()
        ).replace(" ", "")
                + "@escuela.com.mx";
    }

    public static String generarMatricula(
            String nombre,
            String paterno,
            String materno) {

        return String.format(
                "%010d",
                CONTADOR.incrementAndGet()
        );
    }
}