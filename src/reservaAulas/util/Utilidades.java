package reservaAulas.util;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

public class Utilidades {
	public static final DateTimeFormatter FORMATO_HORA = DateTimeFormatter.ofPattern("HH:mm");
	public static final DateTimeFormatter FORMATO_FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy");
	
	public static LocalDate pasearFecha(String fecha) throws DateTimeParseException {
		return LocalDate.parse(fecha, FORMATO_FECHA);
	}
	
	public static LocalTime pasearHora(String hora) throws DateTimeParseException {
		return LocalTime.parse(hora, FORMATO_HORA);
	}
	
	public static String formatearFecha(LocalDate fecha) {
		return fecha.format(FORMATO_FECHA);
	}
	
	public static String formatearHora(LocalTime hora) {
		return hora.format(FORMATO_HORA);
	}
	
	public static boolean validarTextoVacio(String texto) {
		return texto == null || texto.trim().isEmpty();
	}
	
	public static boolean validarCapacidad(int capacidad) {
		return capacidad > 0 && capacidad <= 500;
	}
	
	public static boolean validarCodigoAula(String codigo) {
		return codigo != null && codigo.matches("[A-Za-z]{3}\\d{3}");
	}
	
} 
