package com.preving.restapi.base.models;

import com.preving.restapi.base.models.entitys.Factura;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface IFacturaDAO extends JpaRepository<Factura, Long>, JpaSpecificationExecutor<Factura> {

    /**
     * Carga la factura con su cliente e items en una sola query,
     * evitando el problema N+1 de consultas lazy.
     */
    @Query("SELECT f FROM Factura f " +
            "JOIN FETCH f.cliente " +
            "JOIN FETCH f.itemsFactura i " +
            "JOIN FETCH i.producto " +
            "WHERE f.id = :id")
    Optional<Factura> findByIdWithItems(@Param("id") Long id);

    List<Factura> findByClienteId(Long clienteId);

    Page<Factura> findByClienteId(Long clienteId, Pageable pageable);

    List<Factura> findByCliente_NombreContainingIgnoreCaseOrCliente_ApellidoContainingIgnoreCase(
            String nombre, String apellido);

    Page<Factura> findAllByDescripcion(String descripcion, Pageable pageable);
}