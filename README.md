# TechLab E-commerce API

API REST con Java y Spring Boot para el proyecto final de Back-End Java de Talento Tech. Administra productos, categorías y carritos con control de stock.

## Funcionalidades

- CRUD de productos y categorías.
- Búsquedas por nombre y categoría.
- Validaciones y excepciones personalizadas.
- Carritos con cantidades y control de stock.
- Persistencia MySQL con JPA y CORS global.

## Ejecución

Requiere Java 17 y MySQL 8. Crear la base con `CREATE DATABASE ecommerce;` y ejecutar:

~~~bash
export DB_URL=jdbc:mysql://localhost:3306/ecommerce
export DB_USERNAME=root
export DB_PASSWORD=tu_clave
./mvnw spring-boot:run
~~~

La API queda en `http://localhost:8080`.

## Endpoints

| Método | Ruta | Descripción |
| --- | --- | --- |
| GET/POST | `/productos` | Lista o crea productos |
| GET/PUT/DELETE | `/productos/{id}` | Gestiona un producto |
| GET | `/productos/nombre/{nombre}` | Busca por nombre |
| GET | `/productos/categoria/{categoria}` | Busca por categoría |
| GET/POST | `/categorias` | Lista o crea categorías |
| GET/PUT/DELETE | `/categorias/{id}` | Gestiona una categoría |
| GET/POST | `/carritos` | Lista o crea carritos |
| GET/DELETE | `/carritos/{id}` | Gestiona un carrito |
| POST | `/carritos/{carritoId}/productos/{productoId}` | Agrega una unidad |
| DELETE | `/carritos/{id}/vaciar` | Vacía un carrito |

## Pruebas

Usan H2 en memoria y no requieren MySQL:

~~~bash
./mvnw test
~~~

## Autor

[tinchodz](https://github.com/tinchodz)
