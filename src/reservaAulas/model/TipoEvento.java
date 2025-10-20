package reservaAulas.model;

public enum TipoEvento {
	CONFERENCIA("Conferencia"),
	TALLER("Taller"),
	REUNION("Reunion");
	
	private String descripcion;
	
	TipoEvento(String descripcion){
		this.descripcion = descripcion;
	}
	
	public String getDescripcion() {
		return descripcion;
	}
}
