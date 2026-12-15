package pe.com.calixtore.repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import jakarta.persistence.LockModeType;

import pe.com.calixtore.entity.VentaEntity;

public interface VentaRepository extends JpaRepository<VentaEntity, Integer> {

    List<VentaEntity> findByEstadoTrue();

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select v from VentaEntity v where v.idVenta = :id")
    Optional<VentaEntity> findByIdForUpdate(@Param("id") Integer id);

    long countByEstadoTrueAndFechaGreaterThanEqualAndFechaLessThan(
        LocalDateTime inicio, LocalDateTime fin);

    @Query("select coalesce(sum(v.total), 0) from VentaEntity v "
        + "where v.estado = true")
    BigDecimal sumTotalByEstadoTrue();

    @EntityGraph(attributePaths = {"cliente", "usuario", "metodoPago"})
    List<VentaEntity> findTop5ByEstadoTrueOrderByFechaDesc();
}
