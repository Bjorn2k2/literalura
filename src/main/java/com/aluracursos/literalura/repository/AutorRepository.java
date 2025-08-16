package com.aluracursos.literalura.repository;

import com.aluracursos.literalura.domain.Autor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface AutorRepository extends JpaRepository<Autor, Long> {

    // Evitar duplicados por nombre + fechas
    Optional<Autor> findByNombreIgnoreCaseAndFechaNacimientoAndFechaFallecimiento(
            String nombre, Integer fechaNacimiento, Integer fechaFallecimiento
    );

    // Autores vivos en un año: nacidos <= año y (sin fallecer o fallecidos >= año)
    @Query("""
           select a from Autor a
           where (a.fechaNacimiento is null or a.fechaNacimiento <= :anio)
             and (a.fechaFallecimiento is null or a.fechaFallecimiento >= :anio)
           """)
    List<Autor> autoresVivosEn(Integer anio);
}
