package com.pecucore.system.equinos.service.alerta;

import com.pecucore.system.core.extensao.alerta.ProvedorTiposAlerta;
import com.pecucore.system.core.extensao.alerta.TipoAlerta;
import com.pecucore.system.equinos.model.TipoAlertaEquinos;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class ProvedorTiposAlertaEquinos implements ProvedorTiposAlerta {

    @Override
    public List<? extends TipoAlerta> getTipos() {
        return List.of(TipoAlertaEquinos.values());
    }
}
