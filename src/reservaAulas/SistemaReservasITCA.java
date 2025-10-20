package reservaAulas;

import reservaAulas.model.*;
import reservaAulas.service.*;
import reservaAulas.util.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Scanner;

public class SistemaReservasITCA {

	private static AulaService aulaService;
	private static ReservaService reservaService;
	private static ReporteService reporteService;
	private static Scanner scanner;

	public static void main(String[] args) {
		inicializarSistema();
		mostrarBienvenida();

		boolean salir = false;
		while (!salir) {
			try {
				mostrarMenuPrincipal();
				int opcion = leerEntero("Seleccione una opción: ");

				switch (opcion) {
				case 1:
					menuGestionAulas();
					break;
				case 2:
					menuGestionReservas();
					break;
				case 3:
					menuReportes();
					break;
				case 4:
					actualizarEstadosCompletos();
					break;
				case 0:
					salir = confirmarSalida();
					break;
				default:
					System.out.println("✗ Opción inválida. Intente nuevamente.");
				}
			} catch (Exception e) {
				System.out.println("✗ Error inesperado: " + e.getMessage());
				scanner.nextLine();
			}
		}

		cerrarSistema();
	}

	private static void inicializarSistema() {
		scanner = new Scanner(System.in);
		aulaService = new AulaService();
		reservaService = new ReservaService(aulaService);
		reporteService = new ReporteService(reservaService, aulaService);
	}

	private static void mostrarBienvenida() {
		System.out.println("\n╔════════════════════════════════════════════════════════════╗");
		System.out.println("║                                                            ║");
		System.out.println("║          SISTEMA DE GESTIÓN DE RESERVAS DE AULAS           ║");
		System.out.println("║                         ITCA                               ║");
		System.out.println("║                                                            ║");
		System.out.println("╚════════════════════════════════════════════════════════════╝\n");
	}

	private static void mostrarMenuPrincipal() {
		System.out.println("\n═══════════════════ MENÚ PRINCIPAL ═══════════════════");
		System.out.println("  1. Gestión de Aulas");
		System.out.println("  2. Gestión de Reservas");
		System.out.println("  3. Reportes y Estadísticas");
		System.out.println("  4. Actualizar Estados Históricos");
		System.out.println("  0. Salir");
		System.out.println("══════════════════════════════════════════════════════\n");
	}

	private static void menuGestionAulas() {
		boolean volver = false;
		while (!volver) {
			System.out.println("\n──────────── GESTIÓN DE AULAS ────────────");
			System.out.println("  1. Registrar nueva aula");
			System.out.println("  2. Listar todas las aulas");
			System.out.println("  3. Buscar aula por código");
			System.out.println("  4. Modificar aula");
			System.out.println("  5. Listar aulas por tipo");
			System.out.println("  0. Volver al menú principal");
			System.out.println("──────────────────────────────────────────\n");

			int opcion = leerEntero("Seleccione una opción: ");

			switch (opcion) {
			case 1:
				registrarAula();
				break;
			case 2:
				listarAulas();
				break;
			case 3:
				buscarAula();
				break;
			case 4:
				modificarAula();
				break;
			case 5:
				listarAulasPorTipo();
				break;
			case 0:
				volver = true;
				break;
			default:
				System.out.println("✗ Opción inválida.");
			}
		}
	}

	private static void registrarAula() {
		System.out.println("\n─── REGISTRO DE NUEVA AULA ───");

		try {
			String codigo = leerTexto("Código del aula (3-10 caracteres alfanuméricos): ").toUpperCase();
			String nombre = leerTexto("Nombre del aula: ");
			int capacidad = leerEntero("Capacidad (1-500): ");

			System.out.println("\nTipos de aula disponibles:");
			for (TipoAula tipo : TipoAula.values()) {
				System.out.println("  " + tipo.ordinal() + ". " + tipo.getDescripcion());
			}
			int tipoIndex = leerEntero("Seleccione tipo: ");
			TipoAula tipo = TipoAula.values()[tipoIndex];

			boolean equipoProyeccion = leerBooleano("¿Tiene equipo de proyección? (S/N): ");
			String ubicacion = leerTexto("Ubicación: ");

			Aula aula = new Aula(codigo, nombre, capacidad, tipo, equipoProyeccion, ubicacion);
			aulaService.registrarAula(aula);

			System.out.println("\n✓ Aula registrada exitosamente:");
			System.out.println(aula);

		} catch (AulaException e) {
			System.out.println("\n✗ Error: " + e.getMessage());
		} catch (Exception e) {
			System.out.println("\n✗ Error al registrar aula: " + e.getMessage());
		}
	}

