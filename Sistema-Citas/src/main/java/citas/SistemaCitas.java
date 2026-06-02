package citas;

import java.io.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class SistemaCitas {

    private List<Doctor> doctores = new ArrayList<>();
    private List<Paciente> pacientes = new ArrayList<>();
    private List<Cita> citas = new ArrayList<>();
    private List<Administrador> admins = new ArrayList<>();

    // RUTA CORRECTA A RESOURCES
    private final String RUTA_DB = "src/main/resources/db";
    private final String ARCH_DOCTORES = RUTA_DB + "/doctores.csv";
    private final String ARCH_PACIENTES = RUTA_DB + "/pacientes.csv";
    private final String ARCH_CITAS = RUTA_DB + "/citas.csv";
    private final String ARCH_ADMINS = RUTA_DB + "/admins.csv";

    public SistemaCitas() {
        crearCarpetaDbSiNoExiste();
        crearArchivosSiNoExisten();
    }

    private void crearCarpetaDbSiNoExiste() {
        File carpeta = new File(RUTA_DB);
        if (!carpeta.exists()) {
            carpeta.mkdirs();
        }
    }

    private void crearArchivosSiNoExisten() {
        crearArchivoSiNoExiste(ARCH_DOCTORES);
        crearArchivoSiNoExiste(ARCH_PACIENTES);
        crearArchivoSiNoExiste(ARCH_CITAS);
        crearArchivoSiNoExiste(ARCH_ADMINS);

        // Si admins.csv está vacío, crear un admin por defecto
        try (BufferedReader br = new BufferedReader(new FileReader(ARCH_ADMINS))) {
            if (br.readLine() == null) {
                try (PrintWriter pw = new PrintWriter(new FileWriter(ARCH_ADMINS, true))) {
                    pw.println("admin,1234");
                }
            }
        } catch (Exception e) {
            System.out.println("Error al inicializar admins: " + e.getMessage());
        }
    }

    private void crearArchivoSiNoExiste(String ruta) {
        try {
            File f = new File(ruta);
            if (!f.exists()) {
                f.createNewFile();
            }
        } catch (IOException e) {
            System.out.println("No se pudo crear el archivo: " + ruta);
        }
    }

    // ================== CARGA Y GUARDADO ==================

    public void load() {
        cargarDoctores();
        cargarPacientes();
        cargarAdmins();
        cargarCitas();
        System.out.println("Datos cargados correctamente.");
    }

    public void save() {
        guardarDoctores();
        guardarPacientes();
        guardarAdmins();
        guardarCitas();
        System.out.println("Datos guardados correctamente.");
    }

    private void cargarDoctores() {
        doctores.clear();
        try (BufferedReader br = new BufferedReader(new FileReader(ARCH_DOCTORES))) {
            String linea;
            while ((linea = br.readLine()) != null) {
                String[] p = linea.split(",");
                if (p.length == 3) {
                    doctores.add(new Doctor(p[0], p[1], p[2]));
                }
            }
        } catch (Exception e) {
            System.out.println("Error al cargar doctores.");
        }
    }

    private void cargarPacientes() {
        pacientes.clear();
        try (BufferedReader br = new BufferedReader(new FileReader(ARCH_PACIENTES))) {
            String linea;
            while ((linea = br.readLine()) != null) {
                String[] p = linea.split(",");
                if (p.length == 2) {
                    pacientes.add(new Paciente(p[0], p[1]));
                }
            }
        } catch (Exception e) {
            System.out.println("Error al cargar pacientes.");
        }
    }

    private void cargarAdmins() {
        admins.clear();
        try (BufferedReader br = new BufferedReader(new FileReader(ARCH_ADMINS))) {
            String linea;
            while ((linea = br.readLine()) != null) {
                String[] p = linea.split(",");
                if (p.length == 2) {
                    admins.add(new Administrador(p[0], p[1]));
                }
            }
        } catch (Exception e) {
            System.out.println("Error al cargar administradores.");
        }
    }

    private void cargarCitas() {
        citas.clear();
        try (BufferedReader br = new BufferedReader(new FileReader(ARCH_CITAS))) {
            String linea;
            while ((linea = br.readLine()) != null) {
                String[] p = linea.split(",");
                if (p.length == 6) {
                    String id = p[0];
                    String fecha = p[1];
                    String hora = p[2];
                    String motivo = p[3];
                    String idDoctor = p[4];
                    String idPaciente = p[5];

                    Doctor d = buscarDoctorPorId(idDoctor);
                    Paciente pa = buscarPacientePorId(idPaciente);

                    if (d != null && pa != null) {
                        citas.add(new Cita(id, fecha, hora, motivo, d, pa));
                    }
                }
            }
        } catch (Exception e) {
            System.out.println("Error al cargar citas.");
        }
    }

    private void guardarDoctores() {
        try (PrintWriter pw = new PrintWriter(new FileWriter(ARCH_DOCTORES))) {
            for (Doctor d : doctores) {
                pw.println(d.getId() + "," + d.getNombre() + "," + d.getEspecialidad());
            }
        } catch (Exception e) {
            System.out.println("Error al guardar doctores.");
        }
    }

    private void guardarPacientes() {
        try (PrintWriter pw = new PrintWriter(new FileWriter(ARCH_PACIENTES))) {
            for (Paciente p : pacientes) {
                pw.println(p.getId() + "," + p.getNombre());
            }
        } catch (Exception e) {
            System.out.println("Error al guardar pacientes.");
        }
    }

    private void guardarAdmins() {
        try (PrintWriter pw = new PrintWriter(new FileWriter(ARCH_ADMINS))) {
            for (Administrador a : admins) {
                pw.println(a.getUsuario() + "," + a.getPassword());
            }
        } catch (Exception e) {
            System.out.println("Error al guardar administradores.");
        }
    }

    private void guardarCitas() {
        try (PrintWriter pw = new PrintWriter(new FileWriter(ARCH_CITAS))) {
            for (Cita c : citas) {
                pw.println(
                        c.getId() + "," +
                                c.getFecha() + "," +
                                c.getHora() + "," +
                                c.getMotivo() + "," +
                                c.getDoctor().getId() + "," +
                                c.getPaciente().getId()
                );
            }
        } catch (Exception e) {
            System.out.println("Error al guardar citas.");
        }
    }

    // ================== LOGIN ==================

    public boolean login(Scanner scanner) {
        System.out.println("--- LOGIN ADMIN ---");
        System.out.print("Usuario: ");
        String user = scanner.nextLine();
        System.out.print("Contraseña: ");
        String pass = scanner.nextLine();

        for (Administrador a : admins) {
            if (a.getUsuario().equals(user) && a.getPassword().equals(pass)) {
                System.out.println("Acceso concedido.");
                return true;
            }
        }
        System.out.println("Credenciales incorrectas.");
        return false;
    }

    // ================== DOCTORES ==================

    public void altaDoctor(Scanner scanner) {
        System.out.print("ID del doctor: ");
        String id = scanner.nextLine();
        System.out.print("Nombre del doctor: ");
        String nombre = scanner.nextLine();
        System.out.print("Especialidad: ");
        String esp = scanner.nextLine();

        doctores.add(new Doctor(id, nombre, esp));
        System.out.println("Doctor registrado.");
    }

    public void listarDoctores() {
        System.out.println("--- DOCTORES ---");
        for (Doctor d : doctores) {
            System.out.println(d);
        }
    }

    private Doctor buscarDoctorPorId(String id) {
        for (Doctor d : doctores) {
            if (d.getId().equals(id)) return d;
        }
        return null;
    }

    // ================== PACIENTES ==================

    public void altaPaciente(Scanner scanner) {
        System.out.print("ID del paciente: ");
        String id = scanner.nextLine();
        System.out.print("Nombre del paciente: ");
        String nombre = scanner.nextLine();

        pacientes.add(new Paciente(id, nombre));
        System.out.println("Paciente registrado.");
    }

    public void listarPacientes() {
        System.out.println("--- PACIENTES ---");
        for (Paciente p : pacientes) {
            System.out.println(p);
        }
    }

    private Paciente buscarPacientePorId(String id) {
        for (Paciente p : pacientes) {
            if (p.getId().equals(id)) return p;
        }
        return null;
    }

    // ================== CITAS ==================

    private String generarIdCita() {
        return String.valueOf(citas.size() + 1);
    }

    public void crearCita(Scanner scanner) {
        if (doctores.isEmpty() || pacientes.isEmpty()) {
            System.out.println("Debe haber al menos un doctor y un paciente registrados.");
            return;
        }

        System.out.println("--- CREAR CITA ---");
        System.out.print("Fecha (YYYY-MM-DD): ");
        String fecha = scanner.nextLine();
        System.out.print("Hora (HH:MM): ");
        String hora = scanner.nextLine();
        System.out.print("Motivo: ");
        String motivo = scanner.nextLine();

        System.out.println("Seleccione doctor por ID:");
        listarDoctores();
        System.out.print("ID doctor: ");
        String idDoc = scanner.nextLine();
        Doctor d = buscarDoctorPorId(idDoc);
        if (d == null) {
            System.out.println("Doctor no encontrado.");
            return;
        }

        System.out.println("Seleccione paciente por ID:");
        listarPacientes();
        System.out.print("ID paciente: ");
        String idPac = scanner.nextLine();
        Paciente p = buscarPacientePorId(idPac);
        if (p == null) {
            System.out.println("Paciente no encontrado.");
            return;
        }

        String idCita = generarIdCita();
        Cita c = new Cita(idCita, fecha, hora, motivo, d, p);
        citas.add(c);
        System.out.println("Cita creada: " + c);
    }

    public void listarCitas() {
        System.out.println("--- CITAS ---");
        if (citas.isEmpty()) {
            System.out.println("No hay citas registradas.");
            return;
        }
        for (Cita c : citas) {
            System.out.println(c);
        }
    }

    public void eliminarCitaPorId(Scanner scanner) {
        System.out.print("ID de la cita a eliminar: ");
        String id = scanner.nextLine();

        Cita encontrada = null;
        for (Cita c : citas) {
            if (c.getId().equals(id)) {
                encontrada = c;
                break;
            }
        }

        if (encontrada != null) {
            citas.remove(encontrada);
            System.out.println("Cita eliminada.");
        } else {
            System.out.println("No se encontró la cita con ese ID.");
        }
    }
}
