package com.aluracursos.literalura.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public record DatosLibros(
        @JsonProperty("title") String titulo,
        // 'autor' en singular pero es una lista (tomaremos el primero)
        @JsonProperty("authors") List<DatosAutor> autor,
        @JsonProperty("languages") List<String> idiomas,
        @JsonProperty("download_count") Double numeroDeDescargas
) {}
