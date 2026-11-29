package es.safareyes.smartchef.repository;

import es.safareyes.smartchef.entity.Notificacion;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface NotificacionRepository extends JpaRepository<Notificacion, Long> {

    // Q1 + Q6
    Page<Notificacion> findByUsuarioIdOrderByCreadaEnDesc(Long usuarioId, Pageable pageable);

    // Q1 + Q6
    Page<Notificacion> findByUsuarioIdAndLeidaOrderByCreadaEnDesc(Long usuarioId, boolean leida, Pageable pageable);

    // Q1 (existsBy): idempotencia de las tareas programadas
    boolean existsByUsuarioIdAndClave(Long usuarioId, String clave);
}
