-- =====================================================
-- Prueba técnica PASE - Base de datos (Oracle 19c+ / Oracle Database Free)
-- Ejecutar con un usuario administrador conectado a la PDB (ej. FREEPDB1)
-- =====================================================

-- -----------------------------------------------------
-- USUARIOS: un esquema por microservicio
-- -----------------------------------------------------
CREATE USER conductores IDENTIFIED BY conductores;
GRANT CREATE SESSION, CREATE TABLE, CREATE SEQUENCE, UNLIMITED TABLESPACE TO conductores;

CREATE USER ordenes IDENTIFIED BY ordenes;
GRANT CREATE SESSION, CREATE TABLE, CREATE SEQUENCE, UNLIMITED TABLESPACE TO ordenes;

-- Esquema del servicio de autenticación.
-- Sus tablas (USUARIOS, ROLES, USUARIOS_ROLES) las crea Hibernate al arrancar
-- y los usuarios de prueba (admin / usuario) se insertan automáticamente.
CREATE USER auth IDENTIFIED BY auth;
GRANT CREATE SESSION, CREATE TABLE, CREATE SEQUENCE, UNLIMITED TABLESPACE TO auth;

-- -----------------------------------------------------
-- ESQUEMA CONDUCTORES
-- -----------------------------------------------------
CREATE TABLE conductores.drivers (
                                     id              VARCHAR2(36)  NOT NULL,
                                     name            VARCHAR2(100) NOT NULL,
                                     license_number  VARCHAR2(50)  NOT NULL,
                                     active          NUMBER(1)     DEFAULT 1 NOT NULL,
                                     CONSTRAINT pk_drivers        PRIMARY KEY (id),
                                     CONSTRAINT uk_drivers_lic    UNIQUE (license_number),
                                     CONSTRAINT ck_drivers_active CHECK (active IN (0, 1))
);

-- -----------------------------------------------------
-- ESQUEMA ORDENES
-- -----------------------------------------------------
CREATE TABLE ordenes.orders (
                                id           VARCHAR2(36)  NOT NULL,
                                status       VARCHAR2(20)  NOT NULL,
                                origin       VARCHAR2(150) NOT NULL,
                                destination  VARCHAR2(150) NOT NULL,
                                created_at   TIMESTAMP     DEFAULT SYSTIMESTAMP NOT NULL,
                                updated_at   TIMESTAMP     DEFAULT SYSTIMESTAMP NOT NULL,
                                CONSTRAINT pk_orders        PRIMARY KEY (id),
                                CONSTRAINT ck_orders_status CHECK (status IN ('CREATED','IN_TRANSIT','DELIVERED','CANCELLED'))
);

-- Índices para los filtros de búsqueda (status, fecha, origen, destino)
CREATE INDEX ordenes.ix_orders_status      ON ordenes.orders (status);
CREATE INDEX ordenes.ix_orders_created_at  ON ordenes.orders (created_at);
CREATE INDEX ordenes.ix_orders_origin      ON ordenes.orders (origin);
CREATE INDEX ordenes.ix_orders_destination ON ordenes.orders (destination);

-- Asignación de conductor a orden.
-- driver_id no tiene FK porque el conductor vive en otro microservicio/esquema;
-- la validación (existe y está activo) la hace el servicio de órdenes vía Feign.
CREATE TABLE ordenes.order_assignments (
                                           id           VARCHAR2(36) NOT NULL,
                                           order_id     VARCHAR2(36) NOT NULL,
                                           driver_id    VARCHAR2(36) NOT NULL,
                                           assigned_at  TIMESTAMP    DEFAULT SYSTIMESTAMP NOT NULL,
                                           CONSTRAINT pk_order_assignments PRIMARY KEY (id),
                                           CONSTRAINT fk_assignments_order FOREIGN KEY (order_id) REFERENCES ordenes.orders (id),
                                           CONSTRAINT uk_assignments_order UNIQUE (order_id)
);

-- Archivos de la asignación (PDF e imagen). Se guarda la metadata;
-- el archivo físico se guarda en disco (volumen de Docker).
CREATE TABLE ordenes.assignment_files (
                                          id             VARCHAR2(36)  NOT NULL,
                                          assignment_id  VARCHAR2(36)  NOT NULL,
                                          file_type      VARCHAR2(10)  NOT NULL,
                                          original_name  VARCHAR2(255) NOT NULL,
                                          content_type   VARCHAR2(100) NOT NULL,
                                          storage_path   VARCHAR2(500) NOT NULL,
                                          size_bytes     NUMBER(12)    NOT NULL,
                                          uploaded_at    TIMESTAMP     DEFAULT SYSTIMESTAMP NOT NULL,
                                          CONSTRAINT pk_assignment_files  PRIMARY KEY (id),
                                          CONSTRAINT fk_files_assignment  FOREIGN KEY (assignment_id) REFERENCES ordenes.order_assignments (id),
                                          CONSTRAINT ck_files_type        CHECK (file_type IN ('PDF','IMAGE'))
);