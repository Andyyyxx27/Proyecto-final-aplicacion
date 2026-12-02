# [AulaLogica]

> [Descripción corta de una línea: qué hace la aplicación]

**Universidad Técnica de Ambato** · Facultad de Ingeniería en Sistemas, Electrónica e Industrial
**Carrera:** Ingeniería en Software · 1.º B
**Asignatura:** [Algoritmos y Lógica de Programación]
**Docente:** [Ing. Nombre del docente]

---

## 👥 Integrantes

| N.º | Nombre |
|-----|--------|
| 1 | Valeria Ortiz |
| 2 | Joselyn Guaman |
| 3 | Sandra Guaman |
| 4 | Anthony Armas |
| 5 | Andres Vayas |

---

## 📖 Descripción

[Explica en 3 o 4 líneas el problema que resuelve la aplicación y para quién está pensada.]

## ✨ Funcionalidades

- [Funcionalidad 1]
- [Funcionalidad 2]
- [Funcionalidad 3]
- [Funcionalidad 4]

## 🛠️ Tecnologías utilizadas

- **Lenguaje:** Java
- **IDE:** [VS Code / NetBeans / IntelliJ]
- **Control de versiones:** Git y GitHub

## 📂 Estructura del proyecto

```
nombre-del-proyecto/
├── src/
│   ├── Main.java
│   └── [OtrasClases].java
├── datos/
│   └── [archivo].txt
└── README.md
```

## ⚙️ Requisitos previos

- JDK 17 o superior
- Git

## 🚀 Instalación y ejecución

1. Clonar el repositorio:
   ```bash
   git clone [URL-del-repositorio]
   cd [nombre-del-proyecto]
   ```
2. Compilar:
   ```bash
   javac src/*.java
   ```
3. Ejecutar:
   ```bash
   java -cp src Main
   ```

## 🧪 Ejemplo de uso

```
===== MENÚ =====
1. [Opción 1]
2. [Opción 2]
3. Salir
Elige una opción: 1
```

## 📌 Distribución del trabajo

| Integrante | Responsabilidad |
|------------|-----------------|
| Valeria Ortiz | [Tarea] |
| Joselyn Guaman | [Tarea] |
| Sandra Alulema | [Tarea] |
| Anthony Armas | [Tarea] |
| Andres Vayas | [Tarea] |

## 📄 Licencia

Proyecto académico con fines educativos.


















# AulaLógica

> Aplicación de escritorio en Java que enseña programación desde cero con lecciones, ejercicios con retroalimentación inmediata, exámenes por unidad y un gato virtual que acompaña al estudiante.

**Universidad Técnica de Ambato** · Facultad de Ingeniería en Sistemas, Electrónica e Industrial
**Carrera:** Ingeniería en Software · 1.º B
**Asignatura:** Algoritmos y Lógica de Programación
**Docente:** Ing. Mg. José Rubén Caiza Caizabuano
**Ciclo académico:** Julio – Diciembre 2026

---

## 👥 Integrantes

| N.º | Nombre |
|-----|--------|
| 1 | Valeria Ortiz |
| 2 | Joselyn Guaman |
| 3 | Sandra Alulema |
| 4 | Anthony Armas |
| 5 | Andrés Vayas |

---

## 📖 Descripción

En las primeras semanas de programación es común memorizar instrucciones aisladas sin saber decidir qué pasos necesita un problema, qué datos debe recibir y cómo comprobar el resultado. AulaLógica atiende esa dificultad con pequeñas actividades que obligan a pensar el procedimiento antes de escribir la solución completa.

Está pensada para estudiantes que recién empiezan a programar y necesitan practicar de forma individual después de una explicación presencial, con conocimientos iniciales de computación y poca experiencia en Java.

## ✨ Funcionalidades

- **14 unidades** de aprendizaje, desde "Pensamiento computacional y algoritmos" hasta "Verificación y pruebas", con **42 lecciones** (3 por unidad).
- **84 ejercicios de práctica** (6 por unidad): opción múltiple, completar código y completar la frase, con retroalimentación inmediata y explicación de la respuesta correcta.
- **Examen final por unidad** (5 preguntas, nota mínima 70 %): se conserva la mejor nota y se permiten reintentos.
- **Desbloqueo secuencial:** la Unidad 1 está abierta y las demás se habilitan al aprobar el examen de la anterior.
- **Registro e inicio de sesión** con validación de campos y contraseñas guardadas con PBKDF2.
- **Motivación:** puntos, niveles, 10 logros, racha y un **gato virtual** (12 gatos distintos, se asigna uno al azar al registrarse) con vida, comida, limpieza, cariño y felicidad.

## 🛠️ Tecnologías utilizadas

