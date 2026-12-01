
package br.org.edu.ifrn.carros.repository;

import br.org.edu.ifrn.carros.model.Carro;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.List;

public interface CarroRepository extends JpaRepository<Carro, Long> {
    @org.springframework.data.jpa.repository.Lock(jakarta.persistence.LockModeType.PESSIMISTIC_WRITE)
    @Query("select c from Carro c where c.id = :id")
    java.util.Optional<Carro> bloquear(@Param("id") Long id);


    @Query("""
            SELECT c FROM Carro c
            WHERE c.situacao = 'DISPONIVEL'
            AND (:marca IS NULL OR LOWER(c.marca) LIKE LOWER(CONCAT('%', :marca, '%')))
            AND (:modelo IS NULL OR LOWER(c.modelo) LIKE LOWER(CONCAT('%', :modelo, '%')))
            AND (:precoMin IS NULL OR c.preco >= :precoMin)
            AND (:precoMax IS NULL OR c.preco <= :precoMax)
            AND (:ano IS NULL OR c.anoFabricacao = :ano)
            ORDER BY c.id DESC
            """)
    List<Carro> pesquisar(
            @Param("marca") String marcaInformada,
            @Param("modelo") String modeloInformado,
            @Param("precoMin") BigDecimal precoInicial,
            @Param("precoMax") BigDecimal precoFinal,
            @Param("ano") Integer anoReferencia
    );
}
