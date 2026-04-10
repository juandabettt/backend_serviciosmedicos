Eres un desarrollador backend senior especializado en Spring Boot. Tu tarea es 
implementar COMPLETAMENTE el backend de un Sistema de Gestión Médica para una 
clínica. El proyecto debe compilar y ejecutarse sin errores con `mvn spring-boot:run`.

---

## TECNOLOGÍAS

- Java 17
- Spring Boot 3.x
- Maven
- Sin base de datos — todo en memoria (HashMap, List)
- Puerto: 8080
- CORS habilitado para http://localhost:3000

---

## ESTRUCTURA DE PAQUETES

Crea exactamente esta estructura en `src/main/java/com/clinica/`:
com.clinica/
├── ClinicaApplication.java
├── config/
│   └── CorsConfig.java
├── controller/
│   └── ClinicaController.java
├── facade/
│   └── ClinicaFacade.java
├── service/
│   ├── PacienteService.java
│   ├── AgendaService.java
│   ├── HistoriaClinicaService.java
│   ├── PrescripcionService.java
│   └── LaboratorioService.java
├── model/
│   ├── Paciente.java
│   ├── Medico.java
│   ├── Cita.java
│   ├── HistoriaClinica.java
│   ├── Prescripcion.java
│   └── Examen.java
├── dto/
│   ├── HistoriaCompletaDTO.java
│   ├── AgendarCitaRequest.java
│   ├── PrescripcionRequest.java
│   └── ExamenRequest.java
└── util/
└── DataStore.java

---

## MODELOS (todos los campos con getters/setters o usa Lombok @Data)

**Paciente:**
- UUID id
- String nombre, apellido, documento (único), email, password
- List<String> alergias
- List<UUID> citasIds

**Medico:**
- UUID id
- String nombre
- String especialidad  (valores: "Cardiologia", "Pediatria", "Medicina General", 
  "Neurologia", "Dermatologia")
- List<String> horariosDisponibles  (strings ISO 8601)

**Cita:**
- UUID id
- UUID pacienteId, medicoId
- String especialidad, fecha, estado (pendiente/completada/cancelada), recordatorio

**HistoriaClinica:**
- UUID id, pacienteId
- List<Consulta> consultas  (clase interna: fecha, diagnostico, medico, notas)
- List<String> alergias

**Prescripcion:**
- UUID id, pacienteId, medicoId
- List<Medicamento> medicamentos  (clase interna: nombre, dosis, duracion)
- String fecha

**Examen:**
- UUID id, pacienteId
- String tipo  (hemograma / glicemia / perfil_lipidico)
- Map<String, Double> resultado
- Map<String, Object> valorRef
- String estado  (normal / anormal)
- String fecha

---

## DataStore.java — SINGLETON EN MEMORIA

Debe ser un @Component con estas colecciones inicializadas:

```java
Map<UUID, Paciente>      pacientes         = new HashMap<>();
Map<UUID, Medico>        medicos           = new HashMap<>();
Map<UUID, Cita>          citas             = new HashMap<>();
Map<UUID, HistoriaClinica> historias       = new HashMap<>();
Map<UUID, Prescripcion>  prescripciones    = new HashMap<>();
Map<UUID, Examen>        examenes          = new HashMap<>();
```

En el constructor o @PostConstruct, inicializa exactamente estos 5 médicos 
predefinidos con horarios disponibles (genera al menos 6 slots por médico, 
fechas futuras en formato ISO 8601):

1. Dra. Ana Torres — Cardiologia
2. Dr. Luis Pérez — Cardiologia  
3. Dra. María Gómez — Pediatria
4. Dr. Carlos Ruiz — Medicina General
5. Dra. Sofía Castro — Neurologia

---

## SERVICIOS — lógica de cada uno

**PacienteService:**
- `registrar(Paciente p)`: valida que el documento no exista ya en el DataStore 
  (lanza excepción si duplicado), asigna UUID, guarda y retorna el paciente.
