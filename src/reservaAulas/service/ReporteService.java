package reservaAulas.service;

import reservaAulas.model.*;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;

public class ReporteService {
    private ReservaService reservaService;
    private AulaService aulaService;
    
    public ReporteService(ReservaService reservaService, AulaService aulaService) {
        this.reservaService = reservaService;
        this.aulaService = aulaService;
    }
    
    public String generarReporteTop3Aulas() {
        StringBuilder sb = new StringBuilder();
        sb.append("========================================\n");
        sb.append("   TOP 3 AULAS CON MÁS HORAS RESERVADAS\n");
        sb.append("========================================\n\n");
        
        List<Map.Entry<String, Double>> top3 = reservaService.obtenerTop3AulasConMasHoras();
        
        if (top3.isEmpty()) {
            sb.append("No hay datos de reservas disponibles.\n");
        } else {
            int posicion = 1;
            for (Map.Entry<String, Double> entry : top3) {
                Aula aula = aulaService.buscarPorCodigo(entry.getKey());
                sb.append(String.format("%d. Aula: %s - %s\n", 
                    posicion++, entry.getKey(), 
                    aula != null ? aula.getNombre() : ""));
                sb.append(String.format("   Total horas reservadas: %.2f horas\n\n", 
                    entry.getValue()));
            }
        }
        
        return sb.toString();
    }
    
    public String generarReporteOcupacionPorTipo() {
        StringBuilder sb = new StringBuilder();
        sb.append("========================================\n");
        sb.append("   OCUPACIÓN POR TIPO DE AULA\n");
        sb.append("========================================\n\n");
        
        Map<TipoAula, Long> ocupacion = reservaService.obtenerOcupacionPorTipoAula();
        
        if (ocupacion.isEmpty()) {
            sb.append("No hay datos de reservas disponibles.\n");
        } else {
            long total = ocupacion.values().stream().mapToLong(Long::longValue).sum();
            
            for (Map.Entry<TipoAula, Long> entry : ocupacion.entrySet()) {
                double porcentaje = (entry.getValue() * 100.0) / total;
                sb.append(String.format("%-15s: %3d reservas (%.1f%%)\n",
                    entry.getKey().getDescripcion(),
                    entry.getValue(),
                    porcentaje));
            }
            sb.append(String.format("\nTotal reservas: %d\n", total));
        }
        
        return sb.toString();
    }
    
    public String generarReporteDistribucionTipoReserva() {
        StringBuilder sb = new StringBuilder();
        sb.append("========================================\n");
        sb.append("   DISTRIBUCIÓN POR TIPO DE RESERVA\n");
        sb.append("========================================\n\n");
        
        Map<String, Long> distribucion = reservaService.obtenerDistribucionPorTipoReserva();
        
        if (distribucion.isEmpty()) {
            sb.append("No hay datos de reservas disponibles.\n");
        } else {
            long total = distribucion.values().stream().mapToLong(Long::longValue).sum();
            
            for (Map.Entry<String, Long> entry : distribucion.entrySet()) {
                double porcentaje = (entry.getValue() * 100.0) / total;
                sb.append(String.format("%-15s: %3d reservas (%.1f%%)\n",
                    entry.getKey(),
                    entry.getValue(),
                    porcentaje));
            }
            sb.append(String.format("\nTotal reservas: %d\n", total));
        }
        
        return sb.toString();
    }
    
    public String generarReporteCompleto() {
        StringBuilder sb = new StringBuilder();
        sb.append("╔════════════════════════════════════════════════════════════╗\n");
        sb.append("║          REPORTE COMPLETO - SISTEMA ITCA RESERVAS          ║\n");
        sb.append("╚════════════════════════════════════════════════════════════╝\n\n");
        
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");
        sb.append("Fecha de generación: " + LocalDateTime.now().format(formatter) + "\n\n");
        
        sb.append(generarReporteTop3Aulas()).append("\n\n");
        sb.append(generarReporteOcupacionPorTipo()).append("\n\n");
        sb.append(generarReporteDistribucionTipoReserva()).append("\n");
        
        return sb.toString();
    }
    
    public void exportarReporteAArchivo(String nombreArchivo) {
        try (PrintWriter pw = new PrintWriter(new FileWriter(nombreArchivo))) {
            pw.print(generarReporteCompleto());
            System.out.println("\n✓ Reporte exportado exitosamente a: " + nombreArchivo);
        } catch (IOException e) {
            System.err.println("✗ Error al exportar reporte: " + e.getMessage());
        }
    }
    
    public void exportarListadoReservas(List<Reserva> reservas, String nombreArchivo) {
        try (PrintWriter pw = new PrintWriter(new FileWriter(nombreArchivo))) {
            pw.println("========================================");
            pw.println("   LISTADO DE RESERVAS");
            pw.println("========================================\n");
            
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");
            pw.println("Fecha de generación: " + LocalDateTime.now().format(formatter));
            pw.println("Total de reservas: " + reservas.size() + "\n");
            
            for (Reserva reserva : reservas) {
                pw.println(reserva.toString());
                pw.println("----------------------------------------");
            }
            
            System.out.println("\n✓ Listado exportado exitosamente a: " + nombreArchivo);
        } catch (IOException e) {
            System.err.println("✗ Error al exportar listado: " + e.getMessage());
        }
    }
}

