package com.mycompany.tintasur.dao;

import com.mycompany.tintasur.model.Cliente;
import com.mycompany.tintasur.model.Perforacion;
import com.mycompany.tintasur.model.Sesion;
import com.mycompany.tintasur.model.Tatuaje;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

public class TintaSurDaoMySQL implements TintaSurDao {

    @Override
    public boolean guardar(Sesion sesion) {
        String tipo = (sesion instanceof Tatuaje) ? "TATUAJE" : "PERFORACION";
        int limite = (sesion instanceof Tatuaje) ? 8 : 12;
        String estadoEnum = normalizarEstadoEnum(sesion.getEstado());

        if (esActiva(estadoEnum) && contarActivasPorTipo(tipo) >= limite) {
            System.out.println("Límite alcanzado para " + tipo + " (máximo " + limite + " sesiones activas).");
            return false;
        }

        String sqlCliente = "INSERT INTO cliente (rut, nombre_completo, telefono) VALUES (?, ?, ?) "
                          + "ON DUPLICATE KEY UPDATE nombre_completo = VALUES(nombre_completo), telefono = VALUES(telefono)";

        String sqlSesion = "INSERT INTO sesion (codigo, rut_cliente, tipo_sesion, descripcion, duracion_minutos, estado, "
                         + "zona_tatuaje, tamano_cm, zona_perforacion, material_joya) "
                         + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection con = ConexionBD.getConnection()) {
            con.setAutoCommit(false);

            Cliente c = sesion.getCliente();
            try (PreparedStatement psCli = con.prepareStatement(sqlCliente)) {
                psCli.setString(1, c.getRut());
                psCli.setString(2, c.getNombre());
                psCli.setString(3, String.valueOf(c.getTelefono()));
                psCli.executeUpdate();
            }

            try (PreparedStatement psSes = con.prepareStatement(sqlSesion)) {
                psSes.setString(1, sesion.getCodigo());
                psSes.setString(2, c.getRut());
                psSes.setString(3, tipo);
                psSes.setString(4, sesion.getDescripcion());
                psSes.setInt(5, sesion.getDuracion());
                psSes.setString(6, estadoEnum);

                if (sesion instanceof Tatuaje t) {
                    psSes.setString(7, t.getZonaCuerpo());
                    psSes.setDouble(8, t.getTamanio());
                    psSes.setNull(9, Types.VARCHAR);
                    psSes.setNull(10, Types.VARCHAR);
                } else if (sesion instanceof Perforacion p) {
                    psSes.setNull(7, Types.VARCHAR);
                    psSes.setNull(8, Types.DECIMAL);
                    psSes.setString(9, p.getZonaPerforacion());
                    psSes.setString(10, p.getMaterialJoya());
                }

                psSes.executeUpdate();
            }

            con.commit();
            return true;

        } catch (SQLException e) {
            System.out.println("Error al guardar sesión en MySQL: " + e.getMessage());
            return false;
        }
    }

    @Override
    public List<Sesion> listar() {
        List<Sesion> lista = new ArrayList<>();
        String sql = "SELECT s.*, c.nombre_completo, c.telefono "
                   + "FROM sesion s INNER JOIN cliente c ON s.rut_cliente = c.rut "
                   + "ORDER BY s.codigo ASC";

        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                int fono = 0;
                try {
                    fono = Integer.parseInt(rs.getString("telefono"));
                } catch (NumberFormatException ignored) {
                }

                Cliente cli = new Cliente(
                        rs.getString("rut_cliente"),
                        rs.getString("nombre_completo"),
                        fono
                );

                String tipo = rs.getString("tipo_sesion");
                String descripcion = rs.getString("descripcion");
                int duracion = rs.getInt("duracion_minutos");
                String estado = formatearEstadoVista(rs.getString("estado"));

                Sesion sesion;
                if ("TATUAJE".equalsIgnoreCase(tipo)) {
                    sesion = new Tatuaje(
                            rs.getString("zona_tatuaje"),
                            rs.getDouble("tamano_cm"),
                            descripcion,
                            duracion,
                            estado
                    );
                } else {
                    sesion = new Perforacion(
                            rs.getString("zona_perforacion"),
                            rs.getString("material_joya"),
                            descripcion,
                            duracion,
                            estado
                    );
                }

                sesion.setCodigo(rs.getString("codigo"));
                sesion.setCliente(cli);
                lista.add(sesion);
            }

        } catch (SQLException e) {
            System.out.println("Error al listar sesiones: " + e.getMessage());
        }
        int mayor = 0;
        for(Sesion s : lista){
            int numero = Integer.parseInt(s.getCodigo().substring(4));
            if (numero > mayor){
                mayor = numero;
            }
        }
        Sesion.setContador(mayor);
        
        return lista;
    }

    @Override
    public boolean actualizar(Sesion sesion) {
        String sql = "UPDATE sesion SET descripcion = ?, duracion_minutos = ?, estado = ?, "
                   + "zona_tatuaje = ?, tamano_cm = ?, zona_perforacion = ?, material_joya = ? "
                   + "WHERE codigo = ?";

        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, sesion.getDescripcion());
            ps.setInt(2, sesion.getDuracion());
            ps.setString(3, normalizarEstadoEnum(sesion.getEstado()));

            if (sesion instanceof Tatuaje t) {
                ps.setString(4, t.getZonaCuerpo());
                ps.setDouble(5, t.getTamanio());
                ps.setNull(6, Types.VARCHAR);
                ps.setNull(7, Types.VARCHAR);
            } else if (sesion instanceof Perforacion p) {
                ps.setNull(4, Types.VARCHAR);
                ps.setNull(5, Types.DECIMAL);
                ps.setString(6, p.getZonaPerforacion());
                ps.setString(7, p.getMaterialJoya());
            }

            ps.setString(8, sesion.getCodigo());

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Error al actualizar sesión: " + e.getMessage());
            return false;
        }
    }

    @Override
    public boolean eliminar(String codigo) {
        String sql = "DELETE FROM sesion WHERE codigo = ?";

        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, codigo);
            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Error al eliminar sesión: " + e.getMessage());
            return false;
        }
    }

    private String normalizarEstadoEnum(String estado) {
        if (estado == null) return "AGENDADA";
        return estado.trim().toUpperCase().replace(" ", "_");
    }

    private String formatearEstadoVista(String estadoEnum) {
        if (estadoEnum == null) return "Agendada";
        return switch (estadoEnum.toUpperCase()) {
            case "EN_PROCESO" -> "En proceso";
            case "FINALIZADA" -> "Finalizada";
            case "CANCELADA" -> "Cancelada";
            default -> "Agendada";
        };
    }

    private boolean esActiva(String estadoEnum) {
        return "AGENDADA".equalsIgnoreCase(estadoEnum) || "EN_PROCESO".equalsIgnoreCase(estadoEnum);
    }

    private int contarActivasPorTipo(String tipo) {
        String sql = "SELECT COUNT(*) FROM sesion WHERE tipo_sesion = ? AND estado IN ('AGENDADA', 'EN_PROCESO')";
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, tipo);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        } catch (SQLException e) {
            System.out.println("Error al contar sesiones activas: " + e.getMessage());
        }
        return 0;
    }
}