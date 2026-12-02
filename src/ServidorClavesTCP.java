import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class ServidorClavesTCP {

    private static final int PUERTO = 5100;
    private static final String MAYUSCULAS = "ABCDEFGHIJKLMNOPQRSTUVWXYZ";
    private static final String MINUSCULAS = "abcdefghijklmnopqrstuvwxyz";
    private static final String DIGITOS = "0123456789";
    private static final String SIMBOLOS = "!@#$%^&*()-_=+[]{}|;:,.<>?/";
    private static final String TODOS_CARACTERES = MAYUSCULAS + MINUSCULAS + DIGITOS + SIMBOLOS;
    private static final SecureRandom random = new SecureRandom();

    public static void main(String[] args) {
        try (ServerSocket serverSocket = new ServerSocket(PUERTO)) {
            System.out.println("ServidorClavesTCP escuchando en el puerto " + PUERTO + "...");

            while (true) {
                try (Socket clientSocket = serverSocket.accept();
                     BufferedReader in = new BufferedReader(new InputStreamReader(clientSocket.getInputStream()));
                     PrintWriter out = new PrintWriter(clientSocket.getOutputStream(), true)) {

                    System.out.println("Cliente conectado desde " + clientSocket.getInetAddress().getHostAddress());

                    String linea;
                    while ((linea = in.readLine()) != null) {
                        if (linea.equals("FIN")) {
                            out.println("ADIOS");
                            break;
                        }

                        String respuesta = procesarComando(linea);
                        out.println(respuesta);
                    }
                } catch (IOException e) {
                    System.err.println("Error en la comunicación con el cliente: " + e.getMessage());
                }
            }
        } catch (IOException e) {
            System.err.println("Error al iniciar el servidor en el puerto " + PUERTO + ": " + e.getMessage());
        }
    }

    private static String procesarComando(String linea) {
        // Dividimos solo en 2 partes para permitir contraseñas con espacios (ej: "Pepito! 123?456")
        String[] partes = linea.split(" ", 2);
        String comando = partes[0];

        if (comando.equals("EVALUAR")) {
            String password = (partes.length > 1) ? partes[1] : "";
            return evaluarPassword(password);
        } else if (comando.equals("GENERAR")) {
            if (partes.length < 2) {
                return "ERROR_PARAMETRO";
            }
            try {
                int longitud = Integer.parseInt(partes[1].trim());
                if (longitud < 8 || longitud > 32) {
                    return "ERROR_PARAMETRO";
                }
                return generarPassword(longitud);
            } catch (NumberFormatException e) {
                return "ERROR_PARAMETRO";
            }
        } else {
            return "COMANDO_DESCONOCIDO";
        }
    }

    private static String evaluarPassword(String password) {
        if (password.length() < 6) {
            return "DEBIL";
        }

        boolean tieneMayus = false;
        boolean tieneMinus = false;
        boolean tieneDigito = false;
        boolean tieneSimbolo = false;

        for (char c : password.toCharArray()) {
            if (Character.isUpperCase(c)) {
                tieneMayus = true;
            } else if (Character.isLowerCase(c)) {
                tieneMinus = true;
            } else if (Character.isDigit(c)) {
                tieneDigito = true;
            } else {
                // Cualquier carácter que no sea letra ni dígito cuenta como símbolo especial
                tieneSimbolo = true;
            }
        }

        if (password.length() >= 8 && tieneMayus && tieneMinus && tieneDigito && tieneSimbolo) {
            return "FUERTE";
        }

        return "MEDIA";
    }

    private static String generarPassword(int longitud) {
        List<Character> caracteres = new ArrayList<>();

        // Garantizamos al menos uno de cada tipo requerido para que siempre sea FUERTE
        caracteres.add(MAYUSCULAS.charAt(random.nextInt(MAYUSCULAS.length())));
        caracteres.add(MINUSCULAS.charAt(random.nextInt(MINUSCULAS.length())));
        caracteres.add(DIGITOS.charAt(random.nextInt(DIGITOS.length())));
        caracteres.add(SIMBOLOS.charAt(random.nextInt(SIMBOLOS.length())));

        // Rellenamos el resto hasta alcanzar la longitud solicitada
        for (int i = 4; i < longitud; i++) {
            caracteres.add(TODOS_CARACTERES.charAt(random.nextInt(TODOS_CARACTERES.length())));
        }

        // Mezclamos para que los 4 primeros no sigan siempre el mismo patrón
        Collections.shuffle(caracteres, random);

        StringBuilder sb = new StringBuilder();
        for (char c : caracteres) {
            sb.append(c);
        }

        return sb.toString();
    }
}