	private static void listarAulas() {
		System.out.println("\n─── LISTADO DE AULAS ───");
		List<Aula> aulas = aulaService.listarTodas();

		if (aulas.isEmpty()) {
			System.out.println("No hay aulas registradas.");
		} else {
			System.out.println("Total de aulas: " + aulas.size() + "\n");
			for (Aula aula : aulas) {
				System.out.println(aula);
			}
		}
	}

	private static void buscarAula() {
		String codigo = leerTexto("\nCódigo del aula a buscar: ").toUpperCase();
		Aula aula = aulaService.buscarPorCodigo(codigo);

		if (aula != null) {
			System.out.println("\n✓ Aula encontrada:");
			System.out.println(aula);
		} else {
			System.out.println("\n✗ No se encontró aula con código: " + codigo);
		}
	}

	private static void modificarAula() {
		System.out.println("\n─── MODIFICAR AULA ───");
		String codigo = leerTexto("Código del aula a modificar: ").toUpperCase();

		Aula aulaExistente = aulaService.buscarPorCodigo(codigo);
		if (aulaExistente == null) {
			System.out.println("\n✗ No se encontró aula con código: " + codigo);
			return;
		}

		System.out.println("\nAula actual:");
		System.out.println(aulaExistente);
		System.out.println("\nIngrese los nuevos datos:");

		try {
			String nombre = leerTexto("Nuevo nombre: ");
			int capacidad = leerEntero("Nueva capacidad: ");

			System.out.println("\nTipos de aula:");
			for (TipoAula tipo : TipoAula.values()) {
				System.out.println("  " + tipo.ordinal() + ". " + tipo.getDescripcion());
			}
			int tipoIndex = leerEntero("Nuevo tipo: ");
			TipoAula tipo = TipoAula.values()[tipoIndex];

			boolean equipoProyeccion = leerBooleano("¿Tiene equipo de proyección? (S/N): ");
			String ubicacion = leerTexto("Nueva ubicación: ");

			Aula aulaModificada = new Aula(codigo, nombre, capacidad, tipo, equipoProyeccion, ubicacion);
			aulaService.modificarAula(codigo, aulaModificada);

			System.out.println("\n✓ Aula modificada exitosamente.");

		} catch (AulaException e) {
			System.out.println("\n✗ Error: " + e.getMessage());
		}
	}

	private static void listarAulasPorTipo() {
		System.out.println("\n─── LISTAR AULAS POR TIPO ───");
		System.out.println("\nTipos disponibles:");
		for (TipoAula tipo : TipoAula.values()) {
			System.out.println("  " + tipo.ordinal() + ". " + tipo.getDescripcion());
		}

		int tipoIndex = leerEntero("Seleccione tipo: ");
		TipoAula tipo = TipoAula.values()[tipoIndex];

		List<Aula> aulas = aulaService.listarPorTipo(tipo);

		System.out.println("\n─── Aulas tipo " + tipo.getDescripcion() + " ───");
		if (aulas.isEmpty()) {
			System.out.println("No hay aulas de este tipo.");
		} else {
			System.out.println("Total: " + aulas.size() + "\n");
			for (Aula aula : aulas) {
				System.out.println(aula);
			}
		}
	}