- `buscarPorId(UUID id)`: retorna el paciente o lanza RuntimeException("Paciente 
  no encontrado").
- `validarAlergias(UUID pacienteId, List<String> medicamentos)`: retorna lista de 
  conflictos (alergias del paciente que coincidan con algún medicamento).

**AgendaService:**
- `getMedicosPorEspecialidad(String especialidad)`: filtra médicos del DataStore.
- `getDisponibilidad(UUID medicoId)`: retorna horarios disponibles del médico.
- `reservarSlot(UUID medicoId, String fecha)`: elimina ese slot de 
  horariosDisponibles (lanza excepción si ya no está disponible) y crea + guarda 
  la Cita, retornándola.
- `cancelarCita(UUID citaId)`: cambia estado a "cancelada" y devuelve el slot al 
  médico.

**HistoriaClinicaService:**
- `getHistoria(UUID pacienteId)`: retorna la HistoriaClinica (crea una vacía si 
  no existe).
- `agregarConsulta(UUID pacienteId, Consulta consulta)`: agrega al historial.

**PrescripcionService:**
- `crear(Prescripcion p)`: asigna UUID, fecha actual ISO 8601, guarda y retorna.
- `getPorPaciente(UUID pacienteId)`: retorna todas las prescripciones del paciente.

**LaboratorioService:**
- `solicitarExamen(UUID pacienteId, String tipo)`: genera resultados simulados con 
  valores aleatorios realistas según tipo:
  - hemograma → hemoglobina (rango normal: 12–17 g/dL), hematocrito (36–50%)
  - glicemia → glucosa (rango normal: 70–100 mg/dL)
  - perfil_lipidico → colesterolTotal (normal: <200), HDL (normal: >40), 
    trigliceridos (normal: <150)
  
  Genera valores con ~30% probabilidad de estar fuera de rango para hacer la 
  demo interesante. Calcula el estado "normal" o "anormal" comparando con 
  valorRef. Guarda y retorna el Examen.
- `getExamenesPorPaciente(UUID pacienteId)`: retorna lista de exámenes.

---

## ClinicaFacade.java — ORQUESTADOR CENTRAL

Cada método DEBE invocar mínimo 2 subsistemas. Es un @Service que inyecta todos 
los servicios.

```java
// 1. Invoca PacienteService (validar existe) + AgendaService (reservar slot)
public Cita agendarCita(UUID pacienteId, String especialidad, String fecha)

// 2. Invoca HistoriaClinicaService + PrescripcionService + LaboratorioService
//    Retorna HistoriaCompletaDTO con los tres consolidados
public HistoriaCompletaDTO verHistoriaCompleta(UUID pacienteId)

// 3. Invoca PacienteService (validar alergias) + PrescripcionService (crear)
//    Si hay conflictos de alergia, lanza excepción con mensaje descriptivo
public Prescripcion generarPrescripcion(UUID pacienteId, 
                                        List<Medicamento> medicamentos)

// 4. Invoca PacienteService (validar existe) + LaboratorioService (simular)
//    Procesa cada tipo de examen solicitado y retorna lista de resultados
public List<Examen> solicitarExamenes(UUID pacienteId, List<String> tiposExamen)
```

**HistoriaCompletaDTO** debe contener:
- HistoriaClinica historia
- List<Prescripcion> prescripciones
- List<Examen> examenes

---

## ClinicaController.java — ENDPOINTS REST

Todos los endpoints deben retornar ResponseEntity con manejo de excepciones 
(try/catch que retorne 400 o 404 con mensaje de error en JSON).
POST   /api/clinica/paciente
Body: { nombre, apellido, documento, email, password, alergias[] }
→ 201 Created con el Paciente creado
POST   /api/clinica/cita
Body: { pacienteId, especialidad, fecha }
→ 201 Created con la Cita agendada
GET    /api/clinica/historia/{pacienteId}
→ 200 OK con HistoriaCompletaDTO
POST   /api/clinica/prescripcion
Body: { pacienteId, medicoId, medicamentos: [{nombre, dosis, duracion}] }
→ 201 Created con la Prescripcion, o 400 si hay conflicto de alergias
POST   /api/clinica/laboratorio
Body: { pacienteId, examenes: ["hemograma", "glicemia"] }
→ 201 Created con List<Examen> con resultados simulados
GET    /api/clinica/medicos?especialidad=Cardiologia
→ 200 OK con List<Medico> filtrada por especialidad

---

## CorsConfig.java

Configura CORS para aceptar peticiones desde `http://localhost:3000` con métodos 
GET, POST, PUT, DELETE y headers Content-Type, Authorization.

---

## pom.xml

Incluye estas dependencias:
- spring-boot-starter-web
- spring-boot-starter-validation
- lombok
- spring-boot-devtools (scope runtime)

---

## REQUISITOS DE CALIDAD

1. El proyecto DEBE compilar con `mvn clean package` sin errores.
2. Todos los @Service y @Component deben estar correctamente anotados para 
   que Spring los inyecte.
3. Los UUIDs se generan con `UUID.randomUUID()`.
4. Las fechas en formato ISO 8601: `LocalDateTime.now().toString()`.
5. No uses base de datos, JPA, ni Hibernate.
6. Agrega un `@RestControllerAdvice` global para manejar excepciones y retornar 
   JSON con campo "error" y "mensaje".
7. Incluye en DataStore 2 pacientes de prueba precargados con historial clínico, 
   una prescripción y un examen cada uno, para facilitar las pruebas del frontend.

---

## ENTREGABLE FINAL

Al terminar, muestra:
1. La estructura de archivos creada.
2. El comando para ejecutar: `mvn spring-boot:run`
3. Un resumen de los 2 pacientes de prueba precargados (id, nombre, documento) 
   para usar en pruebas.
4. Ejemplo de curl para probar el endpoint de historia clínica con uno de los 
   pacientes precargados.