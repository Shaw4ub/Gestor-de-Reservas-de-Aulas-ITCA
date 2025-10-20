package reservaAulas.model;

import reservaAulas.util.ReservaException;
import reservaAulas.util.Validable;
import reservaAulas.util.Utilidades;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.temporal.ChronoUnit;

public abstract class Reserva implements Validable {
	protected String id;
	protected Aula aula;
	protected LocalDate fecha;
	protected LocalTime horaInicio;
	protected LocalTime horaFin;
	protected String responsable;
	protected EstadoReserva estado;
	
	public Reserva(String id, Aula aula, LocalDate fecha, LocalTime horaInicio, LocalTime horaFin, String responsable) throws ReservaException {
		validarDatosBasicos(id, aula, fecha, horaInicio, horaFin, responsable);
		this.id = id;
		this.aula = aula;
		this.fecha = fecha;
		this.horaInicio = horaInicio;
		this.horaFin = horaFin;
		this.responsable = responsable;
		this.estado = EstadoReserva.ACTIVA;
	}
	
	private void validarDatosBasicos(String id, Aula aula, LocalDate fecha, LocalTime horaInicio, LocalTime horaFin, String responsable) throws ReservaException{
		if (Utilidades.validarTextoVacio(id)) {
            throw new ReservaException("El ID de reserva no puede estar vacío.");
        }
        if (aula == null) {
            throw new ReservaException("Debe especificar un aula válida.");
        }
        if (fecha == null || fecha.isBefore(LocalDate.now())) {
            throw new ReservaException("La fecha debe ser hoy o posterior.");
        }
        if (horaInicio == null || horaFin == null) {
            throw new ReservaException("Las horas de inicio y fin son obligatorias.");
        }
        if (!horaFin.isAfter(horaInicio)) {
            throw new ReservaException("La hora de fin debe ser posterior a la hora de inicio.");
        }
        if (Utilidades.validarTextoVacio(responsable)) {
            throw new ReservaException("El nombre del responsable no puede estar vacío.");
        }
	}
	
	public long calcularDuracionMinutos() {
		return ChronoUnit.MINUTES.between(horaInicio, horaFin);
	}
	
	public long calcularDuracionHoras() {
		return ChronoUnit.HOURS.between(horaInicio, horaFin);
	}
	
	public void cancelar() {
		this.estado = EstadoReserva.CANCELADA;
	}
	
	public void marcarComoCompletada() {
		if (fecha.isBefore(LocalDate.now())){
		this.estado = EstadoReserva.COMPLETADA;
		}
	}
	
	
	public abstract String getTipoReserva();
	public abstract String toCSV();
	
	public String getId() { return id; }
    public Aula getAula() { return aula; }
    public void setAula(Aula aula) { this.aula = aula; }
    public LocalDate getFecha() { return fecha; }
    public void setFecha(LocalDate fecha) { this.fecha = fecha; }
    public LocalTime getHoraInicio() { return horaInicio; }
    public void setHoraInicio(LocalTime horaInicio) { this.horaInicio = horaInicio; }
    public LocalTime getHoraFin() { return horaFin; }
    public void setHoraFin(LocalTime horaFin) { this.horaFin = horaFin; }
    public String getResponsable() { return responsable; }
    public void setResponsable(String responsable) { this.responsable = responsable; }
    public EstadoReserva getEstado() { return estado; }
    public void setEstado(EstadoReserva estado) { this.estado = estado; }
    
    @Override
    public String toString() {
        return String.format("[%s] %s - %s | %s | %s-%s | %s | Estado: %s",
            id, getTipoReserva(), aula.getCodigo(), 
            Utilidades.formatearFecha(fecha),
            Utilidades.formatearHora(horaInicio),
            Utilidades.formatearHora(horaFin),
            responsable, estado.getDescripcion());
    }
	

}
