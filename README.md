# AulaLógica · Aprende Java junto a tu gato

Aplicación de escritorio en **Java Swing** para aprender Java desde cero, al estilo Duolingo:
camino de unidades, materia, ejercicios, examen final y un **gato virtual** que acompaña al estudiante.

- Inicio de sesión y registro (contraseñas cifradas con PBKDF2, sin usuarios ni correos repetidos).
- Menú a la izquierda: **Inicio** (introducción a Java), **Unidades**, **Mi gato**, **Perfil**, **Cerrar sesión**.
- **14 unidades** de Java, cada una con lecciones, práctica y examen final.
- Ejercicios de **opción múltiple (A/B/C/D)**, **completar código** y **completar la frase**.
- La siguiente unidad se desbloquea **solo al aprobar el examen** (70 %). La regla se valida en la capa de servicio.
- Al registrarse, cada usuario recibe un **gato al azar** de una base de 12 gatos. El sorteo elige entre los que
  menos se han repetido, para que no salga el mismo.
- El gato tiene **vida**, comida, limpieza, cariño y felicidad. Solo se cansa mientras usas la app.
  Lo cuidas acariciándolo, bañándolo, alimentándolo y jugando con él, y se pone feliz cuando respondes bien.

No usa librerías externas ni base de datos instalada: solo **Java 21**.

## 👥 Integrantes y distribución del trabajo

**Universidad Técnica de Ambato** ·

Facultad de Ingeniería en Sistemas, Electrónica e Industrial.

**Carrera:** 

Ingeniería en Software · 1.º B

**Asignatura:**

Algoritmos y Lógica de Programación

**Docente:**

Ing. Mg. José Rubén Caiza Caizabuano

**Ciclo académico:** 

Julio – Diciembre 2026

| N.º | Integrante | Responsabilidad |
|-----|------------|-----------------|
| 1 | Valeria Ortiz | README y guía de instalación y ejecución |
| 2 | Joselyn Guaman | Objetivos, recomendaciones, necesidad, perfil del usuario y plan temático |
| 3 | Sandra Alulema | Informe del proyecto (Hito 1 e informe final) |
| 4 | Anthony Armas | Código del aplicativo y paso a Java de las tres prácticas del Hito 1 |
| 5 | Andrés Vayas | Repositorio y pruebas del aplicativo |

---

## 1. Requisitos

1. **JDK 21** (por ejemplo, Eclipse Temurin 21). Compruébalo en PowerShell:
   ```powershell
   java -version
   javac -version
   ```
2. **Visual Studio Code** con la extensión **Extension Pack for Java** (de Microsoft).

## 2. Abrir y ejecutar en VS Code

1. Descomprime el ZIP, por ejemplo en `Documentos\AulaLogicaSwing`.
2. En VS Code: **Archivo → Abrir carpeta…** y elige la carpeta **AulaLogicaSwing**
   (la que contiene `src`, `contenido` y este README).
3. Espera a que la extensión de Java termine de cargar (abajo a la izquierda).
4. Abre `src/ec/edu/uta/aulalogica/Main.java` y pulsa **Run** (o **F5** y elige *AulaLógica (aplicación)*).

## 3. Ejecutar desde la terminal (PowerShell)

Desde la carpeta del proyecto:

```powershell
javac -encoding UTF-8 -d out -sourcepath src src/ec/edu/uta/aulalogica/Main.java src/ec/edu/uta/aulalogica/pruebas/PruebasAulaLogica.java
java -cp out ec.edu.uta.aulalogica.Main
```

Atajos: doble clic en `ejecutar.bat`, o
`powershell -ExecutionPolicy Bypass -File .\ejecutar.ps1`.

## 4. Pruebas

**Pruebas automáticas** (no tocan tus cuentas, usan una carpeta temporal):

```powershell
java -cp out ec.edu.uta.aulalogica.pruebas.PruebasAulaLogica
```

Revisan que los 14 archivos de materia no tengan errores y que cada ejercicio acepte su respuesta correcta.
También prueban el registro (duplicados, contraseñas débiles), el inicio de sesión, que dos usuarios no se mezclen,
el desbloqueo de unidades, el examen (60 % no aprueba, 100 % sí) y los cuidados del gato.
En VS Code también puedes elegir *Pruebas automáticas* con F5.

**Prueba manual sugerida:**
1. Crea dos cuentas (por ejemplo `ana` y `luis`). Cada una recibe un gato distinto.
2. Con `ana`: lee las lecciones de la Unidad 1, resuelve la práctica y aprueba el examen.
3. Cierra sesión y entra con `luis`: su progreso está vacío y la Unidad 2 sigue bloqueada.
4. Cierra la app, espera unos minutos y vuelve a entrar: el gato tiene los mismos indicadores
   (no se cansa con la app cerrada).

