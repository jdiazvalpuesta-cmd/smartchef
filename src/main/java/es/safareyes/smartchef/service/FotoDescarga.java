package es.safareyes.smartchef.service;

import org.springframework.core.io.Resource;

public record FotoDescarga(Resource recurso, String tipoContenido) {
}
