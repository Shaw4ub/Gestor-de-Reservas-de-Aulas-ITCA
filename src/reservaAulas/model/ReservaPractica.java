package reservaAulas.model;

import reservaAulas.util.ReservaException;
import reservaAulas.util.Utilidades;
import java.time.LocalDate;
import java.time.LocalTime;

public class ReservaPractica extends Reserva {
	private String nombrePractica;
	private String asignaturaPractica;
	private int numeroGrupo;
	private boolean requiereEquipo;
	
	public ReservaPractica(String id, Aula aula, LocalDate fecha, LocalTime horaInicio, LocalTime horaFin, String responsable, 
			String nombrePractica, String asignaturaPractica, int numeroGrupo, boolean requiereEquipo) throws ReservaException {
		super(id, aula, fecha, horaInicio, horaFin, responsable);
		validarDatosPractica(nombrePractica, asignaturaPractica, numeroGrupo);
		this.nombrePractica = nombrePractica;
		this.asignaturaPractica = asignaturaPractica;
		this.numeroGrupo = numeroGrupo;
		this.requiereEquipo = requiereEquipo;
	}
	
	private void validarDatosPractica(String nombrePractica, String asignaturaPractica, int numeroGrupo) throws ReservaException {
		if (Utilidades.validarTextoVacio(nombrePractica)) {
			throw new ReservaException("El nombre de la práctica no puede estar vacío.");
		}
		if (Utilidades.validarTextoVacio(asignaturaPractica)) {
			throw new ReservaException("El nombre de la asignatura no puede estar vacío.");
		}
		if (numeroGrupo <= 0) {
			throw new ReservaException("El número de grupo debe ser mayor a 0.");
		}
	}
	
	@Override
	public boolean validar() throws ReservaException {
		if (calcularDuracionMinutos() < 30) {
			throw new ReservaException("Una práctica debe durar al menos 30 minutos.");
		}
		if (calcularDuracionMinutos() > 240) {
			throw new ReservaException("Una práctica no puede durar más de 4 horas.");
		}
		return true;
	}
	
	@Override
	public String getTipoReserva() {
		return "PRACTICA";
	}
	
	@Override
    public String toCSV() {
        return String.format("PRACTICA,%s,%s,%s,%s,%s,%s,%s,%s,%s,%d,%b",
            id, aula.getCodigo(), Utilidades.formatearFecha(fecha),
            Utilidades.formatearHora(horaInicio), Utilidades.formatearHora(horaFin),
            responsable, estado.name(), nombrePractica, asignaturaPractica,
            numeroGrupo, requiereEquipo);
    }
    
    public String getNombrePractica() { return nombrePractica; }
    public void setNombrePractica(String nombrePractica) { 
        this.nombrePractica = nombrePractica; 
    }
    public String getMateriaPractica() { return asignaturaPractica; }
    public void setMateriaPractica(String asignaturaPractica) { 
        this.asignaturaPractica = asignaturaPractica; 
    }
    public int getNumeroGrupo() { return numeroGrupo; }
    public void setNumeroGrupo(int numeroGrupo) { this.numeroGrupo = numeroGrupo; }
    public boolean isRequiereEquipoEspecializado() { return requiereEquipo; }
    public void setRequiereEquipoEspecializado(boolean requiereEquipoEspecializado) { 
        this.requiereEquipo = requiereEquipoEspecializado; 
    }
    
    @Override
    public String toString() {
        return super.toString() + String.format(" | Práctica: %s | Materia: %s | Grupo: %d | Equipo especializado: %s",
            nombrePractica, asignaturaPractica, numeroGrupo, 
            requiereEquipo ? "Sí" : "No");
    }
}
