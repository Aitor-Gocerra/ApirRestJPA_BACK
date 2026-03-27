-- ============================================================
-- BASE DE DATOS: db_facturacion
-- ============================================================

CREATE DATABASE IF NOT EXISTS db_facturacion
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_general_ci;

USE db_facturacion;


-- ============================================================
-- 1. CREATE TABLE clientes
-- ============================================================

CREATE TABLE `clientes` (
`id`         BIGINT(20)   NOT NULL AUTO_INCREMENT,
`apellido`   VARCHAR(255) DEFAULT NULL,
`created_at` DATE         DEFAULT NULL,
`email`      VARCHAR(255) DEFAULT NULL,
`foto`       VARCHAR(255) DEFAULT NULL,
`nombre`     VARCHAR(255) DEFAULT NULL,
PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;


-- ============================================================
-- 2. CREATE TABLE productos
-- ============================================================

CREATE TABLE `productos` (
 `id`         BIGINT(20)   NOT NULL AUTO_INCREMENT,
 `created_at` DATE         DEFAULT NULL,
 `nombre`     VARCHAR(255) DEFAULT NULL,
 `precio`     DOUBLE       DEFAULT NULL,
 PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;


-- ============================================================
-- 3. CREATE TABLE facturas
--    (depende de clientes)
-- ============================================================

CREATE TABLE `facturas` (
`id`          BIGINT(20)   NOT NULL AUTO_INCREMENT,
`created_at`  DATE         DEFAULT NULL,
`description` VARCHAR(255) DEFAULT NULL,
`observation` VARCHAR(255) DEFAULT NULL,
`cliente_id`  BIGINT(20)   DEFAULT NULL,
PRIMARY KEY (`id`),
CONSTRAINT `FK_facturas_clientes`
    FOREIGN KEY (`cliente_id`) REFERENCES `clientes` (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;


-- ============================================================
-- 4. CREATE TABLE items_factura
--    (depende de productos y facturas)
-- ============================================================

CREATE TABLE `items_factura` (
 `id`          BIGINT(20) NOT NULL AUTO_INCREMENT,
 `cantidad`    INT(11)    DEFAULT NULL,
 `producto_id` BIGINT(20) DEFAULT NULL,
 `factura_id`  BIGINT(20) DEFAULT NULL,
 PRIMARY KEY (`id`),
 CONSTRAINT `FK_items_productos`
     FOREIGN KEY (`producto_id`) REFERENCES `productos` (`id`),
 CONSTRAINT `FK_items_facturas`
     FOREIGN KEY (`factura_id`)  REFERENCES `facturas`  (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;


-- ============================================================
-- 5. INSERT clientes
-- ============================================================

INSERT INTO `clientes` (`id`, `apellido`, `created_at`, `email`, `foto`, `nombre`) VALUES
(1,  'Guzman',    '2017-08-01', 'profesor@bolsadeideas.com',    '', 'Andres'),
(2,  'Doe',       '2017-08-02', 'john.doe@gmail.com',           '', 'John'),
(3,  'Torvalds',  '2017-08-03', 'linus.torvalds@gmail.com',     '', 'Linus'),
(4,  'Doe',       '2017-08-04', 'jane.doe@gmail.com',           '', 'Jane'),
(5,  'Lerdorf',   '2017-08-05', 'rasmus.lerdorf@gmail.com',     '', 'Rasmus'),
(6,  'Gamma',     '2017-08-06', 'erich.gamma@gmail.com',        '', 'Erich'),
(7,  'Helm',      '2017-08-07', 'richard.helm@gmail.com',       '', 'Richard'),
(8,  'Johnson',   '2017-08-08', 'ralph.johnson@gmail.com',      '', 'Ralph'),
(9,  'Vlissides', '2017-08-09', 'john.vlissides@gmail.com',     '', 'John'),
(10, 'Gosling',   '2017-08-10', 'james.gosling@gmail.com',      '', 'James'),
(11, 'Lee',       '2017-08-11', 'bruce.lee@gmail.com',          '', 'Bruce'),
(12, 'Doe',       '2017-08-12', 'johnny.doe@gmail.com',         '', 'Johnny'),
(13, 'Roe',       '2017-08-13', 'john.roe@gmail.com',           '', 'John'),
(14, 'Roe',       '2017-08-14', 'jane.roe@gmail.com',           '', 'Jane'),
(15, 'Doe',       '2017-08-15', 'richard.doe@gmail.com',        '', 'Richard'),
(16, 'Doe',       '2017-08-16', 'janie.doe@gmail.com',          '', 'Janie'),
(17, 'Webb',      '2017-08-17', 'phillip.webb@gmail.com',       '', 'Phillip'),
(18, 'Nicoll',    '2017-08-18', 'stephane.nicoll@gmail.com',    '', 'Stephane'),
(19, 'Brannen',   '2017-08-19', 'sam.brannen@gmail.com',        '', 'Sam'),
(20, 'Hoeller',   '2017-08-20', 'juergen.Hoeller@gmail.com',    '', 'Juergen'),
(21, 'Roe',       '2017-08-21', 'janie.roe@gmail.com',          '', 'Janie'),
(22, 'Smith',     '2017-08-22', 'john.smith@gmail.com',         '', 'John'),
(23, 'Bloggs',    '2017-08-23', 'joe.bloggs@gmail.com',         '', 'Joe'),
(24, 'Stiles',    '2017-08-24', 'john.stiles@gmail.com',        '', 'John'),
(25, 'Roe',       '2017-08-25', 'stiles.roe@gmail.com',         '', 'Richard'),
(27, NULL,        NULL,         'pablito_clavo_un_clavito@gmail.com', NULL, 'Pablito'),
(28, NULL,        NULL,         'pablito_clavo_un_clavito@gmail.com', NULL, 'Pablito');


-- ============================================================
-- 6. INSERT productos
-- ============================================================

INSERT INTO `productos` (`id`, `created_at`, `nombre`, `precio`) VALUES
(1, '2023-02-01', 'Panasonic Pantalla LCD',                259990),
(2, '2023-02-01', 'Sony Camara digital DSC-W320B',         123490),
(3, '2023-02-01', 'Apple iPod shuffle',                   1499990),
(4, '2023-02-01', 'Sony Notebook Z110',                    37990),
(5, '2023-02-01', 'Hewlett Packard Multifuncional F2280',   69990),
(6, '2023-02-01', 'Bianchi Bicicleta Aro 26',              69990),
(7, '2023-02-01', 'Mica Comoda 5 Cajones',                299990),
(8, '2022-12-22', 'Pantalla HP 45K',                       2513.5);


-- ============================================================
-- 7. INSERT facturas
-- ============================================================

INSERT INTO `facturas` (`id`, `created_at`, `description`, `observation`, `cliente_id`) VALUES
(1, '2023-02-01', 'Factura equipos de oficina', '',                      1),
(2, '2023-02-01', 'Factura Bicicleta',          'Alguna nota importante!', 1);


-- ============================================================
-- 8. INSERT items_factura
-- ============================================================

INSERT INTO `items_factura` (`id`, `cantidad`, `producto_id`, `factura_id`) VALUES
(1, 2, 1, 1),
(2, 2, 4, 1),
(4, 1, 7, 1),
(5, 3, 6, 2);