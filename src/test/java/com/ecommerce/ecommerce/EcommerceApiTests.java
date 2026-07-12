package com.ecommerce.ecommerce;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import com.ecommerce.ecommerce.model.Carrito;
import com.ecommerce.ecommerce.model.Categoria;
import com.ecommerce.ecommerce.model.Producto;
import com.ecommerce.ecommerce.repository.CarritoProductoRepository;
import com.ecommerce.ecommerce.repository.CarritoRepository;
import com.ecommerce.ecommerce.repository.CategoriaRepository;
import com.ecommerce.ecommerce.repository.ProductoRepository;

@SpringBootTest
@AutoConfigureMockMvc
class EcommerceApiTests {

    @Autowired MockMvc mockMvc;
    @Autowired CarritoProductoRepository carritoProductoRepository;
    @Autowired CarritoRepository carritoRepository;
    @Autowired ProductoRepository productoRepository;
    @Autowired CategoriaRepository categoriaRepository;

    private Categoria categoria;
    private Producto producto;

    @BeforeEach
    void prepararDatos() {
        carritoProductoRepository.deleteAll();
        carritoRepository.deleteAll();
        productoRepository.deleteAll();
        categoriaRepository.deleteAll();

        categoria = categoriaRepository.save(new Categoria(null, "Electrónica", "Tecnología"));
        producto = productoRepository.save(
                new Producto(null, "Teclado", 100, 3, "https://example.com/teclado.jpg", categoria));
    }

    @Test
    void devuelveTodosLosErroresDeValidacionDeProducto() throws Exception {
        mockMvc.perform(post("/productos")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                          "nombre": "",
                          "precio": -50,
                          "stock": -1,
                          "categoria": { "id": %d }
                        }
                        """.formatted(categoria.getId())))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.nombre").value("El nombre del producto no puede estar vacío"))
                .andExpect(jsonPath("$.precio").value("El precio debe ser mayor que cero"))
                .andExpect(jsonPath("$.stock").value("El stock no puede ser negativo"));
    }

    @Test
    void devuelve404CuandoProductoNoExiste() throws Exception {
        mockMvc.perform(get("/productos/999999"))
                .andExpect(status().isNotFound())
                .andExpect(content().string("No se encontró un producto con id 999999"));
    }

    @Test
    void gestionaCarritoCantidadStockYVaciado() throws Exception {
        mockMvc.perform(post("/carritos"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.productos").isEmpty());

        Carrito carrito = carritoRepository.findAll().get(0);

        mockMvc.perform(post("/carritos/{carritoId}/productos/{productoId}",
                        carrito.getId(), producto.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.productos[0].cantidad").value(1))
                .andExpect(jsonPath("$.productos[0].producto.nombre").value("Teclado"));

        mockMvc.perform(post("/carritos/{carritoId}/productos/{productoId}",
                        carrito.getId(), producto.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.productos[0].cantidad").value(2));

        assertThat(productoRepository.findById(producto.getId()).orElseThrow().getStock()).isEqualTo(1);

        mockMvc.perform(delete("/carritos/{id}/vaciar", carrito.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.productos").isEmpty());

        assertThat(productoRepository.findById(producto.getId()).orElseThrow().getStock()).isEqualTo(3);
    }

    @Test
    void rechazaAgregarProductoSinStock() throws Exception {
        producto.setStock(0);
        productoRepository.save(producto);
        Carrito carrito = carritoRepository.save(new Carrito());

        mockMvc.perform(post("/carritos/{carritoId}/productos/{productoId}",
                        carrito.getId(), producto.getId()))
                .andExpect(status().isBadRequest())
                .andExpect(content().string("El producto \"Teclado\" no tiene stock disponible."));
    }

    @Test
    void devuelve404LuegoDeEliminarCarrito() throws Exception {
        Carrito carrito = carritoRepository.save(new Carrito());

        mockMvc.perform(delete("/carritos/{id}", carrito.getId()))
                .andExpect(status().isOk());

        mockMvc.perform(get("/carritos/{id}", carrito.getId()))
                .andExpect(status().isNotFound())
                .andExpect(content().string("No se encontró un carrito con id " + carrito.getId()));
    }
}