## 5. Reglas del juego

| Regla | Valor |
|---|---|
| Unidad 1 | Siempre abierta |
| Desbloquear la siguiente | Aprobar el examen final de la anterior |
| Requisito para el examen | Leer todas las lecciones **y** resolver toda la práctica |
| Nota mínima | 70 % (con 5 preguntas: 4 correctas) |
| Repetir el examen | Sí, ilimitado; se guarda la mejor nota |
| Práctica | Si fallas un ejercicio, se repite al final de la sesión |
| Puntos | Lección +10 · ejercicio nuevo +10 · examen aprobado +50 · examen perfecto +25 · 150 puntos por nivel |

**El gato:**

- La **vida** es el promedio de comida, limpieza, cariño y felicidad (de 0 a 100).
- Por cada minuto de uso **activo** baja: comida 1.2, limpieza 0.8, cariño 1.0 y felicidad 0.9.
  Si pasan 2 minutos sin mouse ni teclado, o la ventana está minimizada, se duerme y deja de cansarse.
  Con la app cerrada no baja nada.
- **Responder bien** da +6 de felicidad y **1 croqueta**; aprobar un examen da +25 de felicidad y 5 croquetas.
  Equivocarse no lo castiga: solo te anima.
- Cuidados:
  - **Acariciar:** +10 de cariño. También puedes hacer clic sobre el gato.
  - **Bañar:** +45 de limpieza.
  - **Alimentar:** +30 de comida y gasta 1 croqueta.
  - **Jugar:** +15 de felicidad.
- Cambia de expresión según su ánimo: radiante, feliz, tranquilo, triste o muy triste (llora).
  Tiene animaciones de saltos, corazones, burbujas, comida, juego, confeti y "zzz" al dormir.

Los valores se pueden ajustar en `servicio/GatoServicio.java` y `servicio/ProgresoServicio.java`.

## 6. Estructura (MVC por capas)

```
AulaLogicaSwing/
├── contenido/                 ← materia y base de gatos (texto editable)
│   ├── unidad01.txt … unidad14.txt
│   ├── gatos.txt
│   └── LEEME-FORMATO.txt      ← cómo escribir o corregir la materia
├── datos/usuarios/            ← se crea solo: una cuenta por archivo
├── src/ec/edu/uta/aulalogica/
│   ├── Main.java
│   ├── controlador/           ← AppControlador: arma las capas y cambia de ventana
│   ├── modelo/                ← Usuario, Mascota, Unidad, Ejercicio…
│   ├── repositorio/           ← lectura y escritura de archivos
│   ├── servicio/              ← reglas: registro, progreso, desbloqueo, gato
│   ├── vista/                 ← interfaz Swing (acceso, principal, gato, componentes)
│   └── pruebas/               ← PruebasAulaLogica
└── .vscode/                   ← configuración para ejecutar en VS Code
```

- La **vista** nunca decide si una respuesta es correcta: envía lo que escribió el usuario a `ProgresoServicio`,
  que corrige y aplica las reglas.
- Si alguien intenta practicar o presentar el examen de una unidad bloqueada, el servicio lanza
  `AccesoDenegadoException`.

## 7. Datos y seguridad

- Cada cuenta se guarda en `datos/usuarios/<usuario>.properties` (progreso, logros y gato).
- La contraseña **nunca** se guarda. Solo se guardan su hash **PBKDF2-HmacSHA256** (120 000 iteraciones)
  y una sal aleatoria.
- Para borrar todas las cuentas, cierra la app y elimina la carpeta `datos`.
- `datos/` está en `.gitignore`, así que no se sube a Git.

## 8. Agregar materia o gatos

- **Materia:** edita los archivos `contenido/unidadNN.txt` siguiendo `contenido/LEEME-FORMATO.txt`.
  No hace falta tocar Java. Después ejecuta las pruebas para validar.
- **Gatos:** agrega una línea en `contenido/gatos.txt` con su id, nombre, patrón
  (LISO, ATIGRADO, BICOLOR, CALICO, PUNTAS, MANCHAS o GALAXIA), colores y descripción.

## 9. Problemas comunes

- **"No se encontró la materia":** abriste otra carpeta. Abre en VS Code la carpeta `AulaLogicaSwing` completa.
- **`javac` no se reconoce:** instala el JDK 21 y reinicia VS Code y la terminal.
- **Los acentos se ven raros en la consola:** es solo la consola de Windows. La aplicación se ve bien.
  Si quieres, ejecuta `chcp 65001` antes de las pruebas.
