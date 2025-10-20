package reservaAulas.service;

import reservaAulas.model.*;
import reservaAulas.util.AulaException;
import java.io.*;
import java.util.ArrayList;
import java.util.List;

public class AulaService {
	private List<Aula> aulas;
	private static final String ARCHIVOS_AULAS = "aulas.csv";
	
	public AulaService() {
		this.aulas = new ArrayList<>();
		cargarAulas();
	}
	
	public void registrarAula(Aula aula) throws AulaException {
		if (buscarPorCodigo(aula.getCodigo()) !=null) {
			throw new AulaException ("Ya existe un aula con ese codigo." + aula.getCodigo());
		}
		
		aulas.add(aula);
		guardarAulas();
	}
	
	public Aula buscarPorCodigo(String codigo) {
		return aulas.stream()
				.filter(a -> a.getCodigo().equalsIgnoreCase(codigo))
				.findFirst()
				.orElse(null);
	}
	
	public List<Aula> listarTodas() {
		return new ArrayList<>(aulas);
	}
	
	public List<Aula> listarPorTipo(TipoAula tipo){
		return aulas.stream()
				.filter(a -> a.getTipo() == tipo)
				.collect(java.util.stream.Collectors.toList());
	}
	
	public void modificarAula(String codigo, Aula aulaModificada) throws AulaException {
		Aula aula = buscarPorCodigo(codigo);
		if (aula == null) {
			throw new AulaException("No se encontró un aula con el código: " + codigo);
		}
		
		aula.setNombre(aulaModificada.getNombre());
		aula.setCapacidad(aulaModificada.getCapacidad());
		aula.setTipo(aulaModificada.getTipo());
		aula.setTieneProyector(aulaModificada.isTieneProyector());
		aula.setUbicacion(aulaModificada.getUbicacion());
		guardarAulas();
	}
	
	private void cargarAulas() {
        File archivo = new File(ARCHIVOS_AULAS);
        if (!archivo.exists()) {
            return;
        }
        
        try (BufferedReader br = new BufferedReader(new FileReader(archivo))) {
            String linea;
            while ((linea = br.readLine()) != null) {
                try {
                    aulas.add(Aula.fromCSV(linea));
                } catch (AulaException e) {
                    System.err.println("Error al cargar aula: " + e.getMessage());
                }
            }
        } catch (IOException e) {
            System.err.println("Error al leer archivo de aulas: " + e.getMessage());
        }
    }
    
    private void guardarAulas() {
        try (PrintWriter pw = new PrintWriter(new FileWriter(ARCHIVOS_AULAS))) {
            for (Aula aula : aulas) {
                pw.println(aula.toCSV());
            }
        } catch (IOException e) {
            System.err.println("Error al guardar aulas: " + e.getMessage());
        }
    }
	
	
}
