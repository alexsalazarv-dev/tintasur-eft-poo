
package com.mycompany.tintasur.repository;

import com.mycompany.tintasur.dao.TintaSurDao;
import com.mycompany.tintasur.dao.TintaSurDaoMySQL;
import com.mycompany.tintasur.model.Sesion;
import java.util.List;


public class TintaSurRepository {
    
    private TintaSurDao dao = new TintaSurDaoMySQL();
    
    public boolean guardar(Sesion sesion){
        return dao.guardar(sesion);
    }
    
    public List<Sesion> listar(){
        return dao.listar();
    }
    
    public boolean actualizar(Sesion sesion){
        return dao.actualizar(sesion);
    }
    
    public boolean eliminar(String codigo){
        return dao.eliminar(codigo);
    }
    
    
    
}
