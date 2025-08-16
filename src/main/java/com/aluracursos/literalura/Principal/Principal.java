package com.aluracursos.literalura.Principal;

import com.aluracursos.desafio.service.ConsumoAPI;
import com.aluracursos.desafio.service.ConvierteDatos;
import com.aluracursos.literalura.domain.Autor;
import com.aluracursos.literalura.domain.Libro;
import com.aluracursos.literalura.model.Datos;
import com.aluracursos.literalura.model.DatosAutor;
import com.aluracursos.literalura.model.DatosLibros;
import com.aluracursos.literalura.repository.AutorRepository;
import com.aluracursos.literalura.repository.LibroRepository;
import com.aluracursos.literalura.service.ConsultaService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Optional;
import java.util.Scanner;

@Component
public class Principal implements CommandLineRunner {

    private static final String URL_BASE = "https://gutendex.com/books/";

    private final LibroRepository libroRepository;
    private final AutorRepository autorRepository;
    private final ConsultaService consultaService;

    // Utilidades para HTTP y JSON (no son beans de Spring en tu proyecto)
    private final ConsumoAPI consumoAPI = new ConsumoAPI();
    private final ConvierteDatos conversor = new ConvierteDatos();
    private final Scanner teclado = new Scanner(System.in);

    public Principal(LibroRepository libroRepository,
                     AutorRepository autorRepository,
                     ConsultaService consultaService) {
        this.libroRepository = libroRepository;
        this.autorRepository = autorRepository;
        this.consultaService = consultaService;
    }

    @Override
    public void run(String... args) {
        mostrarMenu();
    }

    private void mostrarMenu() {
        boolean salir = false;
        while (!salir) {
            try {
                System.out.println("\n========== LITERALURA ==========");
                System.out.println("1) Buscar libro por título (guardar el primero)");
                System.out.println("2) Listar TODOS los libros guardados");
                System.out.println("3) Listar libros por idioma");
                System.out.println("4) Listar AUTORES");
                System.out.println("5) Listar autores VIVOS en un año");
                System.out.println("0) Salir");
                System.out.print("Elige una opción: ");

                int opcion = Integer.parseInt(teclado.nextLine().trim());

                switch (opcion) {
                    case 1 -> buscarYGuardarPorTitulo();
                    case 2 -> listarTodosLosLibros();
                    case 3 -> listarLibrosPorIdioma();
                    case 4 -> listarAutores();
                    case 5 -> listarAutoresVivosEnAnio();
                    case 0 -> {
                        System.out.println("💖 ¡Hasta pronto!");
                        salir = true;
                    }
                    default -> System.out.println("⚠️ Opción inválida.");
                }
            } catch (NumberFormatException e) {
                System.out.println("⚠️ Ingresa un número válido.");
            } catch (Exception e) {
                System.out.println("💥 Error: " + e.getMessage());
            }
        }
    }

    // 1) Buscar por título y guardar el PRIMER resultado
    private void buscarYGuardarPorTitulo() {
        System.out.print("🔎 Título a buscar: ");
        var tituloBuscado = teclado.nextLine().trim();
        if (tituloBuscado.isBlank()) {
            System.out.println("⚠️ El título no puede estar vacío.");
            return;
        }

        var url = URL_BASE + "?search=" + URLEncoder.encode(tituloBuscado, StandardCharsets.UTF_8);

        Datos datos;
        try {
            var json = consumoAPI.obtenerDatos(url);
            datos = conversor.obtenerDatos(json, Datos.class);
        } catch (Exception e) {
            System.out.println("💥 Error consultando la API: " + e.getMessage());
            return;
        }

        if (datos == null || datos.resultados() == null || datos.resultados().isEmpty()) {
            System.out.println("🙈 No se encontraron resultados.");
            return;
        }

        DatosLibros dl = datos.resultados().get(0);

        // === Autor (primer autor) ===
        DatosAutor da = Optional.ofNullable(dl.autor())
                .filter(list -> !list.isEmpty())
                .map(list -> list.get(0))
                .orElse(null);

        String nombreAutor = da != null ? da.nombre() : "Desconocido";
        Integer fechaNac = da != null ? da.fechaDeNacimiento() : null;
        Integer fechaDef = da != null ? da.fechaDeFallecimiento() : null;

        // Buscar/crear autor (usando fechaNacimiento/fechaFallecimiento)
        Autor autor = autorRepository
                .findByNombreIgnoreCaseAndFechaNacimientoAndFechaFallecimiento(nombreAutor, fechaNac, fechaDef)
                .orElseGet(() -> autorRepository.save(new Autor(nombreAutor, fechaNac, fechaDef)));

        // === Idioma (primer idioma) ===
        String idioma = Optional.ofNullable(dl.idiomas())
                .filter(list -> !list.isEmpty())
                .map(list -> list.get(0))
                .orElse("en");

        // Descargas → Integer
        Integer descargas = Optional.ofNullable(dl.numeroDeDescargas())
                .map(Double::intValue)
                .orElse(0);

        String titulo = Optional.ofNullable(dl.titulo()).orElse("-");

        // Evitar duplicados por título + autor
        if (libroRepository.existsByTituloIgnoreCaseAndAutor_NombreIgnoreCase(titulo, nombreAutor)) {
            System.out.println("ℹ️ Ya tenías guardado ese libro (título + autor).");
            return;
        }

        Libro libro = new Libro(titulo, autor, idioma, descargas);
        libroRepository.save(libro);
        System.out.println("✅ Guardado: " + libro);
    }

