package com.duoc.gamerzone.web;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;

import java.util.Set;

// Ayuda para probar las validaciones de los formularios
public final class Validar {

    private static final Validator VALIDADOR = Validation.buildDefaultValidatorFactory().getValidator();

    private Validar() {
    }

    public static <T> Set<ConstraintViolation<T>> objeto(T objeto) {
        return VALIDADOR.validate(objeto);
    }
}
