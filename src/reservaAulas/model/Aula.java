package reservaAulas.model;

import reservaAulas.util.AulaException;
import reservaAulas.util.Utilidades;

public class Aula {
	private String codigo;
	private String nombre;
	private int capacidad;
	private TipoAula tipo;
	private boolean tieneProyector;
	private String ubicacion;
	
	public Aula(String codigo, String nombre, int capacidad, TipoAula tipo, boolean tieneProyector, String ubicacion)
		   throws AulaException {
		validarDatos(codigo, nombre, capacidad, ubicacion);
		this.codigo = codigo;
		this.nombre = nombre;
		this.capacidad = capacidad;
		this.tipo = tipo;
		this.tieneProyector = tieneProyector;
		this.ubicacion = ubicacion;
		
	}
	
	public void validarDatos(String codigo, String nombre, int capacidad, String ubicacion) throws AulaException {
		if (!Utilidades.validarCodigoAula(codigo)) {
			throw new AulaException ("Codigo de aula invalido. Debe tener el formato AAA999.");
		}
		if (Utilidades.validarTextoVacio(nombre)) {
			throw new AulaException ("El nombre del aula no puede estar vacio.");
		}
		if (!Utilidades.validarCapacidad(capacidad)) {
			throw new AulaException ("La capacidad del aula debe ser entre 1 y 500");
		}
		
		if(Utilidades.validarTextoVacio(ubicacion)) {
			throw new AulaException ("La ubicacion del aula no puede estar vacia.");
		}
	}
	
	public String getCodigo() {return codigo;}
	public String getNombre() {return nombre;}
	public void setNombre(String nombre) {this.nombre = nombre;}
	public int getCapacidad() {return capacidad;}
	public void setCapacidad(int capacidad) {this.capacidad = capacidad;}
	public TipoAula getTipo() {return tipo;}
	public void setTipo(TipoAula tipo) {this.tipo = tipo;}
	public boolean isTieneProyector() {return tieneProyector;}
	public void setTieneProyector(boolean tieneProyector) {this.tieneProyector = tieneProyector;}
	public String getUbicacion() {return ubicacion;}
	public void setUbicacion(String ubicacion) {this.ubicacion = ubicacion;}
	
	public String toCSV() {
		return String.format("%s,%s,%d,%s,%b,%s", codigo, nombre, capacidad, tipo.name(), tieneProyector, ubicacion);
	}
	
	public static Aula fromCSV(String linea) throws AulaException{
		String [] datos = linea.split(",");
		if (datos.length !=6) {
			throw new AulaException ("Formato de linea invaido");
		}
		return new Aula(
				datos[0],
				datos[1],
				Integer.parseInt(datos[2]),
				TipoAula.valueOf(datos[3]),
				Boolean.parseBoolean(datos[4]),
				datos[5]
				);
	}
	
	@Override
	public String toString() {
		return String.format("[%s] %s - %s | Capacidad: %d | Proyección: %s | %s", codigo, nombre, tipo.getDescripcion(), capacidad,
				tieneProyector ? "Sí" : "No", ubicacion);
	}
	
}
