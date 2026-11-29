package es.safareyes.smartchef.storage;

import es.safareyes.smartchef.entity.FotoReceta;
import es.safareyes.smartchef.repository.FotoRecetaRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import javax.imageio.ImageIO;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;

/**
 * data.sql registra fotos "seed-N.png". Al arrancar se generan esas imágenes (un rectángulo de color)
 * para que GET /api/v1/fotos/{id} funcione con los datos de ejemplo.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class FotosEjemploInitializer implements ApplicationRunner {

    private final FotoRecetaRepository fotoRepository;
    private final StorageService storageService;

    @Override
    public void run(ApplicationArguments args) {
        int creadas = 0;
        for (FotoReceta foto : fotoRepository.findAll()) {
            String clave = foto.getClaveDisco();
            if (clave.startsWith("seed-") && !storageService.existe(clave)) {
                storageService.guardarMarcador(clave, generarImagen(foto.getId()));
                creadas++;
            }
        }
        if (creadas > 0) {
            log.info("Generadas {} imágenes de ejemplo", creadas);
        }
    }

    private byte[] generarImagen(Long id) {
        BufferedImage imagen = new BufferedImage(640, 400, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = imagen.createGraphics();
        g.setColor(Color.getHSBColor((id * 0.137f) % 1.0f, 0.45f, 0.95f));
        g.fillRect(0, 0, 640, 400);
        g.dispose();
        try (ByteArrayOutputStream salida = new ByteArrayOutputStream()) {
            ImageIO.write(imagen, "png", salida);
            return salida.toByteArray();
        } catch (IOException e) {
            return new byte[0];
        }
    }
}
