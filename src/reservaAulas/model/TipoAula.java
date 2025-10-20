package reservaAulas.model;

public enum TipoAula {
	TEORICA("Teorica"),
	PRACTICA("Practica"),
	AUDITORIO("Auditorio");
	
	private String descripcion;
	
	TipoAula(String descripcion) {
		this.descripcion = descripcion;
	}
	
	public String getDescripcion() {
		return descripcion;
	}
}	
