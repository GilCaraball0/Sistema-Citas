package citas;

import java.util.Scanner;

public class Main {
    public static void main(String[] args) {

        SistemaCitas sistema = new SistemaCitas();
        sistema.load();

        Scanner scanner = new Scanner(System.in);

        // ============================
        // LOGIN DE ADMINISTRADOR
        // ============================
        boolean acceso = false;
        while (!acceso) {
            acceso = sistema.login(scanner);
            if (!acceso) {
                System.out.println("Intenta nuevamente.\n");
            }
        }

        // ============================
        // MENÚ PRINCIPAL
        // ============================
        int opcion = 0;

        do {
            System.out.println("\n--- SISTEMA DE CITAS ---");
            System.out.println("1. Dar de alta doctor");
            System.out.println("2. Dar de alta paciente");
            System.out.println("3. Crear cita");
            System.out.println("4. Listar citas");
            System.out.println("5. Eliminar cita");
            System.out.println("6. Guardar y salir");
            System.out.print("Selecciona una opción: ");

            try {
                opcion = Integer.parseInt(scanner.nextLine());
            } catch (Exception e) {
                System.out.println("Ingresa un número válido.");
                continue;
            }

            switch (opcion) {
                case 1:
                    sistema.altaDoctor(scanner);
                    break;

                case 2:
                    sistema.altaPaciente(scanner);
                    break;

                case 3:
                    sistema.crearCita(scanner);
                    break;

                case 4:
                    sistema.listarCitas();
                    break;

                case 5:
                    sistema.eliminarCitaPorId(scanner);
                    break;

                case 6:
                    sistema.save();
                    System.out.println("Datos guardados. Saliendo...");
                    break;

                default:
                    System.out.println("Opción no válida.");
            }

        } while (opcion != 6);

        scanner.close();
    }
}
