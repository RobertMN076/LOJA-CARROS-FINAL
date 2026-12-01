package br.org.edu.ifrn.carros.repository;
import br.org.edu.ifrn.carros.model.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import jakarta.persistence.LockModeType;
import java.time.LocalDateTime;
import java.util.*;
public interface TestDriveRepository extends JpaRepository<TestDrive, Long> {
    boolean existsByCarroIdAndSituacaoAndDataHoraGreaterThanAndDataHoraLessThan(Long carroId, SituacaoTestDrive situacao, LocalDateTime limiteInferior, LocalDateTime limiteSuperior);
    List<TestDrive> findByCarroIdAndSituacaoAndDataHoraGreaterThanEqualAndDataHoraLessThan(Long carroId, SituacaoTestDrive situacao, LocalDateTime inicio, LocalDateTime fim);
    List<TestDrive> findByUsuarioIdOrderByDataHoraDesc(Long usuarioId);
    @Query("select t from TestDrive t where (:carroId is null or t.carro.id = :carroId) and t.dataHora >= :inicio and t.dataHora < :fim order by t.dataHora desc")
    List<TestDrive> consultar(@Param("carroId") Long carroId, @Param("inicio") LocalDateTime inicio, @Param("fim") LocalDateTime fim);
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select t from TestDrive t where t.id = :id")
    Optional<TestDrive> bloquear(@Param("id") Long id);
}