	private static void menuGestionReservas() {
		boolean volver = false;
		while (!volver) {
			System.out.println("\n──────────── GESTIÓN DE RESERVAS ────────────");
			System.out.println("  1. Registrar nueva reserva");
			System.out.println("  2. Listar todas las reservas");
			System.out.println("  3. Buscar reserva por ID");
			System.out.println("  4. Buscar reservas por responsable");
			System.out.println("  5. Filtrar reservas por fecha");
			System.out.println("  6. Filtrar reservas por aula");
			System.out.println("  7. Filtrar reservas por estado");
			System.out.println("  8. Modificar reserva");
			System.out.println("  9. Cancelar reserva");
			System.out.println(" 10. Exportar listado a archivo");
			System.out.println("  0. Volver al menú principal");
			System.out.println("─────────────────────────────────────────────\n");

			int opcion = leerEntero("Seleccione una opción: ");

			switch (opcion) {
			case 1:
				menuRegistroReserva();
				break;
			case 2:
				listarReservas();
				break;
			case 3:
				buscarReservaPorId();
				break;
			case 4:
				buscarReservasPorResponsable();
				break;
			case 5:
				filtrarReservasPorFecha();
				break;
			case 6:
				filtrarReservasPorAula();
				break;
			case 7:
				filtrarReservasPorEstado();
				break;
			case 8:
				modificarReserva();
				break;
			case 9:
				cancelarReserva();
				break;
			case 10:
				exportarListadoReservas();
				break;
			case 0:
				volver = true;
				break;
			default:
				System.out.println("✗ Opción inválida.");
			}
		}

	}

	private static void menuRegistroReserva() {
		System.out.println("\n─── TIPO DE RESERVA ───");
		System.out.println("  1. Reserva de Clase");
		System.out.println("  2. Reserva de Evento");
		System.out.println("  3. Reserva de Práctica");
		System.out.println("  0. Cancelar");

		int opcion = leerEntero("\nSeleccione tipo: ");

		switch (opcion) {
		case 1:
			registrarReservaClase();
			break;
		case 2:
			registrarReservaEvento();
			break;
		case 3:
			registrarReservaPractica();
			break;
		case 0:
			break;
		default:
			System.out.println("✗ Opción inválida.");
		}
	}

	private static void registrarReservaClase() {
		System.out.println("\n─── REGISTRO DE RESERVA DE CLASE ───");

		try {
			String id = leerTexto("ID de la reserva: ");
			String codigoAula = leerTexto("Código del aula: ").toUpperCase();

			Aula aula = aulaService.buscarPorCodigo(codigoAula);
			if (aula == null) {
				System.out.println("\n✗ Aula no encontrada.");
				return;
			}

			LocalDate fecha = leerFecha("Fecha (dd/MM/yyyy): ");
			LocalTime horaInicio = leerHora("Hora de inicio (HH:mm): ");
			LocalTime horaFin = leerHora("Hora de fin (HH:mm): ");
			String responsable = leerTexto("Responsable (docente): ");
			String materia = leerTexto("Materia: ");
			String grupo = leerTexto("Grupo: ");
			int numeroEstudiantes = leerEntero("Número de estudiantes: ");

			ReservaClase reserva = new ReservaClase(id, aula, fecha, horaInicio, horaFin, responsable, materia, grupo,
					numeroEstudiantes);

			reservaService.registrarReserva(reserva);

			System.out.println("\n✓ Reserva de clase registrada exitosamente:");
			System.out.println(reserva);
		} catch (ReservaException e) {
			System.out.println("\n✗ Error: " + e.getMessage());
		} catch (DateTimeParseException e) {
			System.out.println("\n✗ Error en formato de fecha u hora: " + e.getMessage());
		} catch (Exception e) {
			System.out.println("\n✗ Error al registrar reserva: " + e.getMessage());
		}

	}
	
