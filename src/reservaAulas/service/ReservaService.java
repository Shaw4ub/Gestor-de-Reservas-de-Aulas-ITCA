package reservaAulas.service;

import reservaAulas.model.*;
import reservaAulas.util.ReservaException;
import reservaAulas.util.Utilidades;
import java.io.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.*;
import java.util.stream.Collectors;

public class ReservaService {
	private List<Reserva> reservas;
	private AulaService aulaService;
	private static final String ARCHIVO_RESERVA = "reservas.csv";
	
	public ReservaService(AulaService aulaService) {
		this.reservas = new ArrayList<>();
		this.aulaService = aulaService;
		cargarReservas();
	}
	
	public void registrarReserva(Reserva reserva) throws ReservaException {
		if (buscarPorId(reserva.getId()) != null) {
			throw new ReservaException("Ya existe una reserva con ese ID: " + reserva.getId());
		}
		
		reserva.validar();
		
		reservas.add(reserva);
		guardarReservas();
	}
	
	private boolean existeConflictoHorario(Reserva nuevaReserva) {
		return reservas.stream()
	            .filter(r -> r.getEstado() == EstadoReserva.ACTIVA)
	            .filter(r -> r.getAula().getCodigo().equals(nuevaReserva.getAula().getCodigo()))
	            .filter(r -> r.getFecha().equals(nuevaReserva.getFecha()))
	            .anyMatch(r -> hayConflictoHorario(r, nuevaReserva));
	}
	
	private boolean hayConflictoHorario(Reserva r1, Reserva r2) {
        return !(r2.getHoraFin().isBefore(r1.getHoraInicio()) || 
                 r2.getHoraInicio().isAfter(r1.getHoraFin()));
    }
	
	public Reserva buscarPorId(String id) {
        return reservas.stream()
            .filter(r -> r.getId().equalsIgnoreCase(id))
            .findFirst()
            .orElse(null);
    }
    
    public List<Reserva> listarTodas() {
        return new ArrayList<>(reservas);
    }
    
    public List<Reserva> buscarPorResponsable(String textoResponsable) {
        String textoBusqueda = textoResponsable.toLowerCase();
        return reservas.stream()
            .filter(r -> r.getResponsable().toLowerCase().contains(textoBusqueda))
            .collect(Collectors.toList());
    }
    
    public List<Reserva> filtrarPorFecha(LocalDate fecha) {
        return reservas.stream()
            .filter(r -> r.getFecha().equals(fecha))
            .collect(Collectors.toList());
    }
    
    public List<Reserva> filtrarPorAula(String codigoAula) {
        return reservas.stream()
            .filter(r -> r.getAula().getCodigo().equalsIgnoreCase(codigoAula))
            .collect(Collectors.toList());
    }
    
    public List<Reserva> filtrarPorEstado(EstadoReserva estado) {
        return reservas.stream()
            .filter(r -> r.getEstado() == estado)
            .collect(Collectors.toList());
    }
    
    public void modificarReserva(String id, LocalDate nuevaFecha, LocalTime nuevaHoraInicio,
			LocalTime nuevaHoraFin) throws ReservaException {
		Reserva reserva = buscarPorId(id);
		if (reserva == null) {
			throw new ReservaException("No se encontró la reserva con ID: " + id);
		}

		if (reserva.getEstado() != EstadoReserva.ACTIVA) {
			throw new ReservaException("Solo se pueden modificar reservas activas.");
		}

		LocalDate fechaOriginal = reserva.getFecha();
		LocalTime horaInicioOriginal = reserva.getHoraInicio();
		LocalTime horaFinOriginal = reserva.getHoraFin();

		reserva.setFecha(nuevaFecha);
		reserva.setHoraInicio(nuevaHoraInicio);
		reserva.setHoraFin(nuevaHoraFin);

		try {
			reserva.validar();
			if (existeConflictoHorario(reserva)) {
				reserva.setFecha(fechaOriginal);
				reserva.setHoraInicio(horaInicioOriginal);
				reserva.setHoraFin(horaFinOriginal);
				throw new ReservaException("Existe un conflicto de horario con la nueva fecha/hora.");
			}
			guardarReservas();
		} catch (ReservaException e) {
			reserva.setFecha(fechaOriginal);
			reserva.setHoraInicio(horaInicioOriginal);
			reserva.setHoraFin(horaFinOriginal);
			throw e;
		}
    }
    
    public void cancelarReserva(String id) throws ReservaException {
        Reserva reserva = buscarPorId(id);
        if (reserva == null) {
            throw new ReservaException("No se encontró la reserva con ID: " + id);
        }
        
        if (reserva.getEstado() == EstadoReserva.CANCELADA) {
            throw new ReservaException("La reserva ya está cancelada.");
        }
        
        reserva.cancelar();
        guardarReservas();
        
    }
    
    public void actualizarEstadosCompletos() {
        reservas.stream()
            .filter(r -> r.getEstado() == EstadoReserva.ACTIVA)
            .filter(r -> r.getFecha().isBefore(LocalDate.now()))
            .forEach(Reserva::marcarComoCompletada);
        guardarReservas();
    }
    
