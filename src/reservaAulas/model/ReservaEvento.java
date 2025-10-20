package reservaAulas.model;

import reservaAulas.util.ReservaException;
import reservaAulas.util.Utilidades;
import java.time.LocalDate;
import java.time.LocalTime;

public class ReservaEvento extends Reserva {
	private String nombreEvento;
	private TipoEvento tipoEvento;
	private int asistentesEsperados;
	private boolean requiereEquipoAdicional;
	
	public ReservaEvento(String id, Aula aula, LocalDate fecha, LocalTime horaInicio, LocalTime horaFin, String responsable, 
			String nombreEvento, TipoEvento tipoEvento, int asistentesEsperados, boolean requiereEquipoAdicional) throws ReservaException {
		super(id, aula, fecha, horaInicio, horaFin, responsable);
		validarDatosEvento(nombreEvento, asistentesEsperados);
		this.nombreEvento = nombreEvento;
		this.tipoEvento = tipoEvento;
		this.asistentesEsperados = asistentesEsperados;
		this.requiereEquipoAdicional = requiereEquipoAdicional;
	}
	
	private void validarDatosEvento(String nombreEvento, int asistentesEsperados) 
            throws ReservaException {
        if (Utilidades.validarTextoVacio(nombreEvento)) {
            throw new ReservaException("El nombre del evento no puede estar vacío.");
        }
        if (asistentesEsperados <= 0) {
            throw new ReservaException("El número de asistentes debe ser mayor a 0.");
        }
    }
	
    @Override
    public boolean validar() throws ReservaException {
        if (asistentesEsperados > aula.getCapacidad()) {
            throw new ReservaException("Los asistentes esperados exceden la capacidad del aula.");
        }
        if (tipoEvento == TipoEvento.CONFERENCIA && aula.getTipo() != TipoAula.AUDITORIO) {
            throw new ReservaException("Las conferencias deben realizarse en auditorios.");
        }
        if (requiereEquipoAdicional && !aula.isTieneProyector()) {
            throw new ReservaException("El aula no cuenta con equipo de proyección requerido.");
        }
        if (calcularDuracionMinutos() > 480) {
            throw new ReservaException("Un evento no puede durar más de 8 horas.");
        }
        return true;
    }
    
    @Override
    public String getTipoReserva() {
        return "EVENTO";
    }
    
    @Override
    public String toCSV() {
        return String.format("EVENTO,%s,%s,%s,%s,%s,%s,%s,%s,%s,%d,%b",
            id, aula.getCodigo(), Utilidades.formatearFecha(fecha),
            Utilidades.formatearHora(horaInicio), Utilidades.formatearHora(horaFin),
            responsable, estado.name(), nombreEvento, tipoEvento.name(),
            asistentesEsperados, requiereEquipoAdicional);
    }
    
    public String getNombreEvento() { return nombreEvento; }
    public void setNombreEvento(String nombreEvento) { this.nombreEvento = nombreEvento; }
    public TipoEvento getTipoEvento() { return tipoEvento; }
    public void setTipoEvento(TipoEvento tipoEvento) { this.tipoEvento = tipoEvento; }
    public int getAsistentesEsperados() { return asistentesEsperados; }
    public void setAsistentesEsperados(int asistentesEsperados) { 
        this.asistentesEsperados = asistentesEsperados; 
    }
    public boolean isRequiereEquipoAdicional() { return requiereEquipoAdicional; }
    public void setRequiereEquipoAdicional(boolean requiereEquipoAdicional) { 
        this.requiereEquipoAdicional = requiereEquipoAdicional; 
    }
    
    @Override
    public String toString() {
        return super.toString() + String.format(" | Evento: %s | Tipo: %s | Asistentes: %d | Equipo adicional: %s",
            nombreEvento, tipoEvento.getDescripcion(), asistentesEsperados, 
            requiereEquipoAdicional ? "Sí" : "No");
    }
}
