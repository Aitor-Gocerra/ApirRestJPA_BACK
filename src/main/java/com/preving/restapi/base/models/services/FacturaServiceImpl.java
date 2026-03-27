package com.preving.restapi.base.models.services;

import java.util.ArrayList;
import java.util.List;

import com.preving.restapi.base.models.specifications.FacturaSpecification;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.Assert;

import com.preving.restapi.base.models.IClienteDAO;
import com.preving.restapi.base.models.IFacturaDAO;
import com.preving.restapi.base.models.IProductoDAO;
import com.preving.restapi.base.models.dtos.FacturaDTO;
import com.preving.restapi.base.models.dtos.mappers.FacturaMapper;
import com.preving.restapi.base.models.entitys.Cliente;
import com.preving.restapi.base.models.entitys.Factura;
import com.preving.restapi.base.models.entitys.ItemsFactura;
import com.preving.restapi.base.models.entitys.Producto;

@Service
@Transactional
public class FacturaServiceImpl implements IFacturaService {

    @Autowired
    private IFacturaDAO facturaDao;

    @Autowired
    private IClienteDAO clienteDao;

    @Autowired
    private IProductoDAO productoDao;

    @Autowired
    private FacturaMapper facturaMapper;

    @Override
    public void delete(Long id) {
        facturaDao.deleteById(id);
    }

    /**
     * Usa findByIdWithItems para traer la factura, cliente e items
     * en una sola query con JOIN FETCH, evitando el problema N+1.
     */
    @Override
    @Transactional(readOnly = true)
    public FacturaDTO findFacturaById(Long id) {
        return facturaDao.findByIdWithItems(id)
                .map(facturaMapper::toDTO)
                .orElse(null);
    }

    @Override
    public FacturaDTO save(FacturaDTO facturaDTO) {
        Factura facturaInput = facturaMapper.toEntity(facturaDTO);
        assertFacturaSaveRequestValid(facturaInput);

        Cliente clienteInput = facturaInput.getCliente();
        Cliente cliente = clienteInput.getId() != null
                ? this.clienteDao.findById(clienteInput.getId()).orElse(null)
                : null;

        if (cliente == null) {
            Cliente nuevoCliente = new Cliente();
            nuevoCliente.setNombre(clienteInput.getNombre());
            nuevoCliente.setApellido(clienteInput.getApellido());
            nuevoCliente.setEmail(clienteInput.getEmail());
            nuevoCliente.setFoto(clienteInput.getFoto());
            cliente = this.clienteDao.save(nuevoCliente);
        }

        Factura factura = new Factura();
        factura.setId(facturaInput.getId());
        factura.setDescripcion(facturaInput.getDescripcion());
        factura.setObservacion(facturaInput.getObservacion());
        factura.setCliente(cliente);
        factura.setItemsFactura(new ArrayList<>());

        if (facturaInput.getItemsFactura() != null) {
            for (ItemsFactura itemInput : facturaInput.getItemsFactura()) {
                Producto producto = this.productoDao
                        .findById(itemInput.getProducto().getId())
                        .orElseThrow(() -> new IllegalArgumentException(
                                "Producto no encontrado con id: " + itemInput.getProducto().getId()));

                ItemsFactura item = new ItemsFactura();
                item.setId(itemInput.getId());
                item.setCantidad(itemInput.getCantidad());
                item.setFactura(factura);
                item.setProducto(producto);
                factura.getItemsFactura().add(item);
            }
        }

        Factura facturaGuardada = this.facturaDao.save(factura);

        // Recargamos con JOIN FETCH para devolver la entidad completa
        return facturaDao.findByIdWithItems(facturaGuardada.getId())
                .map(facturaMapper::toDTO)
                .orElseGet(() -> facturaMapper.toDTO(facturaGuardada));
    }

    private void assertFacturaSaveRequestValid(Factura factura) {
        Assert.notNull(factura, "El request body de factura es obligatorio");
        Assert.notNull(factura.getCliente(), "La factura debe tener un cliente asociado");
        Assert.notEmpty(factura.getItemsFactura(), "La factura debe incluir al menos una línea de detalle");

        Cliente cliente = factura.getCliente();
        boolean clienteExiste = cliente.getId() != null
                && this.clienteDao.findById(cliente.getId()).isPresent();

        if (!clienteExiste) {
            Assert.hasText(cliente.getNombre(), "Si el cliente no existe, debe incluir un nombre");
            Assert.hasText(cliente.getApellido(), "Si el cliente no existe, debe incluir apellidos");
        }

        for (ItemsFactura item : factura.getItemsFactura()) {
            Assert.notNull(item, "Cada línea de detalle es obligatoria");
            Assert.notNull(item.getProducto(), "Cada línea debe estar asociada a un producto");
            Long productoId = item.getProducto().getId();
            Assert.notNull(productoId, "Cada línea debe incluir el id del producto");
            Assert.isTrue(
                    this.productoDao.existsById(productoId),
                    "El producto con id " + productoId + " no existe");
        }
    }

    @Override
    @Transactional(readOnly = true)
    public List<FacturaDTO> buscarPorNombreOApellido(String palabra) {
        List<Factura> facturas = facturaDao
                .findByCliente_NombreContainingIgnoreCaseOrCliente_ApellidoContainingIgnoreCase(palabra, palabra);
        return facturaMapper.toDTOList(facturas);
    }

    @Override
    @Transactional(readOnly = true)
    public List<FacturaDTO> findByClienteId(Long clienteId) {
        List<Factura> facturas = facturaDao.findByClienteId(clienteId);
        return facturaMapper.toDTOList(facturas);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<FacturaDTO> findAll(Pageable paginacion) {
        return facturaDao.findAll(paginacion)
                .map(facturaMapper::toDTO);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<FacturaDTO> findByClienteId(Long clienteId, Pageable paginacion) {
        return facturaDao.findByClienteId(clienteId, paginacion)
                .map(facturaMapper::toDTO);
    }

    @Override
    public Page<FacturaDTO> search(String texto, Pageable paginacion){
        Specification<Factura> especificacion = Specification
                .where(FacturaSpecification.textoContieneEnClienteApellido(texto))
                .or(FacturaSpecification.textoContieneEnClienteNombre(texto));
        return this.facturaDao.findAll(especificacion, paginacion).map(facturaMapper::toDTO);
    }
}