    public Map<String, Double> calcularHorasPorAula() {
        return reservas.stream()
            .filter(r -> r.getEstado() == EstadoReserva.ACTIVA || r.getEstado() == EstadoReserva.COMPLETADA)
            .collect(Collectors.groupingBy(
                r -> r.getAula().getCodigo(),
                Collectors.summingDouble(Reserva::calcularDuracionHoras)
            ));
    }
    
    public List<Map.Entry<String, Double>> obtenerTop3AulasConMasHoras() {
        return calcularHorasPorAula().entrySet().stream()
            .sorted(Map.Entry.<String, Double>comparingByValue().reversed())
            .limit(3)
            .collect(Collectors.toList());
    }
    
    public Map<TipoAula, Long> obtenerOcupacionPorTipoAula() {
        return reservas.stream()
            .filter(r -> r.getEstado() == EstadoReserva.ACTIVA || r.getEstado() == EstadoReserva.COMPLETADA)
            .collect(Collectors.groupingBy(
                r -> r.getAula().getTipo(),
                Collectors.counting()
            ));
    }
    
    public Map<String, Long> obtenerDistribucionPorTipoReserva() {
        return reservas.stream()
            .filter(r -> r.getEstado() == EstadoReserva.ACTIVA || r.getEstado() == EstadoReserva.COMPLETADA)
            .collect(Collectors.groupingBy(
                Reserva::getTipoReserva,
                Collectors.counting()
            ));
    }
    
    public List<Reserva> ordenarReservas(List<Reserva> lista, String criterio, boolean ascendente) {
        Comparator<Reserva> comparador = null;
        
        switch (criterio.toLowerCase()) {
            case "fecha":
                comparador = Comparator.comparing(Reserva::getFecha)
                    .thenComparing(Reserva::getHoraInicio);
                break;
            case "aula":
                comparador = Comparator.comparing(r -> r.getAula().getCodigo());
                break;
            case "responsable":
                comparador = Comparator.comparing(Reserva::getResponsable);
                break;
            case "duracion":
                comparador = Comparator.comparing(Reserva::calcularDuracionHoras);
                break;
            default:
                comparador = Comparator.comparing(Reserva::getId);
        }
        
        if (!ascendente) {
            comparador = comparador.reversed();
        }
        
        return lista.stream()
            .sorted(comparador)
            .collect(Collectors.toList());
    }
    
    
    private void cargarReservas() {
        File archivo = new File(ARCHIVO_RESERVA);
        if (!archivo.exists()) {
            return;
        }
        
        try (BufferedReader br = new BufferedReader(new FileReader(archivo))) {
            String linea;
            while ((linea = br.readLine()) != null) {
                try {
                    Reserva reserva = parsearReservaCSV(linea);
                    if (reserva != null) {
                        reservas.add(reserva);
                    }
                } catch (Exception e) {
                    System.err.println("Error al cargar reserva: " + e.getMessage());
                }
            }
        } catch (IOException e) {
            System.err.println("Error al leer archivo de reservas: " + e.getMessage());
        }
    }
    
    private Reserva parsearReservaCSV(String linea) throws ReservaException {
        String[] datos = linea.split(",");
        if (datos.length < 8) return null;
        
        String tipo = datos[0];
        String id = datos[1];
        Aula aula = aulaService.buscarPorCodigo(datos[2]);
        if (aula == null) return null;
        
        LocalDate fecha = Utilidades.pasearFecha(datos[3]);
        LocalTime horaInicio = Utilidades.pasearHora(datos[4]);
        LocalTime horaFin = Utilidades.pasearHora(datos[5]);
        String responsable = datos[6];
        EstadoReserva estado = EstadoReserva.valueOf(datos[7]);
        
        Reserva reserva = null;
        
        switch (tipo) {
            case "CLASE":
                if (datos.length >= 10) {
                    reserva = new ReservaClase(id, aula, fecha, horaInicio, horaFin,
                        responsable, datos[8], datos[10], Integer.parseInt(datos[9]));
                }
                break;
            case "EVENTO":
                if (datos.length >= 11) {
                    reserva = new ReservaEvento(id, aula, fecha, horaInicio, horaFin,
                        responsable, datos[8], TipoEvento.valueOf(datos[9]),
                        Integer.parseInt(datos[10]), Boolean.parseBoolean(datos[11]));
                }
                break;
            case "PRACTICA":
                if (datos.length >= 11) {
                    reserva = new ReservaPractica(id, aula, fecha, horaInicio, horaFin,
                        responsable, datos[8], datos[9], Integer.parseInt(datos[10]),
                        Boolean.parseBoolean(datos[11]));
                }
                break;
        }
        
        if (reserva != null) {
            reserva.setEstado(estado);
        }
        
        return reserva;
    }
    
    private void guardarReservas() {
        try (PrintWriter pw = new PrintWriter(new FileWriter(ARCHIVO_RESERVA))) {
            for (Reserva reserva : reservas) {
                pw.println(reserva.toCSV());
            }
        } catch (IOException e) {
            System.err.println("Error al guardar reservas: " + e.getMessage());
        }
    }
}
