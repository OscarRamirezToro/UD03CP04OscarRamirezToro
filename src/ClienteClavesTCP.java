import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.util.Scanner;

public class ClienteClavesTCP {

    private static final String HOST = "127.0.0.1";
    private static final int PUERTO = 5100;

    public static void main(String[] args) {
        try (Socket socket = new Socket(HOST, PUERTO);
             BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
             PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
             Scanner scanner = new Scanner(System.in)) {

            System.out.println("Conectado al servicio de contraseñas.");

            boolean salir = false;
            while (!salir) {
                System.out.println();
                System.out.println("1. Evaluar contraseña");
                System.out.println("2. Generar contraseña");
                System.out.println("3. Salir");
                System.out.print("Elige una opción: ");
                String opcion = scanner.nextLine();

                switch (opcion) {
                    case "1":
                        System.out.print("Introduce la contraseña a evaluar: ");
                        String password = scanner.nextLine();
                        out.println("EVALUAR " + password);
                        String fortaleza = in.readLine();
                        System.out.println("Fortaleza: " + fortaleza);
                        break;

                    case "2":
                        System.out.print("Introduce la longitud (8-32): ");
                        String longitud = scanner.nextLine();
                        out.println("GENERAR " + longitud);
                        String respuesta = in.readLine();
                        System.out.println("Respuesta: " + respuesta);
                        break;

                    case "3":
                        out.println("FIN");
                        String despedida = in.readLine();
                        System.out.println("Servidor: " + despedida);
                        salir = true;
                        break;

                    default:
                        System.out.println("Opción no válida. Inténtalo de nuevo.");
                        break;
                }
            }

        } catch (IOException e) {
            System.err.println("No se pudo conectar con el servidor: " + e.getMessage());
        }
    }
}