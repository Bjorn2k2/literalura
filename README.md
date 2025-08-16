# literalura
un proyecto de practica para buscar datos de libros 

# 📚 Literalura

Aplicación de consola en **Java + Spring Boot + JPA** que consume la API pública de [Gutendex](https://gutendex.com/) para buscar, guardar y consultar información de libros y autores.

---

## 🚀 Tecnologías usadas
- **Java 17**
- **Spring Boot 3**
- **Spring Data JPA**
- **Hibernate**
- **H2 Database** (o el motor de tu preferencia)
- **Jackson** (para mapear JSON a objetos)

---

## ✨ Funcionalidades

### Libros
- 🔎 **Buscar libro por título** → Consulta en la API Gutendex, guarda el primer resultado encontrado en la base de datos.
- 📖 **Listar todos los libros guardados** → Con título, autor, idioma y descargas.
- 🌐 **Filtrar libros por idioma** → Busca en la base de datos según el idioma guardado.

### Autores
- 🖋️ **Listar todos los autores** → Con nombre, año de nacimiento y fallecimiento.
- 🟢 **Listar autores vivos en un año específico** → Consulta dinámica que busca autores nacidos antes y fallecidos después del año indicado (o aún vivos).