	 private static void registrarReservaEvento() {
	        System.out.println("\n─── REGISTRO DE RESERVA DE EVENTO ───");
	        
	        try {
	            String id = leerTexto("ID de la reserva: ");
	            String codigoAula = leerTexto("Código del aula: ").toUpperCase();
	            
	            Aula aula = aulaService.buscarPorCodigo(codigoAula);
	            if (aula == null) {
	                System.out.println("\n✗ Aula no encontrada.");
	                return;
	            }
	            
	            LocalDate fecha = leerFecha("Fecha (dd/MM/yyyy): ");
	            LocalTime horaInicio = leerHora("Hora de inicio (HH:mm): ");
	            LocalTime horaFin = leerHora("Hora de fin (HH:mm): ");
	            String responsable = leerTexto("Responsable: ");
	            String nombreEvento = leerTexto("Nombre del evento: ");
	            
	            System.out.println("\nTipos de evento:");
	            for (TipoEvento tipo : TipoEvento.values()) {
	                System.out.println("  " + tipo.ordinal() + ". " + tipo.getDescripcion());
	            }
	            int tipoIndex = leerEntero("Seleccione tipo: ");
	            TipoEvento tipoEvento = TipoEvento.values()[tipoIndex];
	            
	            int asistentes = leerEntero("Número de asistentes esperados: ");
	            boolean requiereEquipo = leerBooleano("¿Requiere equipo adicional? (S/N): ");
	            
	            ReservaEvento reserva = new ReservaEvento(id, aula, fecha, horaInicio, horaFin,
	                responsable, nombreEvento, tipoEvento, asistentes, requiereEquipo);
	            
	            reservaService.registrarReserva(reserva);
	            
	            System.out.println("\n✓ Reserva de evento registrada exitosamente:");
	            System.out.println(reserva);
	            
	        } catch (ReservaException e) {
	            System.out.println("\n✗ Error: " + e.getMessage());
	        } catch (Exception e) {
	            System.out.println("\n✗ Error al registrar reserva: " + e.getMessage());
	        }
	    }
	 
	 private static void registrarReservaPractica() {
	        System.out.println("\n─── REGISTRO DE RESERVA DE PRÁCTICA ───");
	        
	        try {
	            String id = leerTexto("ID de la reserva: ");
	            String codigoAula = leerTexto("Código del aula (debe ser laboratorio): ").toUpperCase();
	            
	            Aula aula = aulaService.buscarPorCodigo(codigoAula);
	            if (aula == null) {
	                System.out.println("\n✗ Aula no encontrada.");
	                return;
	            }
	            
	            LocalDate fecha = leerFecha("Fecha (dd/MM/yyyy): ");
	            LocalTime horaInicio = leerHora("Hora de inicio (HH:mm): ");
	            LocalTime horaFin = leerHora("Hora de fin (HH:mm): ");
	            String responsable = leerTexto("Responsable: ");
	            String nombrePractica = leerTexto("Nombre de la práctica: ");
	            String materiaPractica = leerTexto("Materia: ");
	            int numeroGrupo = leerEntero("Número de grupo: ");
	            boolean requiereEquipo = leerBooleano("¿Requiere equipo especializado? (S/N): ");
	            
	            ReservaPractica reserva = new ReservaPractica(id, aula, fecha, horaInicio, horaFin,
	                responsable, nombrePractica, materiaPractica, numeroGrupo, requiereEquipo);
	            
	            reservaService.registrarReserva(reserva);
	            
	            System.out.println("\n✓ Reserva de práctica registrada exitosamente:");
	            System.out.println(reserva);
	            
	        } catch (ReservaException e) {
	            System.out.println("\n✗ Error: " + e.getMessage());
	        } catch (Exception e) {
	            System.out.println("\n✗ Error al registrar reserva: " + e.getMessage());
	        }
	    }
	 
