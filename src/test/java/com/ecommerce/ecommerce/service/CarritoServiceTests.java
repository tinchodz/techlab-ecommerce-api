package com.ecommerce.ecommerce.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.verify;
import java.util.ArrayList;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import com.ecommerce.ecommerce.exception.StockInsuficienteException;
import com.ecommerce.ecommerce.model.Carrito;
import com.ecommerce.ecommerce.model.CarritoProducto;
import com.ecommerce.ecommerce.model.Producto;
import com.ecommerce.ecommerce.repository.CarritoProductoRepository;
import com.ecommerce.ecommerce.repository.CarritoRepository;

@ExtendWith(MockitoExtension.class)
class CarritoServiceTests {
 @Mock CarritoRepository carritoRepository;
 @Mock CarritoProductoRepository carritoProductoRepository;
 @Mock ProductoService productoService;
 private CarritoService service;
 @BeforeEach void setUp() { service = new CarritoService(carritoRepository, carritoProductoRepository, productoService); }

 @Test void agregaProductoNuevoYDescuentaStock() {
  Carrito c = new Carrito(1, new ArrayList<>());
  Producto p = new Producto(2, "Teclado", 100, 3, null, null);
  when(carritoRepository.findById(1)).thenReturn(Optional.of(c));
  when(productoService.obtenerPorId(2)).thenReturn(p);
  when(carritoProductoRepository.findByCarritoAndProducto(c, p)).thenReturn(Optional.empty());
  Carrito resultado = service.agregarProducto(1, 2);
  assertThat(resultado.getProductos()).hasSize(1);
  assertThat(resultado.getProductos().get(0).getCantidad()).isEqualTo(1);
  assertThat(p.getStock()).isEqualTo(2);
 }

 @Test void incrementaCantidadExistente() {
  Carrito c = new Carrito(1, new ArrayList<>());
  Producto p = new Producto(2, "Teclado", 100, 3, null, null);
  CarritoProducto linea = new CarritoProducto(3, c, p, 1);
  c.getProductos().add(linea);
  when(carritoRepository.findById(1)).thenReturn(Optional.of(c));
  when(productoService.obtenerPorId(2)).thenReturn(p);
  when(carritoProductoRepository.findByCarritoAndProducto(c, p)).thenReturn(Optional.of(linea));
  service.agregarProducto(1, 2);
  assertThat(linea.getCantidad()).isEqualTo(2);
  assertThat(p.getStock()).isEqualTo(2);
 }

 @Test void rechazaProductoSinStock() {
  Carrito c = new Carrito(1, new ArrayList<>());
  Producto p = new Producto(2, "Teclado", 100, 0, null, null);
  when(carritoRepository.findById(1)).thenReturn(Optional.of(c));
  when(productoService.obtenerPorId(2)).thenReturn(p);
  assertThatThrownBy(() -> service.agregarProducto(1, 2))
   .isInstanceOf(StockInsuficienteException.class)
   .hasMessage("El producto \"Teclado\" no tiene stock disponible.");
 }

 @Test void vaciarDevuelveAlStockLasUnidadesReservadas() {
  Carrito c = new Carrito(1, new ArrayList<>());
  Producto p = new Producto(2, "Teclado", 100, 1, null, null);
  c.getProductos().add(new CarritoProducto(3, c, p, 2));
  when(carritoRepository.findById(1)).thenReturn(Optional.of(c));
  when(carritoRepository.save(c)).thenReturn(c);
  Carrito resultado = service.vaciar(1);
  assertThat(resultado.getProductos()).isEmpty();
  assertThat(p.getStock()).isEqualTo(3);
  verify(productoService).guardar(p);
 }

 @Test void eliminarDevuelveAlStockLasUnidadesReservadas() {
  Carrito c = new Carrito(1, new ArrayList<>());
  Producto p = new Producto(2, "Teclado", 100, 1, null, null);
  c.getProductos().add(new CarritoProducto(3, c, p, 2));
  when(carritoRepository.findById(1)).thenReturn(Optional.of(c));
  service.eliminar(1);
  assertThat(p.getStock()).isEqualTo(3);
  verify(productoService).guardar(p);
  verify(carritoRepository).delete(c);
 }
}
