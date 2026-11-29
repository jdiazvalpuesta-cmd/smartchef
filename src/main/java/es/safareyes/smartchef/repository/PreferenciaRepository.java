package es.safareyes.smartchef.repository;

import es.safareyes.smartchef.entity.Preferencia;
import es.safareyes.smartchef.entity.TipoPreferencia;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;

public interface PreferenciaRepository extends JpaRepository<Preferencia, Long> {

    List<Preferencia> findByCodigoIn(Collection<TipoPreferencia> codigos);
}