- **Lenguaje:** Java 21
- **Interfaz:** Swing (sin librerías externas)
- **IDE:** Visual Studio Code con Extension Pack for Java
- **Persistencia:** archivos de texto (materia) y archivos `.properties` (cuentas y progreso)
- **Arquitectura:** Modelo–Vista–Controlador con capas de servicio y repositorio
- **Control de versiones:** Git y GitHub

## 📂 Estructura del proyecto

```
AulaLogicaSwing/
├── src/ec/edu/uta/aulalogica/
│   ├── Main.java
│   ├── vista/          # Interfaz Swing (VentanaAcceso, VentanaPrincipal, PanelUnidad, ...)
│   ├── controlador/    # AppControlador
│   ├── servicio/       # Reglas del sistema (AuthServicio, ProgresoServicio, GatoServicio, ...)
│   ├── modelo/         # Usuario, Progreso, Mascota, Unidad, Leccion, Ejercicio, Logro
│   ├── repositorio/    # Lectura de contenido y guardado de cuentas y progreso
│   └── pruebas/        # PruebasAulaLogica
├── contenido/          # unidad01.txt ... unidad14.txt y gatos.txt
├── datos/              # se crea sola; guarda cuentas y progreso (no se sube a Git)
└── README.md
```

## ⚙️ Requisitos previos

- JDK 21
- Visual Studio Code con la extensión *Extension Pack for Java* (opcional si se compila por consola)
- Git

## 🚀 Instalación y ejecución

1. Clonar el repositorio:
   ```bash
   git clone https://github.com/valentinaortiz16/ProyectIntegrador_Grupo_5.git
   cd ProyectIntegrador_Grupo_5
   ```
2. Abrir en VS Code la carpeta `AulaLogicaSwing` completa (contiene `src` y `contenido`).
3. Abrir `src/ec/edu/uta/aulalogica/Main.java` y pulsar **Run**, o desde PowerShell, dentro de la carpeta `AulaLogicaSwing`:
   ```powershell
   javac -encoding UTF-8 -d out -sourcepath src src/ec/edu/uta/aulalogica/Main.java src/ec/edu/uta/aulalogica/pruebas/PruebasAulaLogica.java
   java -cp out ec.edu.uta.aulalogica.Main
   ```
4. Para ejecutar las pruebas automáticas:
   ```powershell
   java -cp out ec.edu.uta.aulalogica.pruebas.PruebasAulaLogica
   ```

La carpeta `datos/` se crea sola al registrar el primer usuario.

## 🧭 Ejemplo de uso

1. Al abrir la aplicación aparece **Iniciar sesión**; quien no tiene cuenta pulsa *Crea una aquí* y recibe un gato al registrarse.
2. En **Inicio** se ve el progreso y el botón *Continuar* lleva a la unidad pendiente.
3. En **Unidades** se elige la Unidad 1 y se recorren tres pasos: leer las 3 lecciones, resolver los 6 ejercicios y presentar el examen final.
4. Si un ejercicio sale mal, se muestra la respuesta correcta con su explicación y se repite al final de la práctica.
5. Al aprobar el examen (80 % o más con 5 preguntas) se desbloquea la Unidad 2. En **Mi gato** se puede acariciar, bañar, alimentar y jugar con la mascota.

## 📏 Reglas del sistema

| Regla | Valor |
|-------|-------|
| Desbloquear la siguiente unidad | Aprobar el examen final de la anterior |
| Requisito para el examen | Leer todas las lecciones y resolver toda la práctica |
| Nota mínima | 70 % (con 5 preguntas, 4 correctas) |
| Puntos | Lección +10, ejercicio nuevo +10, examen aprobado +50, examen perfecto +25; 150 puntos por nivel |
| Contraseña | Mínimo 8 caracteres con letra y número |
| Usuario | 3 a 20 caracteres (letras, números o `_`), único |

## 🧪 Pruebas

`PruebasAulaLogica` se ejecuta sin interfaz gráfica y usa una carpeta temporal para no tocar las cuentas reales. Resultado con JDK 21: **62 pruebas correctas, 0 fallidas**. Además se documentan 36 casos de prueba (19 de la aplicación y 17 de las prácticas del Hito 1) en el informe final.

## 📌 Distribución del trabajo

| Integrante | Responsabilidad |
|------------|-----------------|
| Valeria Ortiz | README y guía de instalación y ejecución |
| Joselyn Guaman | Objetivos, recomendaciones, necesidad, perfil del usuario y plan temático |
| Sandra Alulema | Informe del proyecto (Hito 1 e informe final) |
| Anthony Armas | Código del aplicativo y paso a Java de las tres prácticas del Hito 1 |
| Andrés Vayas | Repositorio y pruebas del aplicativo |

## 📄 Licencia

Proyecto académico con fines educativos.
