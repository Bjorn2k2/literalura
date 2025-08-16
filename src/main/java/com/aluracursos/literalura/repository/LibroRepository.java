// LibroRepository.java
package com.aluracursos.literalura.repository;

import com.aluracursos.literalura.domain.Libro;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface LibroRepository extends JpaRepository<Libro, Long> {

    @EntityGraph(attributePaths = "autor")
    List<Libro> findAllBy(); // equivalente a findAll pero con autor

    @EntityGraph(attributePaths = "autor")
    List<Libro> findByIdiomaIgnoreCase(String idioma);

    boolean existsByTituloIgnoreCaseAndAutor_NombreIgnoreCase(String titulo, String nombreAutor);
}