	 private static void listarReservas() {
	        System.out.println("\n─── LISTADO DE RESERVAS ───");
	        List<Reserva> reservas = reservaService.listarTodas();
	        
	        if (reservas.isEmpty()) {
	            System.out.println("No hay reservas registradas.");
	            return;
	        }
	        
	        System.out.println("\n¿Desea ordenar los resultados?");
	        System.out.println("  1. Por fecha");
	        System.out.println("  2. Por aula");
	        System.out.println("  3. Por responsable");
	        System.out.println("  4. Por duración");
	        System.out.println("  5. Sin ordenar");
	        
	        int opcion = leerEntero("Seleccione: ");
	        String criterio = "";
	        
	        switch (opcion) {
	            case 1: criterio = "fecha"; break;
	            case 2: criterio = "aula"; break;
	            case 3: criterio = "responsable"; break;
	            case 4: criterio = "duracion"; break;
	            default: criterio = ""; break;
	        }
	        
	        if (!criterio.isEmpty()) {
	            boolean ascendente = leerBooleano("¿Orden ascendente? (S/N): ");
	            reservas = reservaService.ordenarReservas(reservas, criterio, ascendente);
	        }
	        
	        System.out.println("\nTotal de reservas: " + reservas.size() + "\n");
	        for (Reserva reserva : reservas) {
	            System.out.println(reserva);
	            System.out.println();
	        }
	    }
	 
	 private static void buscarReservaPorId() {
	        String id = leerTexto("\nID de la reserva: ");
	        Reserva reserva = reservaService.buscarPorId(id);
	        
	        if (reserva != null) {
	            System.out.println("\n✓ Reserva encontrada:");
	            System.out.println(reserva);
	        } else {
	            System.out.println("\n✗ No se encontró reserva con ID: " + id);
	        }
	    }
	 
	 private static void buscarReservasPorResponsable() {
	        String texto = leerTexto("\nTexto a buscar en responsable: ");
	        List<Reserva> reservas = reservaService.buscarPorResponsable(texto);
	        
	        System.out.println("\n─── RESULTADOS DE BÚSQUEDA ───");
	        if (reservas.isEmpty()) {
	            System.out.println("No se encontraron reservas.");
	        } else {
	            System.out.println("Reservas encontradas: " + reservas.size() + "\n");
	            for (Reserva reserva : reservas) {
	                System.out.println(reserva);
	                System.out.println();
	            }
	        }
	    }
	 
	 
	 private static void filtrarReservasPorFecha() {
	        try {
	            LocalDate fecha = leerFecha("\nFecha a filtrar (dd/MM/yyyy): ");
	            List<Reserva> reservas = reservaService.filtrarPorFecha(fecha);
	            
	            System.out.println("\n─── RESERVAS DEL " + Utilidades.formatearFecha(fecha) + " ───");
	            if (reservas.isEmpty()) {
	                System.out.println("No hay reservas para esta fecha.");
	            } else {
	                System.out.println("Total: " + reservas.size() + "\n");
	                for (Reserva reserva : reservas) {
	                    System.out.println(reserva);
	                    System.out.println();
	                }
	            }
	        } catch (DateTimeParseException e) {
	            System.out.println("\n✗ Formato de fecha inválido.");
	        }
	    }
	 
	 private static void filtrarReservasPorAula() {
	        String codigoAula = leerTexto("\nCódigo del aula: ").toUpperCase();
	        List<Reserva> reservas = reservaService.filtrarPorAula(codigoAula);
	        
	        System.out.println("\n─── RESERVAS DEL AULA " + codigoAula + " ───");
	        if (reservas.isEmpty()) {
	            System.out.println("No hay reservas para esta aula.");
	        } else {
	            System.out.println("Total: " + reservas.size() + "\n");
	            for (Reserva reserva : reservas) {
	                System.out.println(reserva);
	                System.out.println();
	            }
	        }
	    }
	 
	 private static void filtrarReservasPorEstado() {
	        System.out.println("\n─── ESTADOS DISPONIBLES ───");
	        for (EstadoReserva estado : EstadoReserva.values()) {
	            System.out.println("  " + estado.ordinal() + ". " + estado.getDescripcion());
	        }
	        
	        int estadoIndex = leerEntero("Seleccione estado: ");
	        EstadoReserva estado = EstadoReserva.values()[estadoIndex];
	        
	        List<Reserva> reservas = reservaService.filtrarPorEstado(estado);
	        
	        System.out.println("\n─── RESERVAS " + estado.getDescripcion().toUpperCase() + "S ───");
	        if (reservas.isEmpty()) {
	            System.out.println("No hay reservas con este estado.");
	        } else {
	            System.out.println("Total: " + reservas.size() + "\n");
	            for (Reserva reserva : reservas) {
	                System.out.println(reserva);
	                System.out.println();
	            }
	        }
	    }
	 
