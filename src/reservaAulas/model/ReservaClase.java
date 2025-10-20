package reservaAulas.model;

import reservaAulas.util.ReservaException;
import reservaAulas.util.Utilidades;
import java.time.LocalDate;
import java.time.LocalTime;

public class ReservaClase extends Reserva {
	private String materia;
	private String grupo;
	private int numeroEstudiantes;

	public ReservaClase(String id, Aula aula, LocalDate fecha, LocalTime horaInicio, LocalTime horaFin,
					   String responsable, String materia, String grupo, int numeroEstudiantes ) throws ReservaException {
		super(id, aula, fecha, horaInicio, horaFin, responsable);
		validarDatosClase(materia, grupo, numeroEstudiantes);
		this.materia = materia;
		this.grupo = grupo;
		this.numeroEstudiantes = numeroEstudiantes;
		
	}

	private void validarDatosClase(String materia, String grupo, int numeroEstudiantes) throws ReservaException {
		if (Utilidades.validarTextoVacio(materia)) {
            throw new ReservaException("El nombre de la materia no puede estar vacío.");
        }
        if (Utilidades.validarTextoVacio(grupo)) {
            throw new ReservaException("El grupo no puede estar vacío.");
        }
        if (numeroEstudiantes <= 0) {
            throw new ReservaException("El número de estudiantes debe ser mayor a 0.");
        }
	}

    @Override
    public boolean validar() throws ReservaException {
    	if (numeroEstudiantes > aula.getCapacidad()) {
    					throw new ReservaException("El número de estudiantes excede la capacidad del aula.");
		}
    	if (calcularDuracionMinutos() < 45) {
            throw new ReservaException("Una clase debe durar al menos 45 minutos.");
        }
        if (calcularDuracionMinutos() > 180) {
            throw new ReservaException("Una clase no puede durar más de 3 horas.");
        }
        return true;
    }
    
    @Override
    public String getTipoReserva() {
        return "CLASE";
    }
    
    @Override
    public String toCSV() {
        return String.format("CLASE,%s,%s,%s,%s,%s,%s,%s,%s,%d,%s",
            id, aula.getCodigo(), Utilidades.formatearFecha(fecha),
            Utilidades.formatearHora(horaInicio), Utilidades.formatearHora(horaFin),
            responsable, estado.name(), materia, numeroEstudiantes, grupo);
    }
    
    public String getMateria() { return materia; }
    public void setMateria(String materia) { this.materia = materia; }
    public String getGrupo() { return grupo; }
    public void setGrupo(String grupo) { this.grupo = grupo; }
    public int getNumeroEstudiantes() { return numeroEstudiantes; }
    public void setNumeroEstudiantes(int numeroEstudiantes) { 
        this.numeroEstudiantes = numeroEstudiantes; 
    }
    
    @Override
    public String toString() {
        return super.toString() + String.format(" | Materia: %s | Grupo: %s | Estudiantes: %d",
            materia, grupo, numeroEstudiantes);
    }
}
