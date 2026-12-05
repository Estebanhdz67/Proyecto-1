# Club Deportivo Séneca – Proyecto 3

Proyecto del curso ISIS-1226 Diseño y Programación Orientado a Objetos (Universidad de los Andes).

**Integrantes:** Esteban David Hernández Arias, Gabriel Esteban Ortegón Crespo y César Andrey Sanmiguel Mahecha.

En este proyecto pasamos la aplicación del club de consola a una interfaz gráfica en Java Swing y agregamos gráficas dinámicas con filtros (pastel, barras, líneas y dos complementarias).

## Cómo ejecutarlo

1. Importar el proyecto en Eclipse (File → Import → Existing Projects into Workspace) con JDK 21 y JUnit 5.
2. Ejecutar `presentacion.grafica.InicioProyecto3`.
3. Entrar por **Acceso / salir** con uno de los usuarios de prueba (la contraseña es `123` para todos).

Si no existe `datos/clubDeportivoSeneca.bin` o es de una versión anterior, la aplicación carga los datos iniciales y el histórico de 8 semanas para las gráficas, y los guarda.

| Usuario | Rol |
|---|---|
| `admin` | Administrador |
| `ancelotti`, `guardiola` | Empleado (entrenador) |
| `fisio` | Empleado (fisioterapeuta) |
| `pau`, `messi`, `cr7`, `neymar`, `mbappe`, `bellingham`, `vinicius` | Socio (Real Madrid Sub17) |
| `lamine`, `pedri`, `gavi`, `lewandowski`, `raphinha`, `dejong`, `terstegen` | Socio (Barcelona Sub17) |

Las gráficas se abren desde el menú **Gráficas**. También se pueden abrir solas con `presentacion.visualizaciones.VentanaGraficas`.

## Pruebas

Las pruebas están en `src/test` (JUnit 5): 47 pruebas, todas pasan. `GraficasTest` prueba los cálculos de las gráficas y los filtros. `PruebaInterfazP3` es una prueba aparte (con `main`) que revisa que la interfaz arme sus paneles.

## Estructura

| Carpeta / paquete | Qué tiene |
|---|---|
| `src/logica` | `ClubDeportivoSeneca` (fachada) y las clases del dominio |
| `src/logica/graficas` | Cálculo de los datos de cada gráfica (`GeneradorDatosGraficas`, `FiltroGrafica`, …) |
| `src/presentacion/grafica` | Interfaz Swing (`InicioProyecto3`, `VentanaClub`, paneles por rol) |
| `src/presentacion/visualizaciones` | Dibujo de las gráficas con Java2D y sus filtros |
| `src/presentacion` | Datos iniciales, datos históricos y las consolas del Proyecto 2 |
| `src/persistencia` | Archivo serializable y archivo plano |
| `datos/` | `clubDeportivoSeneca.bin` y `usuarios.csv` |
| `Diagramas y Analisis/` | Documento de diseño, UML general, UML de Swing y diagramas de las gráficas |