	 private static void modificarReserva() {
	        System.out.println("\n─── MODIFICAR RESERVA ───");
	        String id = leerTexto("ID de la reserva a modificar: ");
	        
	        Reserva reserva = reservaService.buscarPorId(id);
	        if (reserva == null) {
	            System.out.println("\n✗ No se encontró reserva con ID: " + id);
	            return;
	        }
	        
	        if (reserva.getEstado() != EstadoReserva.ACTIVA) {
	            System.out.println("\n✗ Solo se pueden modificar reservas activas.");
	            return;
	        }
	        
	        System.out.println("\nReserva actual:");
	        System.out.println(reserva);
	        System.out.println("\nIngrese los nuevos datos:");
	        
	        try {
	            LocalDate nuevaFecha = leerFecha("Nueva fecha (dd/MM/yyyy): ");
	            LocalTime nuevaHoraInicio = leerHora("Nueva hora de inicio (HH:mm): ");
	            LocalTime nuevaHoraFin = leerHora("Nueva hora de fin (HH:mm): ");
	            
	            reservaService.modificarReserva(id, nuevaFecha, nuevaHoraInicio, nuevaHoraFin);
	            
	            System.out.println("\n✓ Reserva modificada exitosamente.");
	            
	        } catch (ReservaException e) {
	            System.out.println("\n✗ Error: " + e.getMessage());
	        } catch (Exception e) {
	            System.out.println("\n✗ Error al modificar reserva: " + e.getMessage());
	        }
	    }
	 
	 private static void cancelarReserva() {
	        System.out.println("\n─── CANCELAR RESERVA ───");
	        String id = leerTexto("ID de la reserva a cancelar: ");
	        
	        Reserva reserva = reservaService.buscarPorId(id);
	        if (reserva == null) {
	            System.out.println("\n✗ No se encontró reserva con ID: " + id);
	            return;
	        }
	        
	        System.out.println("\nReserva a cancelar:");
	        System.out.println(reserva);
	        
	        if (leerBooleano("\n¿Confirma la cancelación? (S/N): ")) {
	            try {
	                reservaService.cancelarReserva(id);
	                System.out.println("\n✓ Reserva cancelada exitosamente.");
	            } catch (ReservaException e) {
	                System.out.println("\n✗ Error: " + e.getMessage());
	            }
	        } else {
	            System.out.println("\n✗ Cancelación abortada.");
	        }
	    }
	 
	 private static void exportarListadoReservas() {
	        System.out.println("\n─── EXPORTAR LISTADO ───");
	        List<Reserva> reservas = reservaService.listarTodas();
	        
	        if (reservas.isEmpty()) {
	            System.out.println("No hay reservas para exportar.");
	            return;
	        }
	        
	        String nombreArchivo = leerTexto("Nombre del archivo (sin extensión): ");
	        nombreArchivo += ".txt";
	        
	        reporteService.exportarListadoReservas(reservas, nombreArchivo);
	    }
	 
	 private static void menuReportes() {
	        boolean volver = false;
	        while (!volver) {
	            System.out.println("\n──────────── REPORTES Y ESTADÍSTICAS ────────────");
	            System.out.println("  1. Top 3 aulas con más horas reservadas");
	            System.out.println("  2. Ocupación por tipo de aula");
	            System.out.println("  3. Distribución por tipo de reserva");
	            System.out.println("  4. Reporte completo");
	            System.out.println("  5. Exportar reporte completo a archivo");
	            System.out.println("  0. Volver al menú principal");
	            System.out.println("─────────────────────────────────────────────────\n");
	            
	            int opcion = leerEntero("Seleccione una opción: ");
	            
	            switch (opcion) {
	                case 1:
	                    System.out.println(reporteService.generarReporteTop3Aulas());
	                    break;
	                case 2:
	                    System.out.println(reporteService.generarReporteOcupacionPorTipo());
	                    break;
	                case 3:
	                    System.out.println(reporteService.generarReporteDistribucionTipoReserva());
	                    break;
	                case 4:
	                    System.out.println(reporteService.generarReporteCompleto());
	                    break;
	                case 5:
	                    exportarReporteCompleto();
	                    break;
	                case 0:
	                    volver = true;
	                    break;
	                default:
	                    System.out.println("✗ Opción inválida.");
	            }
	            
	            if (!volver && opcion >= 1 && opcion <= 4) {
	                System.out.println("\nPresione Enter para continuar...");
	                scanner.nextLine();
	            }
	        }
	    }
	 
