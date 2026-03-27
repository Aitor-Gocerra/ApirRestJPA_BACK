package com.preving.restapi.base.models.dao;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.preving.restapi.base.models.entitys.ItemsFactura;

public interface IItemsFacturaDAO extends JpaRepository<ItemsFactura, Long> {

    public List<ItemsFactura> findByFacturaId(Long facturaId);

}
