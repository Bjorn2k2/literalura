package com.aluracursos.literalura.service;


import com.aluracursos.literalura.domain.Libro;
import com.aluracursos.literalura.repository.LibroRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ConsultaService {
    private final LibroRepository libroRepository;
    public ConsultaService(LibroRepository libroRepository) { this.libroRepository = libroRepository; }

    @Transactional(readOnly = true)
    public List<Libro> obtenerTodosConAutor() {
        return libroRepository.findAllBy(); // ya trae autor
    }

    @Transactional(readOnly = true)
    public List<Libro> obtenerPorIdiomaConAutor(String idioma) {
        return libroRepository.findByIdiomaIgnoreCase(idioma); // ya trae autor
    }
}