	 private static void exportarReporteCompleto() {
	        String nombreArchivo = leerTexto("\nNombre del archivo (sin extensión): ");
	        nombreArchivo += ".txt";
	        reporteService.exportarReporteAArchivo(nombreArchivo);
	    }
	    
	    private static void actualizarEstadosCompletos() {
	        System.out.println("\n─── ACTUALIZAR ESTADOS HISTÓRICOS ───");
	        reservaService.actualizarEstadosCompletos();
	        System.out.println("✓ Estados actualizados correctamente.");
	        System.out.println("  Las reservas pasadas han sido marcadas como históricas.");
	    }
	    
	    private static boolean confirmarSalida() {
	        return leerBooleano("\n¿Está seguro que desea salir? (S/N): ");
	    }
	    
	    private static void cerrarSistema() {
	        System.out.println("\n╔════════════════════════════════════════════════════════════╗");
	        System.out.println("║                                                            ║");
	        System.out.println("║              Gracias por usar el sistema ITCA              ║");
	        System.out.println("║                    ¡Hasta pronto!                          ║");
	        System.out.println("║                                                            ║");
	        System.out.println("╚════════════════════════════════════════════════════════════╝\n");
	        scanner.close();
	    }
	 
	 
	 private static String leerTexto(String mensaje) {
	        System.out.print(mensaje);
	        String texto = scanner.nextLine().trim();
	        while (texto.isEmpty()) {
	            System.out.print("⚠ El campo no puede estar vacío. " + mensaje);
	            texto = scanner.nextLine().trim();
	        }
	        return texto;
	    }
	    
	 private static int leerEntero(String mensaje) {
		    while (true) {
		        try {
		            System.out.print(mensaje);
		            // Lee toda la línea, NO solo el número
		            String linea = scanner.nextLine().trim(); 
		            // Intenta convertir la línea completa a entero
		            int valor = Integer.parseInt(linea); 
		            return valor;
		        } catch (NumberFormatException e) {
		            System.out.println("✗ Error: debe ingresar un número entero válido.");
		        }
		    }
		}
	    
	    private static boolean leerBooleano(String mensaje) {
	        while (true) {
	            System.out.print(mensaje);
	            String respuesta = scanner.nextLine().trim().toUpperCase();
	            if (respuesta.equals("S") || respuesta.equals("SI") || respuesta.equals("SÍ")) {
	                return true;
	            } else if (respuesta.equals("N") || respuesta.equals("NO")) {
	                return false;
	            }
	            System.out.println("✗ Error: responda S (Sí) o N (No).");
	        }
	    }
	    
	    private static LocalDate leerFecha(String mensaje) {
	        while (true) {
	            try {
	                System.out.print(mensaje);
	                String fechaStr = scanner.nextLine().trim();
	                return Utilidades.pasearFecha(fechaStr);
	            } catch (DateTimeParseException e) {
	                System.out.println("✗ Error: formato de fecha inválido. Use dd/MM/yyyy");
	            }
	        }
	    }
	    
	    private static LocalTime leerHora(String mensaje) {
	        while (true) {
	            try {
	                System.out.print(mensaje);
	                String horaStr = scanner.nextLine().trim();
	                return Utilidades.pasearHora(horaStr);
	            } catch (DateTimeParseException e) {
	                System.out.println("✗ Error: formato de hora inválido. Use HH:mm");
	            }
	        }
	    }
}