    // 2) Listar todos los libros (usa ConsultaService con @Transactional)
    private void listarTodosLosLibros() {
        var todos = consultaService.obtenerTodosConAutor();
        if (todos.isEmpty()) {
            System.out.println("🗂️ No hay libros guardados aún.");
            return;
        }
        System.out.println("\n📚 Libros guardados:");
        todos.forEach(l -> System.out.printf("- %s | %s | %s | %d%n",
                l.getTitulo(),
                l.getAutor() != null ? l.getAutor().getNombre() : "-",
                l.getIdioma(),
                l.getNumeroDescargas()));
    }

    // 3) Listar libros por idioma (usa ConsultaService con @Transactional)
    private void listarLibrosPorIdioma() {
        System.out.print("🌐 Idioma (en, es, fr, ...): ");
        var idioma = teclado.nextLine().trim();
        if (idioma.isBlank()) {
            System.out.println("⚠️ Debes ingresar un idioma.");
            return;
        }

        var lista = consultaService.obtenerPorIdiomaConAutor(idioma);
        if (lista.isEmpty()) {
            System.out.println("🙈 No hay libros guardados en idioma " + idioma);
            return;
        }
        System.out.println("\n📚 Libros en idioma " + idioma + ":");
        lista.forEach(l -> System.out.printf("- %s | %s | descargas: %d%n",
                l.getTitulo(),
                l.getAutor() != null ? l.getAutor().getNombre() : "-",
                l.getNumeroDescargas()));
    }

    // 4) Listar autores (simple)
    private void listarAutores() {
        var autores = autorRepository.findAll();
        if (autores.isEmpty()) {
            System.out.println("🗂️ No hay autores guardados aún.");
            return;
        }
        System.out.println("\n🖋️ Autores guardados:");
        autores.forEach(a -> System.out.printf("- %s (nac: %s, fallec: %s)%n",
                a.getNombre(),
                a.getFechaNacimiento() == null ? "-" : a.getFechaNacimiento().toString(),
                a.getFechaFallecimiento() == null ? "-" : a.getFechaFallecimiento().toString()));
    }

    // 5) Autores vivos en un año (consulta en AutorRepository)
    private void listarAutoresVivosEnAnio() {
        System.out.print("📅 Año: ");
        var texto = teclado.nextLine().trim();
        Integer anio;
        try {
            anio = Integer.parseInt(texto);
        } catch (NumberFormatException e) {
            System.out.println("⚠️ Año inválido.");
            return;
        }

        var vivos = autorRepository.autoresVivosEn(anio);
        if (vivos.isEmpty()) {
            System.out.println("🙈 No hay autores vivos en " + anio);
            return;
        }
        System.out.println("\n🟢 Autores vivos en " + anio + ":");
        vivos.forEach(a -> System.out.printf("- %s (nac: %s, fallec: %s)%n",
                a.getNombre(),
                a.getFechaNacimiento() == null ? "-" : a.getFechaNacimiento().toString(),
                a.getFechaFallecimiento() == null ? "-" : a.getFechaFallecimiento().toString()));
    }
}
