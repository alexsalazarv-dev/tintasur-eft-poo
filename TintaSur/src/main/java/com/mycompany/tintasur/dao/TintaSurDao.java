package com.mycompany.tintasur.dao;

import com.mycompany.tintasur.model.Sesion;
import java.util.List;

public interface TintaSurDao {
    boolean guardar(Sesion sesion);
    List<Sesion> listar();
    boolean actualizar(Sesion sesion);
    boolean eliminar(String codigo);
}
