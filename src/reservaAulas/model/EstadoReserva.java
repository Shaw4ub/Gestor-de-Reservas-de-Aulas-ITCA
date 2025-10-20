package reservaAulas.model;

public enum EstadoReserva {
	ACTIVA("Activa"),
	CANCELADA("Cancelada"),
	COMPLETADA("Completada");
	
	private String descripcion;
	
	EstadoReserva(String descripcion) {
		this.descripcion = descripcion;
	}
	
	public String getDescripcion() {
		return descripcion;
	}
}
